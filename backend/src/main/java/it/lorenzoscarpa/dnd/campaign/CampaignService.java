package it.lorenzoscarpa.dnd.campaign;

import it.lorenzoscarpa.dnd.api.model.Campaign;
import it.lorenzoscarpa.dnd.api.model.CampaignRequest;
import it.lorenzoscarpa.dnd.api.model.InviteCodeResponse;
import it.lorenzoscarpa.dnd.api.model.JoinCampaignRequest;
import it.lorenzoscarpa.dnd.character.CharacterEntity;
import it.lorenzoscarpa.dnd.character.CharacterRepository;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserNotFoundException;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.time.Clock;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Campaign use cases and their permissions (see the table in docs/domain.md).
 *
 * <p>{@code userId} is always the authenticated user. The DM and the participants can read a
 * campaign; anyone else gets {@link CampaignNotFoundException} (404). Participants who try a
 * DM-only action get {@link AccessDeniedException} (403).
 */
@Service
public class CampaignService {

	/** With 36⁸ codes a collision is already rare; ten in a row would mean something is broken. */
	private static final int MAX_INVITE_CODE_ATTEMPTS = 10;

	private final CampaignRepository campaignRepository;
	private final CharacterRepository characterRepository;
	private final UserRepository userRepository;
	private final InviteCodeGenerator inviteCodeGenerator;
	private final Clock clock;

	CampaignService(CampaignRepository campaignRepository, CharacterRepository characterRepository,
			UserRepository userRepository, InviteCodeGenerator inviteCodeGenerator, Clock clock) {
		this.campaignRepository = campaignRepository;
		this.characterRepository = characterRepository;
		this.userRepository = userRepository;
		this.inviteCodeGenerator = inviteCodeGenerator;
		this.clock = clock;
	}

	@Transactional(readOnly = true)
	public List<it.lorenzoscarpa.dnd.api.model.CampaignSummary> listFor(UUID userId) {
		return campaignRepository.findSummariesForUser(userId).stream()
				.map(CampaignMapper::toSummary)
				.toList();
	}

	@Transactional
	public Campaign create(CampaignRequest request, UUID userId) {
		// The token can outlive its user: without this check the foreign key would fail (500).
		UserEntity dm = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
		CampaignEntity campaign = new CampaignEntity(userId, newInviteCode());
		CampaignMapper.apply(campaign, request);
		campaignRepository.saveAndFlush(campaign);
		return CampaignMapper.toDto(campaign, dm, List.of(), true);
	}

	@Transactional(readOnly = true)
	public Campaign get(UUID campaignId, UUID userId) {
		CampaignEntity campaign = findReadable(campaignId, userId);
		return toDto(campaign, userId);
	}

	@Transactional
	public Campaign update(UUID campaignId, CampaignRequest request, UUID userId) {
		CampaignEntity campaign = findManaged(campaignId, userId);
		CampaignMapper.apply(campaign, request);
		campaignRepository.saveAndFlush(campaign); // flush now so the response has the new updatedAt
		return toDto(campaign, userId);
	}

	/** The database unlinks the characters (ON DELETE SET NULL); they are not deleted. */
	@Transactional
	public void delete(UUID campaignId, UUID userId) {
		campaignRepository.delete(findManaged(campaignId, userId));
	}

	/** The old code stops working at once; characters already linked stay. */
	@Transactional
	public InviteCodeResponse regenerateInviteCode(UUID campaignId, UUID userId) {
		CampaignEntity campaign = findManaged(campaignId, userId);
		campaign.setInviteCode(newInviteCode());
		return new InviteCodeResponse(campaign.getInviteCode());
	}

	/**
	 * Links one of the user's characters to the campaign with this invite code. Returns the
	 * campaign as the user now sees it: as a participant, so without the invite code.
	 */
	@Transactional
	public Campaign join(JoinCampaignRequest request, UUID userId) {
		CampaignEntity campaign = campaignRepository
				.findByInviteCode(InviteCodeGenerator.normalize(request.getInviteCode()))
				.orElseThrow(InviteCodeNotFoundException::new);
		CharacterEntity character = characterRepository.findById(request.getCharacterId())
				.filter(found -> found.getOwnerId().equals(userId))
				.orElseThrow(JoinNotAllowedException::notYourCharacter);
		if (campaign.getDmId().equals(userId)) {
			throw JoinNotAllowedException.userIsDm();
		}
		if (character.getCampaignId() != null) {
			throw JoinConflictException.characterAlreadyInACampaign();
		}
		if (campaignRepository.isParticipant(campaign.getId(), userId)) {
			throw JoinConflictException.userAlreadyInCampaign();
		}

		// The checks above can be outdated by a concurrent request; the UPDATE re-checks atomically.
		int linked;
		try {
			linked = characterRepository.joinCampaign(character.getId(), userId, campaign.getId(), clock.instant());
		} catch (DataIntegrityViolationException e) {
			// uq_characters_owner_campaign: another of the user's characters joined meanwhile.
			throw JoinConflictException.userAlreadyInCampaign();
		}
		if (linked == 0) {
			// Between our read and the UPDATE the character joined a campaign (or was deleted).
			throw JoinConflictException.characterAlreadyInACampaign();
		}
		// joinCampaign cleared the persistence context: reload the campaign before reading it.
		return toDto(campaignRepository.findById(campaign.getId()).orElseThrow(), userId);
	}

	/** The DM can remove any character; a participant only their own. */
	@Transactional
	public void removeCharacter(UUID campaignId, UUID characterId, UUID userId) {
		CampaignEntity campaign = findReadable(campaignId, userId);
		CharacterEntity character = characterRepository.findById(characterId)
				.filter(found -> campaignId.equals(found.getCampaignId()))
				.orElseThrow(CharacterNotInCampaignException::new);
		if (!campaign.getDmId().equals(userId) && !character.getOwnerId().equals(userId)) {
			throw new AccessDeniedException("Only the DM or the character's owner can remove it");
		}
		if (characterRepository.leaveCampaign(characterId, campaignId, clock.instant()) == 0) {
			throw new CharacterNotInCampaignException(); // removed by a concurrent request
		}
	}

	private CampaignEntity findReadable(UUID campaignId, UUID userId) {
		return campaignRepository.findById(campaignId)
				.filter(campaign -> campaign.getDmId().equals(userId)
						|| campaignRepository.isParticipant(campaignId, userId))
				.orElseThrow(CampaignNotFoundException::new);
	}

	/** DM only. Checks read access first, so a 403 is only given to users who can see the campaign. */
	private CampaignEntity findManaged(UUID campaignId, UUID userId) {
		CampaignEntity campaign = findReadable(campaignId, userId);
		if (!campaign.getDmId().equals(userId)) {
			throw new AccessDeniedException("Only the DM can manage the campaign");
		}
		return campaign;
	}

	private Campaign toDto(CampaignEntity campaign, UUID userId) {
		UserEntity dm = userRepository.findById(campaign.getDmId()).orElseThrow(); // FK: the DM exists
		return CampaignMapper.toDto(campaign, dm, campaignRepository.findParticipants(campaign.getId()),
				campaign.getDmId().equals(userId));
	}

	/**
	 * A new code not used by any campaign. The check and the INSERT are not atomic, but two
	 * requests drawing the same random code at the same moment is negligible: the unique
	 * constraint would then reject the second one with a 500.
	 */
	private String newInviteCode() {
		for (int attempt = 0; attempt < MAX_INVITE_CODE_ATTEMPTS; attempt++) {
			String code = inviteCodeGenerator.next();
			if (!campaignRepository.existsByInviteCode(code)) {
				return code;
			}
		}
		throw new IllegalStateException("No free invite code after " + MAX_INVITE_CODE_ATTEMPTS + " attempts");
	}
}
