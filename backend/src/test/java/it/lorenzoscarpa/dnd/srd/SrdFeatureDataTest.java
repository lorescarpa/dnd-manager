package it.lorenzoscarpa.dnd.srd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.character.AbilityKey;
import it.lorenzoscarpa.dnd.character.CharacterClass;
import it.lorenzoscarpa.dnd.character.DamageType;
import it.lorenzoscarpa.dnd.character.Die;
import it.lorenzoscarpa.dnd.character.DraconicAncestry;
import it.lorenzoscarpa.dnd.character.Race;
import it.lorenzoscarpa.dnd.character.Subclass;
import it.lorenzoscarpa.dnd.character.Subrace;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The data of the automated features imported by V8__srd_feature_data.sql (values per level, racial
 * traits, draconic ancestries, monk weapons), checked on samples against the SRD 5.1 tables, and
 * the constraints of V7.
 */
@DataJpaTest
@Import({ TestcontainersConfiguration.class, SrdCatalog.class })
class SrdFeatureDataTest {

	@Autowired
	private SrdCatalog catalog;

	@Autowired
	private JdbcTemplate jdbc;

	// ---------- sizes ----------

	@ParameterizedTest(name = "{0}: {1}")
	@CsvSource({
			"srd_class_level_values, 131", // only the levels where a value changes
			"srd_traits, 28", // 38 in the dataset, without the 10 draconic ancestry variants
			"srd_trait_races, 34",
			"srd_trait_spell_options, 14",
			"srd_draconic_ancestries, 10",
			"srd_breath_weapon_damage, 4" })
	void dataSizes(String table, int rows) {
		assertThat(jdbc.queryForObject("select count(*) from " + table, Integer.class)).isEqualTo(rows);
	}

	@Test
	void everyKeyInTheDatabaseHasAConstantAndViceVersa() {
		List<String> keys = jdbc.queryForList("select distinct value_key from srd_class_level_values", String.class);

		assertThat(keys).containsExactlyInAnyOrderElementsOf(
				Arrays.stream(ClassLevelValue.values()).map(ClassLevelValue::key).toList());
	}

	@Test
	void unknownKeyIsRejected() {
		assertThat(ClassLevelValue.fromKey("ki_points")).isEqualTo(ClassLevelValue.KI_POINTS);
		assertThatIllegalArgumentException().isThrownBy(() -> ClassLevelValue.fromKey("KI_POINTS"));
	}

	// ---------- values per level ----------

	@ParameterizedTest(name = "{0} {1}: {2} = {3}")
	@CsvSource({
			"BARBARIAN, 1, RAGE_COUNT, 2",
			"BARBARIAN, 19, RAGE_COUNT, 6",
			"BARBARIAN, 1, RAGE_DAMAGE_BONUS, 2",
			"BARBARIAN, 16, RAGE_DAMAGE_BONUS, 4",
			"BARBARIAN, 8, BRUTAL_CRITICAL_DICE, 0",
			"BARBARIAN, 13, BRUTAL_CRITICAL_DICE, 2",
			"BARD, 4, BARDIC_INSPIRATION_DIE, 6",
			"BARD, 15, BARDIC_INSPIRATION_DIE, 12",
			"BARD, 1, SONG_OF_REST_DIE, 0",
			"BARD, 9, SONG_OF_REST_DIE, 8",
			"CLERIC, 6, CHANNEL_DIVINITY_CHARGES, 2",
			"FIGHTER, 4, EXTRA_ATTACKS, 0",
			"FIGHTER, 11, EXTRA_ATTACKS, 2",
			"FIGHTER, 17, ACTION_SURGES, 2",
			"FIGHTER, 9, INDOMITABLE_USES, 1",
			"MONK, 1, KI_POINTS, 0",
			"MONK, 5, KI_POINTS, 5",
			"MONK, 5, MARTIAL_ARTS_DIE, 6",
			"MONK, 17, MARTIAL_ARTS_DIE, 10",
			"MONK, 9, UNARMORED_MOVEMENT, 15",
			"PALADIN, 6, AURA_RANGE, 10",
			"PALADIN, 18, AURA_RANGE, 30",
			"ROGUE, 5, SNEAK_ATTACK_DICE, 3",
			"ROGUE, 20, SNEAK_ATTACK_DICE, 10",
			"SORCERER, 2, SORCERY_POINTS, 2",
			"SORCERER, 2, CREATING_SPELL_SLOT_COST_1, 2",
			"SORCERER, 2, CREATING_SPELL_SLOT_COST_5, 7",
			"WARLOCK, 11, MYSTIC_ARCANUM_LEVEL_6, 1",
			"WARLOCK, 11, MYSTIC_ARCANUM_LEVEL_7, 0",
			"WARLOCK, 17, MYSTIC_ARCANUM_LEVEL_9, 1",
			"WIZARD, 7, ARCANE_RECOVERY_LEVELS, 4" })
	void classValueAtTheLevel(CharacterClass characterClass, int level, ClassLevelValue key, int value) {
		assertThat(catalog.levelValues(characterClass, null, level).classValue(key)).hasValue(value);
	}

	@Test
	void rageHasNoLimitAt20thLevel() {
		assertThat(catalog.levelValues(CharacterClass.BARBARIAN, null, 20).classValue(ClassLevelValue.RAGE_COUNT))
				.isEqualTo(OptionalInt.empty());
	}

	@Test
	void keysOfAnotherClassAreZero() {
		assertThat(catalog.levelValues(CharacterClass.FIGHTER, null, 20).classValue(ClassLevelValue.KI_POINTS))
				.hasValue(0);
	}

	@Test
	void subclassValuesAreKeptApartFromTheClassOnes() {
		CatalogLevelValues devotion6 = catalog.levelValues(CharacterClass.PALADIN, Subclass.DEVOTION, 6);
		CatalogLevelValues devotion18 = catalog.levelValues(CharacterClass.PALADIN, Subclass.DEVOTION, 18);

		assertThat(devotion6.classValue(ClassLevelValue.AURA_RANGE)).hasValue(10); // Aura of Protection
		assertThat(devotion6.subclassValue(ClassLevelValue.AURA_RANGE)).hasValue(0); // Aura of Devotion from 7th
		assertThat(catalog.levelValues(CharacterClass.PALADIN, Subclass.DEVOTION, 7)
				.subclassValue(ClassLevelValue.AURA_RANGE)).hasValue(10);
		assertThat(devotion18.subclassValue(ClassLevelValue.AURA_RANGE)).hasValue(30);
	}

	@Test
	void onlyTheSubclassOfTheCharacterCounts() {
		assertThat(catalog.levelValues(CharacterClass.BARD, Subclass.LORE, 6)
				.subclassValue(ClassLevelValue.ADDITIONAL_MAGICAL_SECRETS_MAX_LVL)).hasValue(3);
		assertThat(catalog.levelValues(CharacterClass.BARD, null, 6).ofSubclass()).isEmpty();
		assertThat(catalog.levelValues(CharacterClass.PALADIN, Subclass.LORE, 18).ofSubclass()).isEmpty();
	}

	// ---------- racial traits ----------

	@Test
	void hillDwarfHasTheDwarfAndTheSubraceTraits() {
		assertThat(catalog.traits(Race.DWARF, Subrace.HILL_DWARF)).extracting(CatalogTrait::key).containsExactly(
				"darkvision", "dwarven-combat-training", "dwarven-resilience", "dwarven-toughness", "stonecunning",
				"tool-proficiency");
	}

	@Test
	void traitsOfOtherRacesAndSubracesAreLeftOut() {
		assertThat(catalog.traits(Race.HALF_ORC, null)).extracting(CatalogTrait::key)
				.containsExactly("darkvision", "menacing", "relentless-endurance", "savage-attacks");
		assertThat(catalog.traits(Race.HUMAN, null)).isEmpty();
	}

	@Test
	void dragonbornHasTheAncestryTraitButNotItsVariants() {
		assertThat(catalog.traits(Race.DRAGONBORN, null)).extracting(CatalogTrait::key)
				.containsExactly("breath-weapon", "damage-resistance", "draconic-ancestry");
	}

	@Test
	void highElfCantripIsAChoiceOfWizardCantrips() {
		CatalogTrait cantrip = catalog.traits(Race.ELF, Subrace.HIGH_ELF).stream()
				.filter(trait -> trait.key().equals("high-elf-cantrip")).findFirst().orElseThrow();

		assertThat(cantrip.name()).isEqualTo("High Elf Cantrip");
		assertThat(cantrip.spellOptions()).hasSize(14).contains("fire-bolt", "prestidigitation", "ray-of-frost");
		assertThat(jdbc.queryForObject("""
				select count(*) from srd_trait_spell_options o join srd_spells s on s.key = o.spell_key
				where s.level = 0""", Integer.class)).isEqualTo(14);
	}

	@Test
	void traitWithoutChoiceHasNoSpellOptions() {
		assertThat(catalog.traits(Race.TIEFLING, null)).allSatisfy(trait -> assertThat(trait.spellOptions()).isEmpty());
	}

	// ---------- draconic ancestries ----------

	@ParameterizedTest(name = "{0} at level {1}")
	@CsvSource({
			"RED, 1, FIRE, CONE, 15, DEX, 2",
			"GREEN, 6, POISON, CONE, 15, CON, 3",
			"BLUE, 11, LIGHTNING, LINE, 30, DEX, 4",
			"WHITE, 20, COLD, CONE, 15, CON, 5" })
	void breathWeaponOfTheAncestryAtTheLevel(DraconicAncestry ancestry, int level, DamageType damageType,
			AreaShape shape, int size, AbilityKey save, int dice) {
		assertThat(catalog.breathWeapon(ancestry, level))
				.isEqualTo(new CatalogBreathWeapon(damageType, shape, size, save, dice, Die.D6));
	}

	@ParameterizedTest
	@EnumSource(DraconicAncestry.class)
	void ancestryDamageTypeMatchesTheDomainEnum(DraconicAncestry ancestry) {
		assertThat(catalog.breathWeapon(ancestry, 1).damageType()).isEqualTo(ancestry.damageType());
	}

	// ---------- monk weapons ----------

	@Test
	void monkWeaponsAreTheSimpleMeleeOnesAndTheShortsword() {
		assertThat(catalog.monkWeapons(List.of("club", "shortsword", "spear", "longsword", "dart", "unknown")))
				.containsExactlyInAnyOrder("club", "shortsword", "spear");
		assertThat(jdbc.queryForObject("select count(*) from srd_weapons where monk", Integer.class)).isEqualTo(10);
		assertThat(catalog.monkWeapons(List.of())).isEmpty();
	}

	// ---------- constraints ----------

	@Test
	void negativeValueIsRejected() {
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.update("""
				insert into srd_class_level_values (character_class, value_key, level, value)
				values ('MONK', 'ki_points', 1, -1)"""));
	}

	@Test
	void sameKeyTwiceAtTheSameLevelIsRejectedAlsoWithoutSubclass() {
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.update("""
				insert into srd_class_level_values (character_class, value_key, level, value)
				values ('MONK', 'ki_points', 2, 2)"""));
	}

	@Test
	void traitOwnerMustBeARaceOrASubrace() {
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.update(
				"insert into srd_trait_races (trait_key, race, subrace) values ('lucky', 'HALFLING', 'HIGH_ELF')"));
	}
}
