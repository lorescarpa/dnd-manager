package it.lorenzoscarpa.dnd.campaign;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.doReturn;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.Campaign;
import it.lorenzoscarpa.dnd.api.model.CampaignRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.JoinCampaignRequest;
import it.lorenzoscarpa.dnd.api.model.Participant;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Subrace;
import it.lorenzoscarpa.dnd.character.CharacterService;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserNotFoundException;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Service rules and permissions against PostgreSQL. Not @Transactional, as CharacterServiceTest:
 * every service call runs in its own transaction and every test uses new users.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CampaignServiceTest {

	/** Columns of the permission table in domain.md that apply to a campaign. */
	enum Role {
		DM, PARTICIPANT, OTHER_USER
	}

	@Autowired
	private CampaignService campaignService;

	@Autowired
	private CharacterService characterService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PlatformTransactionManager transactionManager;

	/** The real generator; single tests can choose the codes it returns. */
	@MockitoSpyBean
	private InviteCodeGenerator inviteCodeGenerator;

	private UUID dm;

	@BeforeEach
	void createDm() {
		dm = newUser("Master");
	}

	// ---------- create ----------

	@Test
	void creatorBecomesDmAndGetsAnInviteCode() {
		Campaign campaign = campaignService.create(new CampaignRequest("Lost Mine"), dm);

		assertThat(campaign.getDm().getId()).isEqualTo(dm);
		assertThat(campaign.getDm().getDisplayName()).isEqualTo("Master");
		assertThat(campaign.getDescription()).isNull();
		assertThat(campaign.getInviteCode()).matches("^[A-Z0-9]{8}$");
		assertThat(campaign.getParticipants()).isEmpty();
		assertThat(campaign.getCreatedAt()).isNotNull();
	}

	/** Same DTO, so also the same timestamps. */
	@Test
	void createReturnsTheSameCampaignAsTheNextRead() {
		Campaign created = campaignService.create(new CampaignRequest("Lost Mine").description("Intro"), dm);

		assertThat(campaignService.get(created.getId(), dm)).isEqualTo(created);
	}

	@Test
	void createSkipsInviteCodesAlreadyInUse() {
		String taken = campaignService.create(new CampaignRequest("First"), dm).getInviteCode();
		doReturn(taken, "FREE0001").when(inviteCodeGenerator).next();

		assertThat(campaignService.create(new CampaignRequest("Second"), dm).getInviteCode()).isEqualTo("FREE0001");
	}

	@Test
	void createFailsIfTheAuthenticatedUserNoLongerExists() {
		assertThatExceptionOfType(UserNotFoundException.class)
				.isThrownBy(() -> campaignService.create(new CampaignRequest("Lost Mine"), UUID.randomUUID()));
	}

	// ---------- list ----------

	@Test
	void listContainsCampaignsWhereTheUserIsDmOrParticipant() {
		Party party = newParty();
		Campaign own = campaignService.create(new CampaignRequest("Own"), party.participant());

		assertThat(campaignService.listFor(party.participant()))
				.extracting(it.lorenzoscarpa.dnd.api.model.CampaignSummary::getId)
				.containsExactlyInAnyOrder(party.campaignId(), own.getId());
		assertThat(campaignService.listFor(party.other())).isEmpty();
	}

	// ---------- permissions: read the campaign (title, participants) ----------

	@Test
	void dmReadsTheCampaignWithInviteCode() {
		Party party = newParty();

		Campaign campaign = campaignService.get(party.campaignId(), party.dm());

		assertThat(campaign.getInviteCode()).isEqualTo(party.inviteCode());
		assertThat(campaign.getParticipants()).containsExactly(
				new Participant(party.participant(), "Player", party.characterId(), "Thorin"));
	}

	/** Also covers the row "see the invite code": participants cannot. */
	@Test
	void participantReadsTheCampaignWithoutInviteCode() {
		Party party = newParty();

		Campaign campaign = campaignService.get(party.campaignId(), party.participant());

		assertThat(campaign.getInviteCode()).isNull();
		assertThat(campaign.getParticipants()).hasSize(1);
	}

	@Test
	void otherUserCannotRead() {
		Party party = newParty();

		assertThatExceptionOfType(CampaignNotFoundException.class)
				.isThrownBy(() -> campaignService.get(party.campaignId(), party.other()));
	}

	@Test
	void missingCampaignIsNotFound() {
		assertThatExceptionOfType(CampaignNotFoundException.class)
				.isThrownBy(() -> campaignService.get(UUID.randomUUID(), dm));
	}

	// ---------- permissions: modify / delete the campaign ----------

	@Test
	void dmCanUpdateAndAnOmittedDescriptionBecomesNull() {
		Party party = newParty();
		Campaign before = campaignService.get(party.campaignId(), party.dm());

		Campaign updated = campaignService.update(party.campaignId(), new CampaignRequest("Renamed"), party.dm());

		assertThat(updated.getTitle()).isEqualTo("Renamed");
		assertThat(updated.getDescription()).isNull();
		assertThat(updated.getUpdatedAt()).isAfter(before.getUpdatedAt());
		assertThat(updated.getInviteCode()).isEqualTo(party.inviteCode());
		assertThat(campaignService.get(party.campaignId(), party.dm())).isEqualTo(updated);
	}

	@Test
	void dmCanDeleteAndTheCharactersAreUnlinkedNotDeleted() {
		Party party = newParty();

		campaignService.delete(party.campaignId(), party.dm());

		assertThatExceptionOfType(CampaignNotFoundException.class)
				.isThrownBy(() -> campaignService.get(party.campaignId(), party.dm()));
		assertThat(characterService.get(party.characterId(), party.participant()).getCampaignId()).isNull();
	}

	@Test
	void participantCannotUpdateOrDelete() {
		Party party = newParty();

		assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() ->
				campaignService.update(party.campaignId(), new CampaignRequest("Stolen"), party.participant()));
		assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() ->
				campaignService.delete(party.campaignId(), party.participant()));

		assertThat(campaignService.get(party.campaignId(), party.dm()).getTitle()).isEqualTo("Lost Mine");
	}

	@Test
	void otherUserCannotUpdateOrDeleteOrLearnThatTheCampaignExists() {
		Party party = newParty();

		assertThatExceptionOfType(CampaignNotFoundException.class).isThrownBy(() ->
				campaignService.update(party.campaignId(), new CampaignRequest("Stolen"), party.other()));
		assertThatExceptionOfType(CampaignNotFoundException.class).isThrownBy(() ->
				campaignService.delete(party.campaignId(), party.other()));

		assertThat(campaignService.get(party.campaignId(), party.dm()).getTitle()).isEqualTo("Lost Mine");
	}

	// ---------- permissions: see / regenerate the invite code ----------

	@Test
	void dmCanRegenerateTheInviteCodeAndTheOldOneStopsWorking() {
		Party party = newParty();

		String newCode = campaignService.regenerateInviteCode(party.campaignId(), party.dm()).getInviteCode();

		assertThat(newCode).isNotEqualTo(party.inviteCode()).matches("^[A-Z0-9]{8}$");
		Campaign campaign = campaignService.get(party.campaignId(), party.dm());
		assertThat(campaign.getInviteCode()).isEqualTo(newCode);
		assertThat(campaign.getParticipants()).hasSize(1); // participants stay

		UUID newcomer = newUser("Newcomer");
		UUID character = newCharacter(newcomer, "Gimli");
		assertThatExceptionOfType(InviteCodeNotFoundException.class)
				.isThrownBy(() -> join(party.inviteCode(), character, newcomer));
		assertThat(join(newCode, character, newcomer).getParticipants()).hasSize(2);
	}

	@Test
	void participantCannotRegenerateTheInviteCode() {
		Party party = newParty();

		assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() ->
				campaignService.regenerateInviteCode(party.campaignId(), party.participant()));
	}

	@Test
	void otherUserCannotRegenerateTheInviteCode() {
		Party party = newParty();

		assertThatExceptionOfType(CampaignNotFoundException.class).isThrownBy(() ->
				campaignService.regenerateInviteCode(party.campaignId(), party.other()));
	}

	// ---------- join ----------

	@Test
	void joinLinksTheCharacterAndReturnsTheCampaignWithoutInviteCode() {
		Campaign created = campaignService.create(new CampaignRequest("Lost Mine"), dm);
		UUID player = newUser("Player");
		UUID character = newCharacter(player, "Thorin");

		Campaign joined = join(created.getInviteCode().toLowerCase(Locale.ROOT), character, player);

		assertThat(joined.getInviteCode()).isNull();
		assertThat(joined.getParticipants()).containsExactly(new Participant(player, "Player", character, "Thorin"));
		assertThat(characterService.get(character, player).getCampaignId()).isEqualTo(created.getId());
		assertThat(characterService.get(character, player).getVersion()).isZero(); // decision A
	}

	@Test
	void joinWithAnUnknownCodeIsNotFound() {
		UUID player = newUser("Player");

		assertThatExceptionOfType(InviteCodeNotFoundException.class)
				.isThrownBy(() -> join("ZZZZ9999", newCharacter(player, "Thorin"), player));
	}

	@Test
	void joinWithSomeoneElsesOrAMissingCharacterIsNotAllowed() {
		Party party = newParty();
		UUID notMine = newCharacter(party.other(), "Gimli");

		assertThatExceptionOfType(JoinNotAllowedException.class)
				.isThrownBy(() -> join(party.inviteCode(), notMine, party.participant()))
				.withMessage("The character does not belong to you");
		assertThatExceptionOfType(JoinNotAllowedException.class)
				.isThrownBy(() -> join(party.inviteCode(), UUID.randomUUID(), party.participant()))
				.withMessage("The character does not belong to you");
	}

	@Test
	void dmCannotJoinTheirOwnCampaign() {
		Party party = newParty();

		assertThatExceptionOfType(JoinNotAllowedException.class)
				.isThrownBy(() -> join(party.inviteCode(), newCharacter(party.dm(), "DM hero"), party.dm()))
				.withMessage("The DM cannot join their own campaign with a character");
	}

	@Test
	void characterAlreadyInACampaignCannotJoinAgain() {
		Party party = newParty();
		String otherCode = campaignService.create(new CampaignRequest("Other"), newUser("Other DM")).getInviteCode();

		for (String code : new String[] { party.inviteCode(), otherCode }) {
			assertThatExceptionOfType(JoinConflictException.class)
					.isThrownBy(() -> join(code, party.characterId(), party.participant()))
					.withMessage("The character is already in a campaign");
		}
	}

	@Test
	void userCannotJoinTheSameCampaignWithASecondCharacter() {
		Party party = newParty();

		assertThatExceptionOfType(JoinConflictException.class)
				.isThrownBy(() -> join(party.inviteCode(), newCharacter(party.participant(), "Boromir"),
						party.participant()))
				.withMessage("You already have a character in this campaign");
	}

	/**
	 * The same character joins two campaigns at the same time. The first join holds the row lock
	 * without committing; the second passes every check (the character still looks free) and waits
	 * on its UPDATE. After the first commits, PostgreSQL re-checks "campaign_id is null": no row.
	 */
	@Test
	void concurrentJoinsOfTheSameCharacterOnlyOneSucceeds() {
		UUID player = newUser("Player");
		UUID character = newCharacter(player, "Thorin");
		String first = campaignService.create(new CampaignRequest("First"), dm).getInviteCode();
		String second = campaignService.create(new CampaignRequest("Second"), dm).getInviteCode();

		CompletableFuture<Campaign> waiting = whileLocked(
				() -> join(first, character, player),
				() -> join(second, character, player));

		assertThat(waiting).failsWithin(Duration.ofSeconds(10))
				.withThrowableOfType(ExecutionException.class)
				.havingCause().isInstanceOf(JoinConflictException.class)
				.withMessage("The character is already in a campaign");
	}

	/** Two characters of the same user join one campaign at once: the unique constraint stops one. */
	@Test
	void concurrentJoinsOfTwoCharactersOfTheSameUserOnlyOneSucceeds() {
		UUID player = newUser("Player");
		UUID thorin = newCharacter(player, "Thorin");
		UUID boromir = newCharacter(player, "Boromir");
		String code = campaignService.create(new CampaignRequest("Lost Mine"), dm).getInviteCode();

		CompletableFuture<Campaign> waiting = whileLocked(
				() -> join(code, thorin, player),
				() -> join(code, boromir, player));

		assertThat(waiting).failsWithin(Duration.ofSeconds(10))
				.withThrowableOfType(ExecutionException.class)
				.havingCause().isInstanceOf(JoinConflictException.class)
				.withMessage("You already have a character in this campaign");
	}

	// ---------- permissions: remove a character from the campaign ----------

	@ParameterizedTest
	@EnumSource(value = Role.class, names = { "DM", "PARTICIPANT" })
	void dmOrOwnerCanRemoveTheCharacter(Role role) {
		Party party = newParty();

		campaignService.removeCharacter(party.campaignId(), party.characterId(), party.user(role));

		assertThat(campaignService.get(party.campaignId(), party.dm()).getParticipants()).isEmpty();
		assertThat(characterService.get(party.characterId(), party.participant()).getCampaignId()).isNull();
	}

	@Test
	void anotherParticipantCannotRemoveTheCharacter() {
		Party party = newParty();
		UUID otherPlayer = newUser("Other player");
		join(party.inviteCode(), newCharacter(otherPlayer, "Gimli"), otherPlayer);

		assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() ->
				campaignService.removeCharacter(party.campaignId(), party.characterId(), otherPlayer));

		assertThat(campaignService.get(party.campaignId(), party.dm()).getParticipants()).hasSize(2);
	}

	@Test
	void otherUserCannotRemoveOrLearnThatTheCampaignExists() {
		Party party = newParty();

		assertThatExceptionOfType(CampaignNotFoundException.class).isThrownBy(() ->
				campaignService.removeCharacter(party.campaignId(), party.characterId(), party.other()));

		assertThat(campaignService.get(party.campaignId(), party.dm()).getParticipants()).hasSize(1);
	}

	@Test
	void removingACharacterThatIsNotInTheCampaignIsNotFound() {
		Party party = newParty();
		UUID elsewhere = newCharacter(party.dm(), "Not linked");

		assertThatExceptionOfType(CharacterNotInCampaignException.class).isThrownBy(() ->
				campaignService.removeCharacter(party.campaignId(), elsewhere, party.dm()));
		assertThatExceptionOfType(CharacterNotInCampaignException.class).isThrownBy(() ->
				campaignService.removeCharacter(party.campaignId(), UUID.randomUUID(), party.dm()));
	}

	// ---------- helpers ----------

	/** A campaign with one participant, plus a user with no relation to it. */
	private record Party(UUID campaignId, String inviteCode, UUID dm, UUID participant, UUID characterId,
			UUID other) {

		UUID user(Role role) {
			return switch (role) {
				case DM -> dm;
				case PARTICIPANT -> participant;
				case OTHER_USER -> other;
			};
		}
	}

	private Party newParty() {
		Campaign campaign = campaignService.create(new CampaignRequest("Lost Mine"), dm);
		UUID player = newUser("Player");
		UUID character = newCharacter(player, "Thorin");
		join(campaign.getInviteCode(), character, player);
		return new Party(campaign.getId(), campaign.getInviteCode(), dm, player, character, newUser("Other"));
	}

	/**
	 * Runs {@code first} in a transaction and, before it commits, starts {@code second} in another
	 * thread. Waits until {@code second} is blocked on a lock held by {@code first}, then commits.
	 */
	private <T> CompletableFuture<T> whileLocked(Runnable first, Supplier<T> second) {
		return new TransactionTemplate(transactionManager).execute(tx -> {
			first.run();
			CompletableFuture<T> waiting = CompletableFuture.supplyAsync(second);
			await().atMost(Duration.ofSeconds(10)).until(() -> jdbc.queryForObject(
					"select count(*) from pg_locks where not granted", Integer.class) > 0);
			return waiting;
		});
	}

	private Campaign join(String inviteCode, UUID characterId, UUID userId) {
		return campaignService.join(new JoinCampaignRequest(inviteCode, characterId), userId);
	}

	private UUID newUser(String displayName) {
		return userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", displayName)).getId();
	}

	private UUID newCharacter(UUID ownerId, String name) {
		return characterService.create(new CharacterCreateRequest(name, Race.DWARF, CharacterClass.FIGHTER,
				Alignment.LAWFUL_GOOD, new AbilityScores(10, 10, 10, 10, 10, 10), 10, 10)
				.subrace(Subrace.HILL_DWARF), ownerId).getId();
	}
}
