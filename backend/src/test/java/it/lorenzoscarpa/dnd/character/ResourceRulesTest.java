package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * The resources of each class, subclass and race at the threshold levels (docs/domain.md,
 * "Privilegi automatizzati"). The values per level of the catalog are given by hand: their import
 * is tested in SrdFeatureDataTest.
 */
class ResourceRulesTest {

	private static final CatalogLevelValues NO_VALUES = new CatalogLevelValues(Map.of(), Map.of());

	// ---------- barbarian ----------

	@Test
	void rageUsesComeFromTheClassTable() {
		assertThat(resources(CharacterClass.BARBARIAN, null, 1, values(ClassLevelValue.RAGE_COUNT, 2)))
				.containsExactly(new ResourceDefinition("RAGE", "Rage", 2, Recharge.LONG_REST));
	}

	@Test
	void rageWithoutLimitIsNotAResource() {
		Map<ClassLevelValue, OptionalInt> unlimited = Map.of(ClassLevelValue.RAGE_COUNT, OptionalInt.empty());

		assertThat(keys(resources(CharacterClass.BARBARIAN, null, 20, new CatalogLevelValues(unlimited, Map.of()))))
				.containsExactly("RELENTLESS_RAGE");
	}

	@Test
	void relentlessRageIsACounterFrom11thLevel() {
		assertThat(keys(resources(CharacterClass.BARBARIAN, null, 10, values(ClassLevelValue.RAGE_COUNT, 4))))
				.containsExactly("RAGE");
		assertThat(resources(CharacterClass.BARBARIAN, null, 11, values(ClassLevelValue.RAGE_COUNT, 4)))
				.contains(new ResourceDefinition("RELENTLESS_RAGE", "Relentless Rage", null, Recharge.SHORT_REST));
	}

	// ---------- bard ----------

	@ParameterizedTest(name = "level {0}, CHA modifier {1}: {2} per {3}")
	@CsvSource({
			"1, -1, 1, LONG_REST", // at least one use
			"4, 3, 3, LONG_REST",
			"5, 3, 3, SHORT_REST" }) // Font of Inspiration
	void bardicInspirationUsesAreTheCharismaModifier(int level, int charisma, int uses, Recharge recharge) {
		assertThat(resources(owner(CharacterClass.BARD, null, level, Race.HUMAN, charisma, Set.of(), NO_VALUES)))
				.containsExactly(new ResourceDefinition("BARDIC_INSPIRATION", "Bardic Inspiration", uses, recharge));
	}

	// ---------- cleric and druid ----------

	@Test
	void channelDivinityOfTheClericComesFromTheClassTable() {
		assertThat(resources(CharacterClass.CLERIC, null, 1, NO_VALUES)).isEmpty();
		assertThat(resources(CharacterClass.CLERIC, Subclass.LIFE, 6, values(ClassLevelValue.CHANNEL_DIVINITY_CHARGES, 2)))
				.containsExactly(new ResourceDefinition("CHANNEL_DIVINITY", "Channel Divinity", 2, Recharge.SHORT_REST));
	}

	@Test
	void wildShapeHasTwoUsesFrom2ndLevelAndNoLimitAt20th() {
		assertThat(resources(CharacterClass.DRUID, null, 1, NO_VALUES)).isEmpty();
		assertThat(resources(CharacterClass.DRUID, null, 2, NO_VALUES))
				.containsExactly(new ResourceDefinition("WILD_SHAPE", "Wild Shape", 2, Recharge.SHORT_REST));
		assertThat(resources(CharacterClass.DRUID, null, 20, NO_VALUES)).isEmpty();
	}

	@Test
	void naturalRecoveryOnlyForTheCircleOfTheLand() {
		assertThat(resources(CharacterClass.DRUID, Subclass.LAND, 2, NO_VALUES))
				.contains(new ResourceDefinition("NATURAL_RECOVERY", "Natural Recovery", 1, Recharge.LONG_REST));
		assertThat(keys(resources(CharacterClass.DRUID, Subclass.LAND, 20, NO_VALUES))).containsExactly("NATURAL_RECOVERY");
	}

	// ---------- fighter, monk, rogue ----------

	@Test
	void fighterHasSecondWindAndTheUsesOfTheClassTable() {
		assertThat(resources(CharacterClass.FIGHTER, null, 1, NO_VALUES))
				.containsExactly(new ResourceDefinition("SECOND_WIND", "Second Wind", 1, Recharge.SHORT_REST));
		CatalogLevelValues level17 = new CatalogLevelValues(Map.of(ClassLevelValue.ACTION_SURGES, OptionalInt.of(2),
				ClassLevelValue.INDOMITABLE_USES, OptionalInt.of(3)), Map.of());
		assertThat(resources(CharacterClass.FIGHTER, Subclass.CHAMPION, 17, level17)).containsExactly(
				new ResourceDefinition("SECOND_WIND", "Second Wind", 1, Recharge.SHORT_REST),
				new ResourceDefinition("ACTION_SURGE", "Action Surge", 2, Recharge.SHORT_REST),
				new ResourceDefinition("INDOMITABLE", "Indomitable", 3, Recharge.LONG_REST));
	}

	@Test
	void kiPointsAndWholenessOfBody() {
		assertThat(resources(CharacterClass.MONK, null, 1, NO_VALUES)).isEmpty();
		assertThat(resources(CharacterClass.MONK, Subclass.OPEN_HAND, 5, values(ClassLevelValue.KI_POINTS, 5)))
				.containsExactly(new ResourceDefinition("KI", "Ki", 5, Recharge.SHORT_REST));
		assertThat(resources(CharacterClass.MONK, Subclass.OPEN_HAND, 6, values(ClassLevelValue.KI_POINTS, 6)))
				.contains(new ResourceDefinition("WHOLENESS_OF_BODY", "Wholeness of Body", 1, Recharge.LONG_REST));
	}

	@Test
	void strokeOfLuckAt20thLevel() {
		assertThat(resources(CharacterClass.ROGUE, null, 19, NO_VALUES)).isEmpty();
		assertThat(resources(CharacterClass.ROGUE, Subclass.THIEF, 20, NO_VALUES))
				.containsExactly(new ResourceDefinition("STROKE_OF_LUCK", "Stroke of Luck", 1, Recharge.SHORT_REST));
	}

	@Test
	void rangerHasNoResources() {
		assertThat(resources(CharacterClass.RANGER, Subclass.HUNTER, 20, NO_VALUES)).isEmpty();
	}

	// ---------- paladin ----------

	@Test
	void divineSenseCanHaveNoUsesAndLayOnHandsIsFiveTimesTheLevel() {
		assertThat(resources(owner(CharacterClass.PALADIN, null, 2, Race.HUMAN, -2, Set.of(), NO_VALUES)))
				.containsExactly(
						new ResourceDefinition("DIVINE_SENSE", "Divine Sense", 0, Recharge.LONG_REST),
						new ResourceDefinition("LAY_ON_HANDS", "Lay on Hands", 10, Recharge.LONG_REST));
	}

	@Test
	void paladinResourcesFromTheirLevels() {
		assertThat(keys(resources(owner(CharacterClass.PALADIN, Subclass.DEVOTION, 3, Race.HUMAN, 2, Set.of(), NO_VALUES))))
				.containsExactly("DIVINE_SENSE", "LAY_ON_HANDS", "CHANNEL_DIVINITY");
		assertThat(resources(owner(CharacterClass.PALADIN, Subclass.DEVOTION, 14, Race.HUMAN, 0, Set.of(), NO_VALUES)))
				.contains(new ResourceDefinition("CLEANSING_TOUCH", "Cleansing Touch", 1, Recharge.LONG_REST))
				.doesNotContain(new ResourceDefinition("HOLY_NIMBUS", "Holy Nimbus", 1, Recharge.LONG_REST));
		assertThat(resources(owner(CharacterClass.PALADIN, Subclass.DEVOTION, 20, Race.HUMAN, 4, Set.of(), NO_VALUES)))
				.contains(new ResourceDefinition("CLEANSING_TOUCH", "Cleansing Touch", 4, Recharge.LONG_REST),
						new ResourceDefinition("HOLY_NIMBUS", "Holy Nimbus", 1, Recharge.LONG_REST));
		assertThat(keys(resources(CharacterClass.PALADIN, Subclass.CUSTOM, 20, NO_VALUES))).doesNotContain("HOLY_NIMBUS");
	}

	// ---------- sorcerer, warlock, wizard ----------

	@Test
	void sorceryPointsComeFromTheClassTable() {
		assertThat(resources(CharacterClass.SORCERER, null, 1, NO_VALUES)).isEmpty();
		assertThat(resources(CharacterClass.SORCERER, Subclass.DRACONIC, 7, values(ClassLevelValue.SORCERY_POINTS, 7)))
				.containsExactly(new ResourceDefinition("SORCERY_POINTS", "Sorcery Points", 7, Recharge.LONG_REST));
	}

	@Test
	void fiendResourcesAndMysticArcanum() {
		CatalogLevelValues level15 = new CatalogLevelValues(Map.of(
				ClassLevelValue.MYSTIC_ARCANUM_LEVEL_6, OptionalInt.of(1), ClassLevelValue.MYSTIC_ARCANUM_LEVEL_7,
				OptionalInt.of(1), ClassLevelValue.MYSTIC_ARCANUM_LEVEL_8, OptionalInt.of(1)), Map.of());

		assertThat(keys(resources(CharacterClass.WARLOCK, Subclass.FIEND, 5, NO_VALUES))).isEmpty();
		assertThat(keys(resources(CharacterClass.WARLOCK, Subclass.FIEND, 6, NO_VALUES))).containsExactly("DARK_ONES_OWN_LUCK");
		assertThat(resources(CharacterClass.WARLOCK, Subclass.FIEND, 15, level15)).containsExactly(
				new ResourceDefinition("DARK_ONES_OWN_LUCK", "Dark One's Own Luck", 1, Recharge.SHORT_REST),
				new ResourceDefinition("MYSTIC_ARCANUM_6", "Mystic Arcanum (6th level)", 1, Recharge.LONG_REST),
				new ResourceDefinition("MYSTIC_ARCANUM_7", "Mystic Arcanum (7th level)", 1, Recharge.LONG_REST),
				new ResourceDefinition("MYSTIC_ARCANUM_8", "Mystic Arcanum (8th level)", 1, Recharge.LONG_REST),
				new ResourceDefinition("HURL_THROUGH_HELL", "Hurl Through Hell", 1, Recharge.LONG_REST));
		assertThat(keys(resources(CharacterClass.WARLOCK, null, 20, NO_VALUES))).containsExactly("ELDRITCH_MASTER");
	}

	@Test
	void onlyTheOncePerLongRestInvocationsHaveAUse() {
		Set<FeatureChoice> choices = Set.of(
				new FeatureChoice("eldritch-invocations", "eldritch-invocation-sign-of-ill-omen"),
				new FeatureChoice("eldritch-invocations", "eldritch-invocation-agonizing-blast"),
				new FeatureChoice("eldritch-invocations", "eldritch-invocation-bewitching-whispers"),
				new FeatureChoice("pact-boon", "pact-of-the-tome"));

		assertThat(resources(owner(CharacterClass.WARLOCK, null, 7, Race.HUMAN, 0, choices, NO_VALUES))).containsExactly(
				new ResourceDefinition("BEWITCHING_WHISPERS", "Bewitching Whispers", 1, Recharge.LONG_REST),
				new ResourceDefinition("SIGN_OF_ILL_OMEN", "Sign of Ill Omen", 1, Recharge.LONG_REST));
	}

	@Test
	void arcaneRecoveryAndOverchannel() {
		assertThat(resources(CharacterClass.WIZARD, Subclass.EVOCATION, 13, NO_VALUES))
				.containsExactly(new ResourceDefinition("ARCANE_RECOVERY", "Arcane Recovery", 1, Recharge.LONG_REST));
		assertThat(resources(CharacterClass.WIZARD, Subclass.EVOCATION, 14, NO_VALUES))
				.contains(new ResourceDefinition("OVERCHANNEL", "Overchannel", null, Recharge.LONG_REST));
	}

	// ---------- races ----------

	@ParameterizedTest(name = "{0} at level {1}: {2}")
	@CsvSource({
			"HUMAN, 20, ''",
			"DRAGONBORN, 1, BREATH_WEAPON",
			"HALF_ORC, 1, RELENTLESS_ENDURANCE",
			"TIEFLING, 2, ''",
			"TIEFLING, 3, INFERNAL_LEGACY_HELLISH_REBUKE",
			"TIEFLING, 5, INFERNAL_LEGACY_HELLISH_REBUKE INFERNAL_LEGACY_DARKNESS" })
	void racialResources(Race race, int level, String expected) {
		List<String> keys = keys(resources(owner(CharacterClass.RANGER, null, level, race, 0, Set.of(), NO_VALUES)));

		assertThat(String.join(" ", keys)).isEqualTo(expected);
	}

	@Test
	void racialResourcesComeAfterTheClassOnes() {
		assertThat(resources(owner(CharacterClass.FIGHTER, null, 1, Race.DRAGONBORN, 0, Set.of(), NO_VALUES)))
				.containsExactly(new ResourceDefinition("SECOND_WIND", "Second Wind", 1, Recharge.SHORT_REST),
						new ResourceDefinition("BREATH_WEAPON", "Breath Weapon", 1, Recharge.SHORT_REST));
	}

	// ---------- uses after a change of the sheet ----------

	@Test
	void usesAreClampedToTheNewMaximumAndUnknownOnesDropped() {
		List<ResourceDefinition> resources = List.of(
				new ResourceDefinition("RAGE", "Rage", 3, Recharge.LONG_REST),
				new ResourceDefinition("RELENTLESS_RAGE", "Relentless Rage", null, Recharge.SHORT_REST),
				new ResourceDefinition("BREATH_WEAPON", "Breath Weapon", 1, Recharge.SHORT_REST));

		assertThat(ResourceRules.clampUses(Map.of("RAGE", 5, "RELENTLESS_RAGE", 7, "KI", 2), resources))
				.isEqualTo(Map.of("RAGE", 3, "RELENTLESS_RAGE", 7));
	}

	@Test
	void maximumOfZeroLeavesNoUses() {
		List<ResourceDefinition> resources = List.of(new ResourceDefinition("DIVINE_SENSE", "Divine Sense", 0,
				Recharge.LONG_REST));

		assertThat(ResourceRules.clampUses(Map.of("DIVINE_SENSE", 2), resources)).isEmpty();
	}

	// ---------- helpers ----------

	private static List<ResourceDefinition> resources(CharacterClass characterClass, Subclass subclass, int level,
			CatalogLevelValues values) {
		return resources(owner(characterClass, subclass, level, Race.HUMAN, 0, Set.of(), values));
	}

	private static List<ResourceDefinition> resources(ResourceRules.Owner owner) {
		return ResourceRules.resources(owner);
	}

	/** Every ability modifier is {@code modifier}: only CHA matters for the resources. */
	private static ResourceRules.Owner owner(CharacterClass characterClass, Subclass subclass, int level, Race race,
			int modifier, Set<FeatureChoice> choices, CatalogLevelValues values) {
		return new ResourceRules.Owner(characterClass, subclass, level, race, ability -> modifier, choices, values);
	}

	private static CatalogLevelValues values(ClassLevelValue key, int value) {
		return new CatalogLevelValues(Map.of(key, OptionalInt.of(value)), Map.of());
	}

	private static List<String> keys(List<ResourceDefinition> resources) {
		return resources.stream().map(ResourceDefinition::key).toList();
	}
}
