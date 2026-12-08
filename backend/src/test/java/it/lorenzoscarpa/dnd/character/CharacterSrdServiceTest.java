package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityKey;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.Attack;
import it.lorenzoscarpa.dnd.api.model.AttackKind;
import it.lorenzoscarpa.dnd.api.model.AttackRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterSpell;
import it.lorenzoscarpa.dnd.api.model.CharacterSpellRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.DamageType;
import it.lorenzoscarpa.dnd.api.model.Die;
import it.lorenzoscarpa.dnd.api.model.FeatureChoice;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The sheet with the real SRD catalog: feature choices, spells and SRD weapons, through the
 * service and PostgreSQL. The rules themselves are in FeatureChoiceRulesTest, SpellRulesTest and
 * CharacterValidatorTest.
 *
 * <p>Not @Transactional, like CharacterSheetServiceTest: every call is a real transaction.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CharacterSrdServiceTest {

	@Autowired
	private CharacterService characterService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	// ---------- feature choices ----------

	@Test
	void featureChoicesAreSavedAndReturnedSorted() {
		CharacterSheet sheet = characterService.create(warlock(5).featureChoices(choices(
				choice("pact-boon", "pact-of-the-blade"),
				choice("eldritch-invocations", "eldritch-invocation-thirsting-blade"),
				choice("eldritch-invocations", "eldritch-invocation-armor-of-shadows"))), owner);

		assertThat(sheet.getFeatureChoices()).containsExactly(
				choice("eldritch-invocations", "eldritch-invocation-armor-of-shadows"),
				choice("eldritch-invocations", "eldritch-invocation-thirsting-blade"),
				choice("pact-boon", "pact-of-the-blade"));
		assertThat(characterService.get(sheet.getId(), owner)).isEqualTo(sheet);
	}

	@Test
	void updateReplacesTheChoices() {
		CharacterSheet created = characterService.create(fighter(1).featureChoices(choices(
				choice("fighter-fighting-style", "fighter-fighting-style-defense"))), owner);

		CharacterSheet updated = characterService.update(created.getId(), update(created).featureChoices(choices(
				choice("fighter-fighting-style", "fighter-fighting-style-archery"))), owner);

		assertThat(updated.getFeatureChoices()).containsExactly(
				choice("fighter-fighting-style", "fighter-fighting-style-archery"));
		assertThat(updated.getVersion()).isEqualTo(created.getVersion() + 1);
		assertThat(characterService.get(created.getId(), owner)).isEqualTo(updated);
	}

	@Test
	void invalidChoicesAreRejectedWithTheirIndex() {
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(warlock(4).featureChoices(choices(
						choice("eldritch-invocations", "eldritch-invocation-agonizing-blast"), // needs Eldritch Blast
						choice("eldritch-invocations", "eldritch-invocation-mire-the-mind"), // level 5
						choice("fighter-fighting-style", "fighter-fighting-style-defense"))), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("featureChoices[0].option", "requires the spell eldritch-blast"),
						new InvalidField("featureChoices[1].option", "requires level 5"),
						new InvalidField("featureChoices[2].feature", "is not a feature of WARLOCK")));
		assertThat(characterService.listOwnedBy(owner)).isEmpty();
	}

	/**
	 * The new choices are already in the entity when the catalog is read: the read must not flush
	 * them, or the foreign key would fail with a 500 before the rule gives its 400.
	 */
	@Test
	void anUpdateWithAnInvalidOptionIsRejectedAndNothingChanges() {
		CharacterSheet created = characterService.create(fighter(1).featureChoices(choices(
				choice("fighter-fighting-style", "fighter-fighting-style-defense"))), owner);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.update(created.getId(), update(created).featureChoices(choices(
						choice("fighter-fighting-style", "pact-of-the-blade"))), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(new InvalidField(
						"featureChoices[0].option", "is not an option of fighter-fighting-style")));
		assertThat(characterService.get(created.getId(), owner)).isEqualTo(created);
	}

	/** docs/domain.md: a change of the sheet that makes saved data invalid is rejected. */
	@Test
	void loweringTheLevelBelowTheChoicesIsRejected() {
		CharacterSheet created = characterService.create(warlock(5).featureChoices(choices(
				choice("eldritch-invocations", "eldritch-invocation-armor-of-shadows"),
				choice("eldritch-invocations", "eldritch-invocation-devils-sight"),
				choice("eldritch-invocations", "eldritch-invocation-mire-the-mind"))), owner);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.update(created.getId(), update(created).level(4), owner))
				.satisfies(e -> assertThat(e.getErrors()).extracting(InvalidField::message)
						.contains("allows at most 2 choices at level 4", "requires level 5"));
		assertThat(characterService.get(created.getId(), owner)).isEqualTo(created);
	}

	@Test
	void choicesAreDeletedWithTheCharacter() {
		CharacterSheet created = characterService.create(fighter(1).featureChoices(choices(
				choice("fighter-fighting-style", "fighter-fighting-style-defense"))), owner);

		characterService.delete(created.getId(), owner);

		assertThat(choiceRows(created.getId())).isZero();
	}

	/** Second line of defense, under the rule: the option must belong to the feature. */
	@Test
	void foreignKeyRejectsAnOptionOfAnotherFeature() {
		UUID id = characterService.create(fighter(1), owner).getId();

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.update("""
				insert into character_feature_choices (character_id, feature_key, option_key)
				values (?, 'fighter-fighting-style', 'pact-of-the-blade')""", id));
	}

	// ---------- spells ----------

	/** Life cleric level 3, WIS +3: domain spells listed with the saved ones, by level and name. */
	@Test
	void lifeClericListsTheDomainSpellsAsAlwaysPrepared() {
		CharacterSheet sheet = characterService.create(cleric(3).spells(List.of(
				spell("sacred-flame", false),
				spell("hold-person", false),
				spell("detect-magic", true),
				spell("guidance", true))), owner); // a cantrip: prepared is ignored

		assertThat(sheet.getSpells())
				.extracting(CharacterSpell::getName, CharacterSpell::getLevel, CharacterSpell::getPrepared,
						CharacterSpell::getAlwaysPrepared)
				.containsExactly(
						tuple("Guidance", 0, false, false),
						tuple("Sacred Flame", 0, false, false),
						tuple("Bless", 1, true, true),
						tuple("Cure Wounds", 1, true, true),
						tuple("Detect Magic", 1, true, false),
						tuple("Hold Person", 2, false, false),
						tuple("Lesser Restoration", 2, true, true),
						tuple("Spiritual Weapon", 2, true, true));
		assertThat(spellRows(sheet.getId())).isEqualTo(4); // the domain spells are not saved
		assertThat(characterService.get(sheet.getId(), owner)).isEqualTo(sheet);
	}

	@Test
	void aDomainSpellCannotBeSent() {
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(cleric(1).spells(List.of(spell("bless", true))), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("spells[0].spell", "is always prepared by the subclass")));
	}

	@Test
	void landDruidPreparesTheSpellsOfTheChosenTerrain() {
		CharacterSheet withoutTerrain = characterService.create(landDruid(3), owner);
		CharacterSheet arctic = characterService.create(landDruid(3).featureChoices(choices(
				choice("circle-of-the-land", "circle-of-the-land-arctic"))), owner);

		assertThat(withoutTerrain.getSpells()).isEmpty();
		assertThat(arctic.getSpells()).extracting(CharacterSpell::getSpell, CharacterSpell::getAlwaysPrepared)
				.containsExactly(tuple("hold-person", true), tuple("spike-growth", true));
	}

	/** The option needs Eldritch Blast; Fireball comes from the Fiend expanded list. */
	@Test
	void fiendWarlockWithAnInvocationThatNeedsASpell() {
		CharacterSheet sheet = characterService.create(warlock(5).subclass(Subclass.FIEND)
				.featureChoices(choices(choice("eldritch-invocations", "eldritch-invocation-agonizing-blast")))
				.spells(List.of(spell("eldritch-blast", false), spell("fireball", true))), owner);

		assertThat(sheet.getSpells()).extracting(CharacterSpell::getSpell, CharacterSpell::getPrepared)
				.containsExactly(tuple("eldritch-blast", false), tuple("fireball", false)); // warlocks do not prepare
		assertThat(sheet.getFeatureChoices()).hasSize(1);
	}

	@Test
	void bardMagicalSecretsAllowTwoSpellsFromOtherLists() {
		CharacterSheet sheet = characterService.create(bard(10).spells(List.of(
				spell("sleep", false), spell("fireball", false), spell("magic-missile", false))), owner);
		assertThat(sheet.getSpells()).hasSize(3);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(bard(10).spells(List.of(
						spell("fireball", false), spell("magic-missile", false), spell("shield", false))), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(new InvalidField("spells[2].spell",
						"is not in the BARD spell list and Magical Secrets allow 2 spells from other lists")));
	}

	/** Wizard level 1, INT +3: the spellbook has no limit, the prepared spells 4. */
	@Test
	void wizardSpellbookWithoutLimitAndPreparedSpellsWithIt() {
		List<CharacterSpellRequest> spellbook = List.of(
				spell("shield", true), spell("magic-missile", true), spell("sleep", true), spell("detect-magic", true),
				spell("burning-hands", false), spell("charm-person", false), spell("mage-armor", false));
		assertThat(characterService.create(wizard(1).spells(spellbook), owner).getSpells()).hasSize(7);

		List<CharacterSpellRequest> fivePrepared = new java.util.ArrayList<>(spellbook);
		fivePrepared.set(4, spell("burning-hands", true));
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(wizard(1).spells(fivePrepared), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("spells", "allows at most 4 prepared spells at level 1")));
	}

	@Test
	void updateChangesOnlyPreparedAndIncrementsTheVersion() {
		CharacterSheet created = characterService.create(wizard(1).spells(List.of(
				spell("shield", true), spell("sleep", false))), owner);

		CharacterSheet updated = characterService.update(created.getId(), update(created).spells(List.of(
				spell("shield", false), spell("sleep", true))), owner);

		assertThat(updated.getSpells()).extracting(CharacterSpell::getSpell, CharacterSpell::getPrepared)
				.containsExactly(tuple("shield", false), tuple("sleep", true));
		assertThat(updated.getVersion()).isEqualTo(created.getVersion() + 1);
		assertThat(characterService.get(created.getId(), owner)).isEqualTo(updated);
	}

	/** docs/domain.md: a change of the sheet that makes saved data invalid is rejected. */
	@Test
	void changesThatInvalidateTheSpellsAreRejected() {
		CharacterSheet created = characterService.create(wizard(5).spells(List.of(spell("fireball", true))), owner);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.update(created.getId(), update(created).level(4), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(new InvalidField(
						"spells[0].spell", "is above the highest spell level available at level 4: 2")));
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.update(created.getId(), update(created)
						.characterClass(CharacterClass.FIGHTER), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("spells", "FIGHTER has no spells at level 5")));
		assertThat(characterService.get(created.getId(), owner)).isEqualTo(created);
	}

	/**
	 * The spells are set before the feature choices are read from the catalog: that read must not
	 * flush the unknown key, or the foreign key would fail with a 500 before the rule gives its 400.
	 */
	@Test
	void anUpdateWithAnUnknownSpellIsRejectedAndNothingChanges() {
		CharacterSheet created = characterService.create(warlock(3).featureChoices(choices(
				choice("pact-boon", "pact-of-the-tome"))), owner);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.update(created.getId(), update(created).spells(List.of(
						spell("vorpal-bolt", false))), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("spells[0].spell", "is not an SRD spell")));
		assertThat(characterService.get(created.getId(), owner)).isEqualTo(created);
	}

	@Test
	void spellsAreDeletedWithTheCharacter() {
		CharacterSheet created = characterService.create(wizard(1).spells(List.of(spell("shield", true))), owner);

		characterService.delete(created.getId(), owner);

		assertThat(spellRows(created.getId())).isZero();
	}

	@Test
	void foreignKeyRejectsAnUnknownSpell() {
		UUID id = characterService.create(wizard(1), owner).getId();

		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.update(
				"insert into character_spells (character_id, spell_key, prepared) values (?, 'vorpal-bolt', false)",
				id));
	}

	// ---------- SRD weapons ----------

	@Test
	void attackFromAnSrdWeaponKeepsItsKey() {
		CharacterSheet sheet = characterService.create(fighter(1).attacks(List.of(
				attack("Longsword").srdWeapon("longsword"),
				attack("Club"))), owner);

		assertThat(sheet.getAttacks()).extracting(Attack::getSrdWeapon).containsExactly("longsword", null);
	}

	@Test
	void unknownSrdWeaponIsRejected() {
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(fighter(1).attacks(List.of(
						attack("Longsword").srdWeapon("longsword"),
						attack("Vorpal").srdWeapon("vorpal-sword"))), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("attacks[1].srdWeapon", "is not an SRD weapon")));
	}

	// ---------- helpers ----------

	private int spellRows(UUID characterId) {
		return jdbc.queryForObject("select count(*) from character_spells where character_id = ?", Integer.class,
				characterId);
	}

	private int choiceRows(UUID characterId) {
		return jdbc.queryForObject("select count(*) from character_feature_choices where character_id = ?",
				Integer.class, characterId);
	}

	private static CharacterCreateRequest fighter(int level) {
		return new CharacterCreateRequest("Aria", Race.HUMAN, CharacterClass.FIGHTER, Alignment.NEUTRAL_GOOD,
				new AbilityScores(16, 14, 14, 10, 12, 8), 16, 12)
				.level(level);
	}

	/** CHA 16: modifier +3. */
	private static CharacterCreateRequest warlock(int level) {
		return new CharacterCreateRequest("Vex", Race.TIEFLING, CharacterClass.WARLOCK, Alignment.CHAOTIC_NEUTRAL,
				new AbilityScores(8, 14, 14, 12, 10, 16), 12, 30)
				.level(level);
	}

	/** WIS 16: modifier +3. */
	private static CharacterCreateRequest cleric(int level) {
		return new CharacterCreateRequest("Mira", Race.HUMAN, CharacterClass.CLERIC, Alignment.LAWFUL_GOOD,
				new AbilityScores(12, 10, 14, 10, 16, 12), 16, 20)
				.subclass(Subclass.LIFE)
				.level(level);
	}

	private static CharacterCreateRequest landDruid(int level) {
		return new CharacterCreateRequest("Fern", Race.HUMAN, CharacterClass.DRUID, Alignment.NEUTRAL,
				new AbilityScores(10, 12, 14, 12, 16, 10), 13, 20)
				.subclass(Subclass.LAND)
				.level(level);
	}

	private static CharacterCreateRequest bard(int level) {
		return new CharacterCreateRequest("Lute", Race.HUMAN, CharacterClass.BARD, Alignment.CHAOTIC_GOOD,
				new AbilityScores(8, 14, 12, 10, 10, 16), 13, 50)
				.level(level);
	}

	/** INT 16: modifier +3. */
	private static CharacterCreateRequest wizard(int level) {
		return new CharacterCreateRequest("Lia", Race.HUMAN, CharacterClass.WIZARD, Alignment.NEUTRAL_GOOD,
				new AbilityScores(8, 14, 12, 16, 12, 10), 12, 20)
				.level(level);
	}

	/** Every editable field of the sheet, unchanged: tests change only what they test. */
	private static CharacterUpdateRequest update(CharacterSheet sheet) {
		return new CharacterUpdateRequest()
				.name(sheet.getName())
				.race(sheet.getRace())
				.subrace(sheet.getSubrace())
				.draconicAncestry(sheet.getDraconicAncestry())
				.characterClass(sheet.getCharacterClass())
				.subclass(sheet.getSubclass())
				.level(sheet.getLevel())
				.alignment(sheet.getAlignment())
				.abilityScores(sheet.getAbilityScores())
				.featureChoices(new LinkedHashSet<>(sheet.getFeatureChoices()))
				.spells(sheet.getSpells().stream()
						.filter(spell -> !spell.getAlwaysPrepared())
						.map(spell -> spell(spell.getSpell(), spell.getPrepared()))
						.toList())
				.armorClass(sheet.getArmorClass())
				.armorWorn(sheet.getArmorWorn())
				.shieldEquipped(sheet.getShieldEquipped())
				.speed(sheet.getSpeed())
				.maxHp(sheet.getMaxHp())
				.currentHp(sheet.getCurrentHp())
				.temporaryHp(sheet.getTemporaryHp())
				.version(sheet.getVersion());
	}

	private static LinkedHashSet<FeatureChoice> choices(FeatureChoice... choices) {
		return new LinkedHashSet<>(List.of(choices)); // keeps the order: the error fields have an index
	}

	private static CharacterSpellRequest spell(String key, boolean prepared) {
		return new CharacterSpellRequest(key).prepared(prepared);
	}

	private static FeatureChoice choice(String feature, String option) {
		return new FeatureChoice(feature, option);
	}

	private static AttackRequest attack(String name) {
		return new AttackRequest(name, AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D8, DamageType.SLASHING);
	}
}
