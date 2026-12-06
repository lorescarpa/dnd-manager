package it.lorenzoscarpa.dnd.campaign;

import it.lorenzoscarpa.dnd.api.model.Campaign;
import it.lorenzoscarpa.dnd.api.model.CampaignDm;
import it.lorenzoscarpa.dnd.api.model.CampaignRequest;
import it.lorenzoscarpa.dnd.api.model.Participant;
import it.lorenzoscarpa.dnd.user.UserEntity;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Converts between API DTOs and campaign entities. As in CharacterMapper, the unqualified
 * CampaignSummary is the domain record and the API one is written in full.
 */
final class CampaignMapper {

	private CampaignMapper() {
	}

	/** Full replacement: an omitted description becomes null, as api.yaml says for the PUT. */
	static void apply(CampaignEntity entity, CampaignRequest request) {
		entity.setTitle(request.getTitle());
		entity.setDescription(request.getDescription());
	}

	static it.lorenzoscarpa.dnd.api.model.CampaignSummary toSummary(CampaignSummary summary) {
		return new it.lorenzoscarpa.dnd.api.model.CampaignSummary(summary.id(), summary.title(), summary.dmId());
	}

	/**
	 * The entity must already be flushed (timestamps are set by then). {@code withInviteCode} is
	 * true only for the DM: for everyone else the field stays null and is left out of the JSON.
	 */
	static Campaign toDto(CampaignEntity entity, UserEntity dm, List<CampaignParticipant> participants,
			boolean withInviteCode) {
		return new Campaign()
				.id(entity.getId())
				.title(entity.getTitle())
				.description(entity.getDescription())
				.dm(new CampaignDm(dm.getId(), dm.getDisplayName()))
				.inviteCode(withInviteCode ? entity.getInviteCode() : null)
				.participants(participants.stream().map(CampaignMapper::toDto).toList())
				.createdAt(entity.getCreatedAt().atOffset(ZoneOffset.UTC))
				.updatedAt(entity.getUpdatedAt().atOffset(ZoneOffset.UTC));
	}

	private static Participant toDto(CampaignParticipant participant) {
		return new Participant(participant.userId(), participant.displayName(), participant.characterId(),
				participant.characterName());
	}
}
