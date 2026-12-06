package it.lorenzoscarpa.dnd.campaign;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Runs against PostgreSQL (Testcontainers) with the Flyway schema. Characters are inserted with
 * SQL: these tests are about campaign queries, and the character entity has many required fields.
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
class CampaignRepositoryTest {

	@Autowired
	private CampaignRepository campaignRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EntityManager em;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID dm;

	@BeforeEach
	void createDm() {
		dm = newUser("dm@example.com", "Master");
	}

	// ---------- mapping ----------

	@Test
	void savesAndReloadsAllFields() {
		CampaignEntity campaign = newCampaign(dm, "Lost Mine", "AAAA1111");
		campaign.setDescription("Introductory adventure");
		UUID id = campaignRepository.saveAndFlush(campaign).getId();
		em.clear();

		CampaignEntity loaded = campaignRepository.findById(id).orElseThrow();

		assertThat(loaded.getTitle()).isEqualTo("Lost Mine");
		assertThat(loaded.getDescription()).isEqualTo("Introductory adventure");
		assertThat(loaded.getDmId()).isEqualTo(dm);
		assertThat(loaded.getInviteCode()).isEqualTo("AAAA1111");
		assertThat(loaded.getCreatedAt()).isNotNull();
		assertThat(loaded.getUpdatedAt()).isNotNull();
	}

	@Test
	void inviteCodeIsUnique() {
		campaignRepository.saveAndFlush(newCampaign(dm, "First", "AAAA1111"));

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() ->
				campaignRepository.saveAndFlush(newCampaign(dm, "Second", "AAAA1111")));
	}

	@Test
	void findsByExactInviteCode() {
		UUID id = campaignRepository.saveAndFlush(newCampaign(dm, "Lost Mine", "AAAA1111")).getId();

		assertThat(campaignRepository.findByInviteCode("AAAA1111")).map(CampaignEntity::getId).contains(id);
		assertThat(campaignRepository.findByInviteCode("aaaa1111")).isEmpty(); // the service normalizes first
		assertThat(campaignRepository.existsByInviteCode("AAAA1111")).isTrue();
		assertThat(campaignRepository.existsByInviteCode("BBBB2222")).isFalse();
	}

	@Test
	void deletingACampaignUnlinksItsCharacters() {
		UUID campaign = save(newCampaign(dm, "Lost Mine", "AAAA1111"));
		UUID character = newCharacter(newUser("player@example.com", "Player"), "Thorin", campaign);

		campaignRepository.deleteById(campaign);
		campaignRepository.flush();

		assertThat(jdbc.queryForObject("select campaign_id from characters where id = ?", UUID.class, character))
				.isNull();
	}

	// ---------- list ----------

	@Test
	void summariesContainCampaignsWhereTheUserIsDmOrParticipantSortedByTitle() {
		UUID player = newUser("player@example.com", "Player");
		UUID asDm = save(newCampaign(player, "Zeta", "AAAA1111"));
		UUID asPlayer = save(newCampaign(dm, "Alpha", "BBBB2222"));
		newCharacter(player, "Thorin", asPlayer);
		save(newCampaign(dm, "Not mine", "CCCC3333"));

		assertThat(campaignRepository.findSummariesForUser(player)).containsExactly(
				new CampaignSummary(asPlayer, "Alpha", dm),
				new CampaignSummary(asDm, "Zeta", player));
	}

	@Test
	void summariesDoNotIncludeCampaignsLeftByTheUser() {
		UUID player = newUser("player@example.com", "Player");
		UUID campaign = save(newCampaign(dm, "Alpha", "AAAA1111"));
		newCharacter(player, "Thorin", null); // a character exists, but in no campaign

		assertThat(campaignRepository.findSummariesForUser(player)).isEmpty();
		assertThat(campaignRepository.findSummariesForUser(dm)).extracting(CampaignSummary::id)
				.containsExactly(campaign);
	}

	// ---------- participants ----------

	@Test
	void participantsAreTheLinkedCharactersSortedByDisplayName() {
		UUID campaign = save(newCampaign(dm, "Lost Mine", "AAAA1111"));
		UUID zoe = newUser("zoe@example.com", "Zoe");
		UUID anna = newUser("anna@example.com", "Anna");
		UUID zoeCharacter = newCharacter(zoe, "Gimli", campaign);
		UUID annaCharacter = newCharacter(anna, "Legolas", campaign);
		newCharacter(anna, "Not linked", null);

		assertThat(campaignRepository.findParticipants(campaign)).containsExactly(
				new CampaignParticipant(anna, "Anna", annaCharacter, "Legolas"),
				new CampaignParticipant(zoe, "Zoe", zoeCharacter, "Gimli"));
	}

	@Test
	void participantsRunASingleQueryWhateverTheirNumber() {
		UUID campaign = save(newCampaign(dm, "Lost Mine", "AAAA1111"));
		for (int i = 0; i < 5; i++) {
			newCharacter(newUser("player" + i + "@example.com", "Player " + i), "Hero " + i, campaign);
		}
		em.clear();
		Statistics statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
		statistics.clear();

		assertThat(campaignRepository.findParticipants(campaign)).hasSize(5);
		assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
	}

	@Test
	void isParticipantOnlyForOwnersOfALinkedCharacter() {
		UUID campaign = save(newCampaign(dm, "Lost Mine", "AAAA1111"));
		UUID player = newUser("player@example.com", "Player");
		newCharacter(player, "Thorin", campaign);
		UUID other = newUser("other@example.com", "Other");
		newCharacter(other, "Gimli", save(newCampaign(dm, "Other campaign", "BBBB2222")));

		assertThat(campaignRepository.isParticipant(campaign, player)).isTrue();
		assertThat(campaignRepository.isParticipant(campaign, other)).isFalse();
		assertThat(campaignRepository.isParticipant(campaign, dm)).isFalse(); // the DM is not a participant
	}

	// ---------- helpers ----------

	private UUID newUser(String email, String displayName) {
		return userRepository.saveAndFlush(new UserEntity(email, "hash", displayName)).getId();
	}

	private static CampaignEntity newCampaign(UUID dmId, String title, String inviteCode) {
		CampaignEntity campaign = new CampaignEntity(dmId, inviteCode);
		campaign.setTitle(title);
		return campaign;
	}

	private UUID save(CampaignEntity campaign) {
		return campaignRepository.saveAndFlush(campaign).getId();
	}

	private UUID newCharacter(UUID ownerId, String name, UUID campaignId) {
		UUID id = UUID.randomUUID();
		jdbc.update("""
				insert into characters (id, owner_id, campaign_id, name, race, character_class, alignment,
				    str_score, dex_score, con_score, int_score, wis_score, cha_score,
				    armor_class, speed, max_hp, current_hp)
				values (?, ?, ?, ?, 'HUMAN', 'FIGHTER', 'NEUTRAL', 10, 10, 10, 10, 10, 10, 10, 30, 10, 10)
				""", id, ownerId, campaignId, name);
		return id;
	}
}
