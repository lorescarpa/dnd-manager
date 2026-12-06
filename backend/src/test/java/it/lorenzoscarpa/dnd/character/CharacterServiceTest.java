package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.awaitility.Awaitility.await;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.campaign.CampaignEntity;
import it.lorenzoscarpa.dnd.campaign.CampaignRepository;
import it.lorenzoscarpa.dnd.campaign.InviteCodeGenerator;
import it.lorenzoscarpa.dnd.api.model.AbilityKey;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.AbilityValues;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.ArmorCategory;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterSummary;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.InventoryItem;
import it.lorenzoscarpa.dnd.api.model.InventoryItemRequest;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.SkillKey;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.api.model.Subrace;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserNotFoundException;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.time.Duration;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Service rules and permissions against PostgreSQL.
 *
 * <p>Deliberately not @Transactional: each service call runs in its own transaction, as in
 * production. A test transaction would hide lazy loading outside the service and keep entities
 * in memory between calls. Nothing is rolled back, so every test uses new users.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CharacterServiceTest {

	/** Columns of the permission table in domain.md. */
	enum Role {
		OWNER, DM, SAME_CAMPAIGN_PLAYER, OTHER_USER
	}

	@Autowired
	private CharacterService characterService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CampaignRepository campaignRepository;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private PlatformTransactionManager transactionManager;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = newUser();
	}

	// ---------- create ----------

	@Test
	void createAppliesDefaults() {
		CharacterSheet sheet = characterService.create(createRequest(), owner);

		assertThat(sheet.getOwnerId()).isEqualTo(owner);
		assertThat(sheet.getCampaignId()).isNull();
		assertThat(sheet.getSubclass()).isNull();
		assertThat(sheet.getLevel()).isEqualTo(1);
		assertThat(sheet.getSpeed()).isEqualTo(25); // dwarf
		assertThat(sheet.getCurrentHp()).isEqualTo(12); // = maxHp
		assertThat(sheet.getTemporaryHp()).isZero();
		assertThat(sheet.getSavingThrowProficiencies()).isEmpty();
		assertThat(sheet.getSkillProficiencies()).isEmpty();
		assertThat(sheet.getInventory()).isEmpty();
		assertThat(sheet.getVersion()).isZero();
	}

	@Test
	void createTreatsNullCollectionsAsEmpty() {
		CharacterCreateRequest request = createRequest()
				.savingThrowProficiencies(null)
				.skillProficiencies(null)
				.inventory(null);

		CharacterSheet sheet = characterService.create(request, owner);

		assertThat(sheet.getSavingThrowProficiencies()).isEmpty();
		assertThat(sheet.getSkillProficiencies()).isEmpty();
		assertThat(sheet.getInventory()).isEmpty();
	}

	@Test
	void createKeepsExplicitValuesInsteadOfDefaults() {
		CharacterCreateRequest request = createRequest()
				.subclass(Subclass.CHAMPION).level(5).speed(0).currentHp(0).temporaryHp(4);

		CharacterSheet sheet = characterService.create(request, owner);

		assertThat(sheet.getSubclass()).isEqualTo(Subclass.CHAMPION);
		assertThat(sheet.getLevel()).isEqualTo(5);
		assertThat(sheet.getSpeed()).isZero();
		assertThat(sheet.getCurrentHp()).isZero();
		assertThat(sheet.getTemporaryHp()).isEqualTo(4);
	}

	/** Same DTO, so also the same order, version and timestamps. */
	@Test
	void createReturnsTheSameSheetAsTheNextRead() {
		CharacterSheet created = characterService.create(fullCreateRequest(), owner);

		assertThat(characterService.get(created.getId(), owner)).isEqualTo(created);
	}

	@Test
	void createRejectsCurrentHpAboveMaxHp() {
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(createRequest().currentHp(13), owner));

		assertThat(characterService.listOwnedBy(owner)).isEmpty();
	}

	@Test
	void createFailsIfTheAuthenticatedUserNoLongerExists() {
		assertThatExceptionOfType(UserNotFoundException.class)
				.isThrownBy(() -> characterService.create(createRequest(), UUID.randomUUID()));
	}

	// ---------- sheet ----------

	/**
	 * Checks that the mapper passes the right inputs to the formulas and puts the results in the
	 * right fields. Each ability has a different modifier, so swapped fields are noticed. The
	 * formulas themselves are tested in CharacterRulesTest.
	 */
	@Test
	void sheetContainsComputedFields() {
		CharacterSheet sheet = characterService.create(fullCreateRequest(), owner);

		assertThat(sheet.getAbilityScores()).isEqualTo(new AbilityScores(16, 14, 12, 10, 8, 6));
		assertThat(sheet.getAbilityModifiers()).isEqualTo(new AbilityValues(3, 2, 1, 0, -1, -2));
		assertThat(sheet.getProficiencyBonus()).isEqualTo(3);
		assertThat(sheet.getInitiative()).isEqualTo(2);
		assertThat(sheet.getSavingThrows()).isEqualTo(new AbilityValues(6, 2, 4, 0, -1, -2));
		assertThat(sheet.getSkills())
				.hasSize(18)
				.containsEntry("ATHLETICS", 3)
				.containsEntry("ACROBATICS", 2)
				.containsEntry("STEALTH", 5) // proficient
				.containsEntry("ARCANA", 0)
				.containsEntry("INSIGHT", -1)
				.containsEntry("PERCEPTION", 2) // proficient
				.containsEntry("PERSUASION", -2);
		assertThat(sheet.getPassivePerception()).isEqualTo(12);
	}

	@Test
	void inventoryIsSortedByNameInEveryResponse() {
		CharacterSheet created = characterService.create(fullCreateRequest(), owner);
		assertThat(created.getInventory()).extracting(InventoryItem::getName)
				.containsExactly("arrow", "Rope", "Torch");

		CharacterSheet updated = characterService.update(created.getId(),
				updateRequest(0).inventory(List.of(item("Shield"), item("axe"))), owner);
		assertThat(updated.getInventory()).extracting(InventoryItem::getName)
				.containsExactly("axe", "Shield");

		assertThat(characterService.get(created.getId(), owner).getInventory())
				.isEqualTo(updated.getInventory());
	}

	// ---------- list ----------

	@Test
	void listContainsOnlyOwnCharacters() {
		CharacterSheet own = characterService.create(createRequest(), owner);
		characterService.create(createRequest(), newUser());

		assertThat(characterService.listOwnedBy(owner)).containsExactly(new CharacterSummary(
				own.getId(), "Thorin", Race.DWARF, CharacterClass.FIGHTER, 1, null));
	}

	// ---------- update ----------

	@Test
	void updateReplacesEveryEditableField() {
		CharacterSheet created = characterService.create(fullCreateRequest(), owner);

		CharacterSheet updated = characterService.update(created.getId(), updateRequest(0), owner);

		assertThat(updated.getName()).isEqualTo("Lia");
		assertThat(updated.getRace()).isEqualTo(Race.ELF);
		assertThat(updated.getCharacterClass()).isEqualTo(CharacterClass.WIZARD);
		assertThat(updated.getSubclass()).isNull(); // omitted = no subclass
		assertThat(updated.getLevel()).isEqualTo(9);
		assertThat(updated.getAlignment()).isEqualTo(Alignment.CHAOTIC_GOOD);
		assertThat(updated.getAbilityScores()).isEqualTo(new AbilityScores(8, 10, 12, 18, 14, 16));
		assertThat(updated.getSavingThrowProficiencies()).containsExactly(AbilityKey.INT, AbilityKey.WIS);
		assertThat(updated.getSkillProficiencies()).containsExactly(SkillKey.ARCANA);
		assertThat(updated.getArmorClass()).isEqualTo(13);
		assertThat(updated.getSpeed()).isEqualTo(35);
		assertThat(updated.getMaxHp()).isEqualTo(40);
		assertThat(updated.getCurrentHp()).isEqualTo(31);
		assertThat(updated.getTemporaryHp()).isEqualTo(5);
		assertThat(updated.getInventory()).extracting(InventoryItem::getName).containsExactly("Spellbook");
		assertThat(updated.getVersion()).isEqualTo(1);
		assertThat(updated.getUpdatedAt()).isAfter(created.getUpdatedAt());
		assertThat(updated.getCreatedAt()).isEqualTo(created.getCreatedAt());
		assertThat(characterService.get(created.getId(), owner)).isEqualTo(updated);
	}

	@Test
	void updateKeepsOwnerAndCampaign() {
		UUID campaign = newCampaign(newUser());
		UUID id = newCharacterIn(campaign, owner);

		CharacterSheet updated = characterService.update(id, updateRequest(0), owner);

		assertThat(updated.getOwnerId()).isEqualTo(owner);
		assertThat(updated.getCampaignId()).isEqualTo(campaign);
	}

	@Test
	void updateRejectsCurrentHpAboveMaxHp() {
		CharacterSheet created = characterService.create(createRequest(), owner);

		assertThatExceptionOfType(InvalidCharacterException.class).isThrownBy(() ->
				characterService.update(created.getId(), updateRequest(0).currentHp(41), owner));

		assertThat(characterService.get(created.getId(), owner)).isEqualTo(created);
	}

	/** The other change is already committed: found by comparing the client's version. */
	@Test
	void updateWithAnOldVersionIsRejected() {
		UUID id = characterService.create(createRequest(), owner).getId();
		CharacterSheet current = characterService.update(id, updateRequest(0), owner);

		assertThatExceptionOfType(CharacterVersionConflictException.class).isThrownBy(() ->
				characterService.update(id, updateRequest(0).name("Lost update"), owner));

		assertThat(characterService.get(id, owner)).isEqualTo(current);
	}

	/**
	 * The other change is committed while our transaction is running. The outer transaction has
	 * already loaded version 0, so the version comparison passes and only @Version can find the
	 * conflict. REQUIRES_NEW runs the other update in a separate transaction, like another request.
	 */
	@Test
	void concurrentUpdateIsRejected() {
		UUID id = characterService.create(createRequest(), owner).getId();
		TransactionTemplate ours = new TransactionTemplate(transactionManager);
		TransactionTemplate theirs = new TransactionTemplate(transactionManager);
		theirs.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

		assertThatExceptionOfType(CharacterVersionConflictException.class).isThrownBy(() ->
				ours.executeWithoutResult(outer -> {
					characterService.get(id, owner);
					theirs.executeWithoutResult(inner ->
							characterService.update(id, updateRequest(0).name("Theirs"), owner));
					characterService.update(id, updateRequest(0).name("Ours"), owner);
				}));

		CharacterSheet saved = characterService.get(id, owner);
		assertThat(saved.getName()).isEqualTo("Theirs");
		assertThat(saved.getVersion()).isEqualTo(1);
	}

	// ---------- delete ----------

	@Test
	void deleteRemovesTheCharacterAndItsChildRows() {
		UUID id = characterService.create(fullCreateRequest(), owner).getId();

		characterService.delete(id, owner);

		assertThat(characterService.listOwnedBy(owner)).isEmpty();
		for (String table : List.of("inventory_items", "character_skill_proficiencies",
				"character_saving_throw_proficiencies")) {
			assertThat(jdbc.queryForObject("select count(*) from " + table + " where character_id = ?",
					Integer.class, id)).as(table).isZero();
		}
	}

	/** Like concurrentUpdateIsRejected: only changes committed during our transaction are detected. */
	@Test
	void deleteIsRejectedIfTheCharacterIsUpdatedMeanwhile() {
		UUID id = characterService.create(createRequest(), owner).getId();
		TransactionTemplate ours = new TransactionTemplate(transactionManager);
		TransactionTemplate theirs = new TransactionTemplate(transactionManager);
		theirs.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

		assertThatExceptionOfType(CharacterVersionConflictException.class).isThrownBy(() ->
				ours.executeWithoutResult(outer -> {
					characterService.get(id, owner);
					theirs.executeWithoutResult(inner -> characterService.update(id, updateRequest(0), owner));
					characterService.delete(id, owner);
				}));

		assertThat(characterService.get(id, owner).getName()).isEqualTo("Lia");
	}

	/**
	 * Two deletes at the same time. The first holds the row lock but has not committed, so the
	 * second still sees the character, passes the permission check and waits on its DELETE. When
	 * the first commits, that DELETE finds no row. A nested transaction cannot reproduce this: the
	 * permission query would already see the committed delete and answer 404.
	 */
	@Test
	void deleteIsRejectedIfTheCharacterIsDeletedMeanwhile() {
		UUID id = characterService.create(createRequest(), owner).getId();

		CompletableFuture<Void> second = new TransactionTemplate(transactionManager).execute(tx -> {
			characterService.delete(id, owner);
			CompletableFuture<Void> waiting = CompletableFuture.runAsync(() -> characterService.delete(id, owner));
			await().atMost(Duration.ofSeconds(10)).until(() -> jdbc.queryForObject(
					"select count(*) from pg_locks where not granted", Integer.class) > 0);
			return waiting;
		});

		assertThat(second).failsWithin(Duration.ofSeconds(10))
				.withThrowableOfType(ExecutionException.class)
				.withCauseInstanceOf(CharacterVersionConflictException.class);
		assertThat(characterService.listOwnedBy(owner)).isEmpty();
	}

	// ---------- permissions: one section per row of the table in domain.md ----------

	// Read the sheet: owner, DM and players of the same campaign

	@ParameterizedTest
	@EnumSource(value = Role.class, names = "OTHER_USER", mode = Mode.EXCLUDE)
	void canRead(Role role) {
		Party party = newParty();

		assertThat(characterService.get(party.characterId(), party.user(role)).getId())
				.isEqualTo(party.characterId());
	}

	@Test
	void otherUserCannotRead() {
		Party party = newParty();

		assertThatExceptionOfType(CharacterNotFoundException.class).isThrownBy(() ->
				characterService.get(party.characterId(), party.user(Role.OTHER_USER)));
	}

	// Edit the sheet: owner only

	@Test
	void ownerCanUpdate() {
		Party party = newParty();

		CharacterSheet updated = characterService.update(
				party.characterId(), updateRequest(0), party.user(Role.OWNER));

		assertThat(updated.getName()).isEqualTo("Lia");
	}

	@ParameterizedTest
	@EnumSource(value = Role.class, names = { "DM", "SAME_CAMPAIGN_PLAYER" })
	void readersCannotUpdate(Role role) {
		Party party = newParty();

		assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() ->
				characterService.update(party.characterId(), updateRequest(0), party.user(role)));

		assertUnchanged(party);
	}

	@Test
	void otherUserCannotUpdateOrLearnThatTheCharacterExists() {
		Party party = newParty();

		assertThatExceptionOfType(CharacterNotFoundException.class).isThrownBy(() ->
				characterService.update(party.characterId(), updateRequest(0), party.user(Role.OTHER_USER)));

		assertUnchanged(party);
	}

	// Delete the character: owner only

	@Test
	void ownerCanDelete() {
		Party party = newParty();

		characterService.delete(party.characterId(), party.user(Role.OWNER));

		assertThatExceptionOfType(CharacterNotFoundException.class).isThrownBy(() ->
				characterService.get(party.characterId(), party.user(Role.OWNER)));
	}

	@ParameterizedTest
	@EnumSource(value = Role.class, names = { "DM", "SAME_CAMPAIGN_PLAYER" })
	void readersCannotDelete(Role role) {
		Party party = newParty();

		assertThatExceptionOfType(AccessDeniedException.class).isThrownBy(() ->
				characterService.delete(party.characterId(), party.user(role)));

		assertUnchanged(party);
	}

	@Test
	void otherUserCannotDeleteOrLearnThatTheCharacterExists() {
		Party party = newParty();

		assertThatExceptionOfType(CharacterNotFoundException.class).isThrownBy(() ->
				characterService.delete(party.characterId(), party.user(Role.OTHER_USER)));

		assertUnchanged(party);
	}

	@Test
	void missingCharacterIsNotFound() {
		UUID missing = UUID.randomUUID();

		assertThatExceptionOfType(CharacterNotFoundException.class)
				.isThrownBy(() -> characterService.get(missing, owner));
		assertThatExceptionOfType(CharacterNotFoundException.class)
				.isThrownBy(() -> characterService.update(missing, updateRequest(0), owner));
		assertThatExceptionOfType(CharacterNotFoundException.class)
				.isThrownBy(() -> characterService.delete(missing, owner));
	}

	// ---------- helpers ----------

	/** A character in a campaign, with one user for each role. */
	private record Party(UUID characterId, UUID owner, UUID dm, UUID player, UUID other) {

		UUID user(Role role) {
			return switch (role) {
				case OWNER -> owner;
				case DM -> dm;
				case SAME_CAMPAIGN_PLAYER -> player;
				case OTHER_USER -> other;
			};
		}
	}

	private Party newParty() {
		UUID dm = newUser();
		UUID player = newUser();
		UUID campaign = newCampaign(dm);
		UUID characterId = newCharacterIn(campaign, owner);
		newCharacterIn(campaign, player);
		return new Party(characterId, owner, dm, player, newUser());
	}

	private void assertUnchanged(Party party) {
		CharacterSheet sheet = characterService.get(party.characterId(), party.owner());
		assertThat(sheet.getName()).isEqualTo("Thorin");
		assertThat(sheet.getVersion()).isZero();
	}

	private UUID newUser() {
		return userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	private UUID newCampaign(UUID dmId) {
		CampaignEntity campaign = new CampaignEntity(dmId, new InviteCodeGenerator(new Random()).next());
		campaign.setTitle("Campaign");
		return campaignRepository.save(campaign).getId();
	}

	/** Joining a campaign is not implemented yet: set the column directly. */
	private UUID newCharacterIn(UUID campaignId, UUID ownerId) {
		UUID id = characterService.create(createRequest(), ownerId).getId();
		jdbc.update("update characters set campaign_id = ? where id = ?", campaignId, id);
		return id;
	}

	/** Only the required fields. */
	private static CharacterCreateRequest createRequest() {
		return new CharacterCreateRequest("Thorin", Race.DWARF, CharacterClass.FIGHTER, Alignment.LAWFUL_GOOD,
				new AbilityScores(16, 14, 12, 10, 8, 6), 16, 12).subrace(Subrace.HILL_DWARF);
	}

	private static CharacterCreateRequest fullCreateRequest() {
		return createRequest()
				.subclass(Subclass.CHAMPION)
				.level(5)
				.savingThrowProficiencies(Set.of(AbilityKey.STR, AbilityKey.CON))
				.skillProficiencies(Set.of(SkillKey.STEALTH, SkillKey.PERCEPTION))
				.inventory(List.of(item("Torch"), item("arrow"), item("Rope").notes("50 ft")));
	}

	/** Every value differs from the ones of the create requests. */
	private static CharacterUpdateRequest updateRequest(int version) {
		return new CharacterUpdateRequest()
				.name("Lia")
				.race(Race.ELF)
				.subrace(Subrace.HIGH_ELF)
				.characterClass(CharacterClass.WIZARD)
				.level(9)
				.alignment(Alignment.CHAOTIC_GOOD)
				.abilityScores(new AbilityScores(8, 10, 12, 18, 14, 16))
				.savingThrowProficiencies(Set.of(AbilityKey.INT, AbilityKey.WIS))
				.skillProficiencies(Set.of(SkillKey.ARCANA))
				.armorClass(13)
				.armorWorn(ArmorCategory.NONE)
				.shieldEquipped(false)
				.speed(35)
				.maxHp(40)
				.currentHp(31)
				.temporaryHp(5)
				.inventory(List.of(item("Spellbook")))
				.version(version);
	}

	private static InventoryItemRequest item(String name) {
		return new InventoryItemRequest(name, 1);
	}
}
