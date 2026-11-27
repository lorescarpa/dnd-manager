package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Runs against PostgreSQL (Testcontainers) with the Flyway schema: ddl-auto=validate already
 * checks that the mapping matches the tables when the context starts.
 *
 * <p>{@code em.flush(); em.clear();} forces the next read to come from the database instead of
 * the persistence context, so the tests see what was really saved.
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
class CharacterRepositoryTest {

	@Autowired
	private CharacterRepository characterRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EntityManager em;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = newUser("owner@example.com");
	}

	// ---------- mapping ----------

	@Test
	void savesAndReloadsAllFields() {
		CharacterEntity character = newCharacter(owner, "Aragorn");
		character.setSubclass("Hunter");
		character.replaceSavingThrowProficiencies(Set.of(AbilityKey.STR, AbilityKey.DEX));
		character.replaceSkillProficiencies(Set.of(SkillKey.PERCEPTION, SkillKey.SURVIVAL));
		character.replaceInventory(List.of(
				new InventoryItemEntity("Sword", 1, "1d8 slashing"),
				new InventoryItemEntity("Arrow", 20, null)));
		UUID id = characterRepository.saveAndFlush(character).getId();
		em.clear();

		CharacterEntity loaded = characterRepository.findById(id).orElseThrow();

		assertThat(loaded.getOwnerId()).isEqualTo(owner);
		assertThat(loaded.getCampaignId()).isNull();
		assertThat(loaded.getRace()).isEqualTo(Race.HUMAN);
		assertThat(loaded.getCharacterClass()).isEqualTo(CharacterClass.RANGER);
		assertThat(loaded.getSubclass()).isEqualTo("Hunter");
		assertThat(loaded.getAlignment()).isEqualTo(Alignment.NEUTRAL_GOOD);
		assertThat(loaded.getAbilityScores()).isEqualTo(new AbilityScores(15, 14, 13, 12, 10, 8));
		assertThat(loaded.getSavingThrowProficiencies()).containsExactlyInAnyOrder(AbilityKey.STR, AbilityKey.DEX);
		assertThat(loaded.getSkillProficiencies()).containsExactlyInAnyOrder(SkillKey.PERCEPTION, SkillKey.SURVIVAL);
		assertThat(loaded.getVersion()).isZero();
		assertThat(loaded.getCreatedAt()).isNotNull();
		assertThat(loaded.getUpdatedAt()).isNotNull();
	}

	@Test
	void inventoryIsOrderedByName() {
		CharacterEntity character = newCharacter(owner, "Aragorn");
		character.replaceInventory(List.of(
				new InventoryItemEntity("Torch", 3, null),
				new InventoryItemEntity("Arrow", 20, null),
				new InventoryItemEntity("Rope", 1, "50 ft")));
		UUID id = characterRepository.saveAndFlush(character).getId();
		em.clear();

		assertThat(characterRepository.findById(id).orElseThrow().getInventory())
				.extracting(InventoryItemEntity::getName)
				.containsExactly("Arrow", "Rope", "Torch");
	}

	@Test
	void replacingInventoryDeletesRemovedItems() {
		CharacterEntity character = newCharacter(owner, "Aragorn");
		character.replaceInventory(List.of(
				new InventoryItemEntity("Sword", 1, null),
				new InventoryItemEntity("Arrow", 20, null)));
		characterRepository.saveAndFlush(character);

		character.replaceInventory(List.of(new InventoryItemEntity("Bow", 1, null)));
		characterRepository.saveAndFlush(character);

		assertThat(jdbc.queryForList("select name from inventory_items", String.class)).containsExactly("Bow");
	}

	// ---------- optimistic lock ----------

	@Test
	void changingOnlyInventoryIncrementsVersion() {
		CharacterEntity character = characterRepository.saveAndFlush(newCharacter(owner, "Aragorn"));

		character.replaceInventory(List.of(new InventoryItemEntity("Bow", 1, null)));
		characterRepository.saveAndFlush(character);

		assertThat(character.getVersion()).isEqualTo(1);
	}

	@Test
	void changingOnlyProficienciesIncrementsVersion() {
		CharacterEntity character = characterRepository.saveAndFlush(newCharacter(owner, "Aragorn"));

		character.replaceSkillProficiencies(Set.of(SkillKey.STEALTH));
		characterRepository.saveAndFlush(character);

		assertThat(character.getVersion()).isEqualTo(1);
	}

	// ---------- delete ----------

	@Test
	void deletingCharacterDeletesChildRows() {
		CharacterEntity character = newCharacter(owner, "Aragorn");
		character.replaceSavingThrowProficiencies(Set.of(AbilityKey.STR));
		character.replaceSkillProficiencies(Set.of(SkillKey.ATHLETICS));
		character.replaceInventory(List.of(new InventoryItemEntity("Sword", 1, null)));
		characterRepository.saveAndFlush(character);

		characterRepository.delete(character);
		characterRepository.flush();

		assertThat(countRows("characters")).isZero();
		assertThat(countRows("character_saving_throw_proficiencies")).isZero();
		assertThat(countRows("character_skill_proficiencies")).isZero();
		assertThat(countRows("inventory_items")).isZero();
	}

	// ---------- list ----------

	@Test
	void summariesContainOnlyOwnCharactersSortedByName() {
		characterRepository.save(newCharacter(owner, "Legolas"));
		characterRepository.save(newCharacter(owner, "Aragorn"));
		characterRepository.save(newCharacter(newUser("other@example.com"), "Gimli"));
		characterRepository.flush();

		assertThat(characterRepository.findSummariesByOwnerId(owner))
				.extracting(CharacterSummary::name)
				.containsExactly("Aragorn", "Legolas");
	}

	@Test
	void summariesRunASingleQueryWhateverTheNumberOfCharacters() {
		for (int i = 0; i < 5; i++) {
			CharacterEntity character = newCharacter(owner, "Hero " + i);
			character.replaceSkillProficiencies(Set.of(SkillKey.ARCANA, SkillKey.HISTORY));
			character.replaceInventory(List.of(new InventoryItemEntity("Item " + i, 1, null)));
			characterRepository.save(character);
		}
		em.flush();
		em.clear();
		Statistics statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
		statistics.clear();

		List<CharacterSummary> summaries = characterRepository.findSummariesByOwnerId(owner);

		assertThat(summaries).hasSize(5);
		assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
	}

	// ---------- read permission ----------

	@Test
	void ownerCanRead() {
		UUID id = characterRepository.saveAndFlush(newCharacter(owner, "Aragorn")).getId();

		assertThat(characterRepository.isReadableBy(id, owner)).isTrue();
	}

	@Test
	void dmOfTheCharacterCampaignCanRead() {
		UUID dm = newUser("dm@example.com");
		UUID id = characterInCampaign(owner, newCampaign(dm, "AAAA1111"));

		assertThat(characterRepository.isReadableBy(id, dm)).isTrue();
	}

	@Test
	void playerOfTheSameCampaignCanRead() {
		UUID campaign = newCampaign(newUser("dm@example.com"), "AAAA1111");
		UUID id = characterInCampaign(owner, campaign);
		UUID player = newUser("player@example.com");
		characterInCampaign(player, campaign);

		assertThat(characterRepository.isReadableBy(id, player)).isTrue();
	}

	@Test
	void playerOfAnotherCampaignCannotRead() {
		UUID dm = newUser("dm@example.com");
		UUID id = characterInCampaign(owner, newCampaign(dm, "AAAA1111"));
		UUID player = newUser("player@example.com");
		characterInCampaign(player, newCampaign(dm, "BBBB2222"));

		assertThat(characterRepository.isReadableBy(id, player)).isFalse();
	}

	@Test
	void dmOfAnotherCampaignCannotRead() {
		UUID id = characterInCampaign(owner, newCampaign(newUser("dm@example.com"), "AAAA1111"));
		UUID otherDm = newUser("other-dm@example.com");
		newCampaign(otherDm, "BBBB2222");

		assertThat(characterRepository.isReadableBy(id, otherDm)).isFalse();
	}

	@Test
	void unrelatedUserCannotRead() {
		UUID id = characterRepository.saveAndFlush(newCharacter(owner, "Aragorn")).getId();

		assertThat(characterRepository.isReadableBy(id, newUser("stranger@example.com"))).isFalse();
	}

	@Test
	void userWithoutCampaignCannotReadOtherCharacterWithoutCampaign() {
		// Both campaign_id are NULL: NULL = NULL is not true in SQL, so they are not "the same campaign".
		UUID id = characterRepository.saveAndFlush(newCharacter(owner, "Aragorn")).getId();
		UUID other = newUser("other@example.com");
		characterRepository.saveAndFlush(newCharacter(other, "Gimli"));

		assertThat(characterRepository.isReadableBy(id, other)).isFalse();
	}

	@Test
	void missingCharacterIsNotReadable() {
		assertThat(characterRepository.isReadableBy(UUID.randomUUID(), owner)).isFalse();
	}

	// ---------- helpers ----------

	private UUID newUser(String email) {
		return userRepository.saveAndFlush(new UserEntity(email, "hash", "User")).getId();
	}

	/** No Campaign entity yet: insert the row directly. */
	private UUID newCampaign(UUID dmId, String inviteCode) {
		UUID id = UUID.randomUUID();
		jdbc.update("insert into campaigns (id, title, dm_id, invite_code) values (?, ?, ?, ?)",
				id, "Campaign " + inviteCode, dmId, inviteCode);
		return id;
	}

	private UUID characterInCampaign(UUID ownerId, UUID campaignId) {
		CharacterEntity character = newCharacter(ownerId, "Hero");
		character.setCampaignId(campaignId);
		return characterRepository.saveAndFlush(character).getId();
	}

	private static CharacterEntity newCharacter(UUID ownerId, String name) {
		CharacterEntity character = new CharacterEntity(ownerId);
		character.setName(name);
		character.setRace(Race.HUMAN);
		character.setCharacterClass(CharacterClass.RANGER);
		character.setLevel(1);
		character.setAlignment(Alignment.NEUTRAL_GOOD);
		character.setAbilityScores(new AbilityScores(15, 14, 13, 12, 10, 8));
		character.setArmorClass(14);
		character.setSpeed(30);
		character.setMaxHp(12);
		character.setCurrentHp(12);
		character.setTemporaryHp(0);
		return character;
	}

	private int countRows(String table) {
		return jdbc.queryForObject("select count(*) from " + table, Integer.class);
	}
}
