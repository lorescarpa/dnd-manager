package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.tuple;

import it.lorenzoscarpa.dnd.srd.AreaShape;
import it.lorenzoscarpa.dnd.srd.CatalogBreathWeapon;
import it.lorenzoscarpa.dnd.srd.CatalogClassFeature;
import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.CatalogTrait;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * The features of the sheet (docs/domain.md, "Privilegi automatizzati"): which ones the character
 * has, availability, dice and DCs. The catalog rows are given by hand; that the definitions match
 * the SRD data is tested in FeatureDefinitionsCatalogTest.
 */
class FeatureRulesTest {

	private static final CatalogLevelValues NO_VALUES = new CatalogLevelValues(Map.of(), Map.of());
	private static final ResourceDefinition KI_5 = new ResourceDefinition("KI", "Ki", 5, Recharge.SHORT_REST);

	// ---------- which features ----------

	@Test
	void featuresUpToTheLevelInCatalogOrder() {
		List<CatalogClassFeature> catalog = List.of(
				feature("rage", "Rage", null, 1),
				feature("reckless-attack", "Reckless Attack", null, 2),
				feature("fast-movement", "Fast Movement", null, 5));

		assertThat(keys(features(owner(CharacterClass.BARBARIAN, null, 4), catalog, List.of(), state())))
				.containsExactly("rage", "reckless-attack");
	}

	@Test
	void onlyTheFeaturesOfTheOwnSubclass() {
		List<CatalogClassFeature> catalog = List.of(
				feature("rage", "Rage", null, 1),
				feature("frenzy", "Frenzy", Subclass.BERSERKER, 3));

		assertThat(keys(features(owner(CharacterClass.BARBARIAN, Subclass.BERSERKER, 3), catalog, List.of(), state())))
				.containsExactly("rage", "frenzy");
		assertThat(keys(features(owner(CharacterClass.BARBARIAN, null, 3), catalog, List.of(), state())))
				.containsExactly("rage");
	}

	@Test
	void excludedFeaturesAreNotListed() {
		List<CatalogClassFeature> catalog = List.of(
				feature("spellcasting-bard", "Spellcasting", null, 1),
				feature("bard-college", "Bard College", null, 3),
				feature("bard-college-improvement-1", "Bard College feature", null, 6),
				feature("bard-ability-score-improvement-1", "Ability Score Improvement", null, 4),
				feature("bard-expertise-1", "Expertise", null, 3),
				feature("jack-of-all-trades", "Jack of All Trades", null, 2));

		assertThat(keys(features(owner(CharacterClass.BARD, null, 6), catalog, List.of(), state())))
				.containsExactly("jack-of-all-trades");
	}

	@Test
	void onlyTheLatestVariantWhereTheFirstWas() {
		List<CatalogClassFeature> catalog = List.of(
				feature("bardic-inspiration-d6", "Bardic Inspiration (d6)", null, 1),
				feature("jack-of-all-trades", "Jack of All Trades", null, 2),
				feature("bardic-inspiration-d8", "Bardic Inspiration (d8)", null, 5),
				feature("bardic-inspiration-d10", "Bardic Inspiration (d10)", null, 10));

		List<FeatureRules.Feature> features = features(owner(CharacterClass.BARD, null, 9), catalog, List.of(), state());

		assertThat(keys(features)).containsExactly("bardic-inspiration-d8", "jack-of-all-trades");
		assertThat(features.get(0).name()).isEqualTo("Bardic Inspiration (d8)");
	}

	@Test
	void containersShowTheChosenOptionsInTheirPlace() {
		List<CatalogClassFeature> catalog = List.of(
				feature("second-wind", "Second Wind", null, 1),
				container("fighter-fighting-style", 1, "fighter-fighting-style-archery", "fighter-fighting-style-dueling"),
				option("fighter-fighting-style-archery", "Fighting Style: Archery", "fighter-fighting-style"),
				option("fighter-fighting-style-dueling", "Fighting Style: Dueling", "fighter-fighting-style"),
				feature("action-surge-1-use", "Action Surge (1 use)", null, 2));
		FeatureRules.Owner owner = owner(CharacterClass.FIGHTER, null, 2,
				Set.of(new FeatureChoice("fighter-fighting-style", "fighter-fighting-style-dueling")));

		List<FeatureRules.Feature> features = features(owner, catalog, List.of(), state());

		assertThat(keys(features)).containsExactly("second-wind", "fighter-fighting-style-dueling", "action-surge-1-use");
		assertThat(features.get(1).name()).isEqualTo("Fighting Style: Dueling");
	}

	@Test
	void anOptionWithoutParentIsNotListedOnItsOwn() {
		// as metamagic-twinned-spell in the SRD data
		List<CatalogClassFeature> catalog = List.of(
				container("metamagic-1", 3, "metamagic-quickened-spell", "metamagic-twinned-spell"),
				feature("metamagic-twinned-spell", "Metamagic: Twinned Spell", null, 3));
		FeatureRules.Owner owner = owner(CharacterClass.SORCERER, null, 3,
				Set.of(new FeatureChoice("metamagic-1", "metamagic-twinned-spell")));

		assertThat(keys(features(owner, catalog, List.of(), state()))).containsExactly("metamagic-twinned-spell");
	}

	@Test
	void anOptionChosenInTwoContainersIsListedOnce() {
		List<CatalogClassFeature> catalog = List.of(
				container("metamagic-1", 3, "metamagic-quickened-spell"),
				container("metamagic-2", 10, "metamagic-quickened-spell"),
				option("metamagic-quickened-spell", "Metamagic: Quickened Spell", "metamagic-1"));
		FeatureRules.Owner owner = owner(CharacterClass.SORCERER, null, 10, Set.of(
				new FeatureChoice("metamagic-1", "metamagic-quickened-spell"),
				new FeatureChoice("metamagic-2", "metamagic-quickened-spell")));

		assertThat(keys(features(owner, catalog, List.of(), state()))).containsExactly("metamagic-quickened-spell");
	}

	@Test
	void containersOfValuesAreFeatures() {
		List<CatalogClassFeature> catalog = List.of(
				new CatalogClassFeature("favored-enemy-1-type", "Favored Enemy (1 type)", null, 1, null,
						List.of("beasts", "dragons")));
		FeatureRules.Owner owner = owner(CharacterClass.RANGER, null, 1,
				Set.of(new FeatureChoice("favored-enemy-1-type", "beasts")));

		assertThat(features(owner, catalog, List.of(), state()))
				.singleElement()
				.satisfies(feature -> {
					assertThat(feature.key()).isEqualTo("favored-enemy-1-type");
					assertThat(feature.kind()).isEqualTo(FeatureKind.DESCRIPTIVE);
				});
	}

	@Test
	void racialTraitsComeLastWithTheirNames() {
		List<CatalogClassFeature> catalog = List.of(feature("second-wind", "Second Wind", null, 1));
		List<CatalogTrait> traits = List.of(
				new CatalogTrait("darkvision", "Darkvision", List.of()),
				new CatalogTrait("relentless-endurance", "Relentless Endurance", List.of()));

		List<FeatureRules.Feature> features = features(owner(CharacterClass.FIGHTER, null, 1), catalog, traits, state());

		assertThat(keys(features)).containsExactly("second-wind", "darkvision", "relentless-endurance");
		assertThat(features.get(2).name()).isEqualTo("Relentless Endurance");
	}

	@Test
	void idsAreTheKeysAndGroupsOfTheFeaturesTheCharacterHas() {
		List<CatalogClassFeature> catalog = List.of(
				feature("second-wind", "Second Wind", null, 1),
				container("fighter-fighting-style", 1, "fighter-fighting-style-archery"),
				option("fighter-fighting-style-archery", "Fighting Style: Archery", "fighter-fighting-style"),
				feature("extra-attack-1", "Extra Attack", null, 5),
				feature("extra-attack-2", "Extra Attack (2)", null, 11),
				feature("improved-critical", "Improved Critical", Subclass.CHAMPION, 3));
		FeatureRules.Owner owner = owner(CharacterClass.FIGHTER, null, 11,
				Set.of(new FeatureChoice("fighter-fighting-style", "fighter-fighting-style-archery")));
		List<CatalogTrait> traits = List.of(new CatalogTrait("savage-attacks", "Savage Attacks", List.of()));

		assertThat(FeatureRules.ids(owner, catalog, traits)).containsExactlyInAnyOrder("second-wind",
				"fighter-fighting-style-archery", "extra-attack-2", "extra-attack", "savage-attacks");
	}

	@Test
	void aFeatureWithoutDefinitionIsAnError() {
		List<CatalogClassFeature> catalog = List.of(feature("new-feature", "New", null, 1));

		assertThatIllegalStateException()
				.isThrownBy(() -> features(owner(CharacterClass.FIGHTER, null, 1), catalog, List.of(), state()))
				.withMessage("No definition for the feature new-feature");
	}

	@Test
	void kindAndCostComeFromTheTables() {
		List<CatalogClassFeature> catalog = List.of(
				feature("ki", "Ki", null, 2),
				feature("flurry-of-blows", "Flurry of Blows", null, 2),
				feature("monk-unarmored-defense", "Unarmored Defense", null, 1),
				feature("unarmored-movement-1", "Unarmored Movement", null, 2));
		FeatureRules.State state = state(List.of(KI_5), Map.of());

		assertThat(features(owner(CharacterClass.MONK, null, 2), catalog, List.of(), state))
				.extracting(FeatureRules.Feature::kind, FeatureRules.Feature::cost, FeatureRules.Feature::resource)
				.containsExactly(
						tuple(FeatureKind.RESOURCE, ActionCost.PASSIVE, "KI"),
						tuple(FeatureKind.USE, ActionCost.BONUS_ACTION, "KI"),
						tuple(FeatureKind.DESCRIPTIVE, ActionCost.PASSIVE, null),
						tuple(FeatureKind.PASSIVE, ActionCost.PASSIVE, null));
	}

	// ---------- available ----------

	@Test
	void onlyUsesAndEffectsCanBeAvailable() {
		FeatureRules.State state = state(List.of(KI_5), Map.of());

		assertThat(available("ki", KI_5, state)).isFalse();
		assertThat(available("martial-arts", null, state)).isFalse();
		assertThat(available("slow-fall", null, state)).isFalse();
		assertThat(available("flurry-of-blows", KI_5, state)).isTrue();
	}

	@ParameterizedTest(name = "{0} ki spent: Quivering Palm (3 ki) available {1}")
	@CsvSource({ "2, true", "3, false" })
	void theResourceCostMustBeLeft(int spent, boolean available) {
		assertThat(available("quivering-palm", KI_5, state(List.of(KI_5), Map.of("KI", spent)))).isEqualTo(available);
	}

	@Test
	void countersAndResourcesWithoutLimitNeverRunOut() {
		ResourceDefinition counter = new ResourceDefinition("RELENTLESS_RAGE", "Relentless Rage", null,
				Recharge.SHORT_REST);

		assertThat(available("relentless-rage", counter, state(List.of(counter), Map.of("RELENTLESS_RAGE", 9))))
				.isTrue();
		// Rage at 20th level: no resource
		assertThat(available("rage", null, state())).isTrue();
	}

	@Test
	void aFeatureWithoutItsResourceShowsNoResource() {
		List<CatalogClassFeature> catalog = List.of(feature("rage", "Rage", null, 1));

		assertThat(features(owner(CharacterClass.BARBARIAN, null, 20), catalog, List.of(), state()))
				.singleElement()
				.satisfies(feature -> {
					assertThat(feature.resource()).isNull();
					assertThat(feature.available()).isTrue();
				});
	}

	@Test
	void divineSenseWithMaximumZeroIsNotAvailable() {
		ResourceDefinition none = new ResourceDefinition("DIVINE_SENSE", "Divine Sense", 0, Recharge.LONG_REST);

		assertThat(available("divine-sense", none, state(List.of(none), Map.of()))).isFalse();
	}

	@Test
	void slotFeaturesNeedAFreeSlotOfTheirKind() {
		FeatureRules.State noSlots = new FeatureRules.State(List.of(), Map.of(), Set.of(), false, true, true);
		FeatureRules.State spellSlot = new FeatureRules.State(List.of(), Map.of(), Set.of(), true, false, true);

		assertThat(available("divine-smite", null, noSlots)).isFalse();
		assertThat(available("divine-smite", null, spellSlot)).isTrue();
		assertThat(available("primeval-awareness", null, spellSlot)).isTrue();
		assertThat(available("flexible-casting-converting-spell-slot", null, spellSlot)).isTrue();

		ResourceDefinition dreadfulWord = new ResourceDefinition("DREADFUL_WORD", "Dreadful Word", 1, Recharge.LONG_REST);
		assertThat(available("eldritch-invocation-dreadful-word", dreadfulWord, spellSlot)).isFalse();
		assertThat(available("eldritch-invocation-dreadful-word", dreadfulWord, noSlots)).isTrue();
	}

	@Test
	void anUnconsciousCharacterCannotUseActionsBonusActionsAndReactions() {
		FeatureRules.State unconscious = new FeatureRules.State(List.of(KI_5), Map.of(), Set.of(), true, true, false);

		assertThat(available("flurry-of-blows", KI_5, unconscious)).isFalse(); // BONUS_ACTION
		assertThat(available("deflect-missiles", KI_5, unconscious)).isFalse(); // REACTION
		assertThat(available("quivering-palm", KI_5, unconscious)).isFalse(); // ACTION
		assertThat(available("stunning-strike", KI_5, unconscious)).isTrue(); // FREE
		assertThat(available("relentless-endurance", null, unconscious)).isTrue(); // with the damage
	}

	@Test
	void anActiveEffectCannotStartAgain() {
		FeatureRules.State raging = new FeatureRules.State(List.of(), Map.of(), Set.of("RAGE"), false, false, true);
		FeatureRules.State frenzied = new FeatureRules.State(List.of(), Map.of(), Set.of("FRENZY"), false, false, true);

		assertThat(available("rage", null, raging)).isFalse();
		assertThat(available("frenzy", null, raging)).isFalse(); // chosen when Rage starts
		assertThat(available("frenzy", null, frenzied)).isFalse();
		assertThat(available("empty-body", KI_5, state(List.of(KI_5), Map.of()))).isTrue();
		// chosen again in every rest
		assertThat(available("fiendish-resilience", null,
				new FeatureRules.State(List.of(), Map.of(), Set.of("FIENDISH_RESILIENCE_FIRE"), false, false, true)))
				.isTrue();
	}

	// ---------- dice ----------

	@Test
	void diceFromTheClassTable() {
		CatalogLevelValues values = new CatalogLevelValues(Map.of(
				ClassLevelValue.SNEAK_ATTACK_DICE, OptionalInt.of(4),
				ClassLevelValue.MARTIAL_ARTS_DIE, OptionalInt.of(6),
				ClassLevelValue.BARDIC_INSPIRATION_DIE, OptionalInt.of(8),
				ClassLevelValue.SONG_OF_REST_DIE, OptionalInt.of(10)), Map.of());
		FeatureRules.Owner owner = owner(CharacterClass.ROGUE, null, 7, values, null);

		assertThat(FeatureRules.dice("sneak-attack", owner)).isEqualTo(dice(4, Die.D6, 0));
		assertThat(FeatureRules.dice("martial-arts", owner)).isEqualTo(dice(1, Die.D6, 0));
		assertThat(FeatureRules.dice("bardic-inspiration", owner)).isEqualTo(dice(1, Die.D8, 0));
		assertThat(FeatureRules.dice("cutting-words", owner)).isEqualTo(dice(1, Die.D8, 0));
		assertThat(FeatureRules.dice("peerless-skill", owner)).isEqualTo(dice(1, Die.D8, 0));
		assertThat(FeatureRules.dice("song-of-rest", owner)).isEqualTo(dice(1, Die.D10, 0));
	}

	@ParameterizedTest(name = "{0} at level {1}: {2}d{3} + {4}")
	@CsvSource({
			"second-wind, 7, 1, D10, 7",
			"wholeness-of-body, 6, 0, , 18", // a fixed value
			"divine-strike, 13, 1, D8, 0",
			"divine-strike, 14, 2, D8, 0",
			"dark-ones-own-luck, 6, 1, D10, 0",
			"hurl-through-hell, 14, 10, D10, 0" })
	void diceOfTheSrdTexts(String id, int level, int count, Die die, int bonus) {
		assertThat(FeatureRules.dice(id, owner(CharacterClass.FIGHTER, null, level))).isEqualTo(dice(count, die, bonus));
	}

	@Test
	void noDiceWithoutTheValueOfTheClassTable() {
		FeatureRules.Owner owner = owner(CharacterClass.ROGUE, null, 1);

		assertThat(FeatureRules.dice("sneak-attack", owner)).isNull();
		assertThat(FeatureRules.dice("bardic-inspiration", owner)).isNull();
	}

	@Test
	void noDiceForTheOtherFeatures() {
		assertThat(FeatureRules.dice("rage", owner(CharacterClass.BARBARIAN, null, 1))).isNull();
	}

	@Test
	void breathWeaponDiceAndDcFromTheAncestry() {
		CatalogBreathWeapon fire = new CatalogBreathWeapon(DamageType.FIRE, AreaShape.CONE, 15, AbilityKey.DEX, 3,
				Die.D6);
		// CON 14 (+2), proficiency +3 at 6th level
		FeatureRules.Owner owner = new FeatureRules.Owner(CharacterClass.FIGHTER, null, 6, modifiers(AbilityKey.CON, 2),
				Set.of(), NO_VALUES, fire);

		assertThat(FeatureRules.dice("breath-weapon", owner)).isEqualTo(dice(3, Die.D6, 0));
		assertThat(FeatureRules.saveDc("breath-weapon", owner, state())).isEqualTo(13);
	}

	// ---------- DCs ----------

	@Test
	void kiDcIsEightPlusProficiencyPlusWisdom() {
		// WIS +3, proficiency +3 at 5th level
		FeatureRules.Owner owner = new FeatureRules.Owner(CharacterClass.MONK, null, 5, modifiers(AbilityKey.WIS, 3),
				Set.of(), NO_VALUES, null);

		assertThat(FeatureRules.saveDc("ki", owner, state())).isEqualTo(14);
		assertThat(FeatureRules.saveDc("stunning-strike", owner, state())).isEqualTo(14);
		assertThat(FeatureRules.saveDc("quivering-palm", owner, state())).isEqualTo(14);
		assertThat(FeatureRules.saveDc("flurry-of-blows", owner, state())).isNull();
	}

	@ParameterizedTest(name = "{0} uses: DC {1}")
	@CsvSource({ "0, 10", "2, 20" })
	void relentlessRageDcGrowsWithTheUses(int uses, int dc) {
		FeatureRules.State state = state(List.of(), uses == 0 ? Map.of() : Map.of("RELENTLESS_RAGE", uses));

		assertThat(FeatureRules.saveDc("relentless-rage", owner(CharacterClass.BARBARIAN, null, 11), state))
				.isEqualTo(dc);
	}

	@Test
	void turnUndeadUsesTheSpellSaveDc() {
		// WIS +4, proficiency +2 at 2nd level
		FeatureRules.Owner cleric = new FeatureRules.Owner(CharacterClass.CLERIC, Subclass.LIFE, 2,
				modifiers(AbilityKey.WIS, 4), Set.of(), NO_VALUES, null);
		// CHA +3, proficiency +6 at 18th level
		FeatureRules.Owner sorcerer = new FeatureRules.Owner(CharacterClass.SORCERER, Subclass.DRACONIC, 18,
				modifiers(AbilityKey.CHA, 3), Set.of(), NO_VALUES, null);

		assertThat(FeatureRules.saveDc("channel-divinity-turn-undead", cleric, state())).isEqualTo(14);
		assertThat(FeatureRules.saveDc("draconic-presence", sorcerer, state())).isEqualTo(17);
	}

	@Test
	void theSheetShowsDiceAndDcOfTheLatestVariant() {
		List<CatalogClassFeature> catalog = List.of(
				feature("bardic-inspiration-d6", "Bardic Inspiration (d6)", null, 1),
				feature("bardic-inspiration-d8", "Bardic Inspiration (d8)", null, 5));
		CatalogLevelValues values = new CatalogLevelValues(
				Map.of(ClassLevelValue.BARDIC_INSPIRATION_DIE, OptionalInt.of(8)), Map.of());

		assertThat(features(owner(CharacterClass.BARD, null, 5, values, null), catalog, List.of(), state()))
				.singleElement()
				.satisfies(feature -> assertThat(feature.dice()).isEqualTo(dice(1, Die.D8, 0)));
	}

	// ---------- helpers ----------

	private static List<FeatureRules.Feature> features(FeatureRules.Owner owner, List<CatalogClassFeature> catalog,
			List<CatalogTrait> traits, FeatureRules.State state) {
		return FeatureRules.features(owner, catalog, traits, state);
	}

	private static boolean available(String key, ResourceDefinition resource, FeatureRules.State state) {
		return FeatureRules.available(FeatureDefinitions.find(key).orElseThrow(), resource, state);
	}

	private static List<String> keys(List<FeatureRules.Feature> features) {
		return features.stream().map(FeatureRules.Feature::key).toList();
	}

	private static CatalogClassFeature feature(String key, String name, Subclass subclass, int level) {
		return new CatalogClassFeature(key, name, subclass, level, null, List.of());
	}

	private static CatalogClassFeature container(String key, int level, String... options) {
		return new CatalogClassFeature(key, key, null, level, null, List.of(options));
	}

	private static CatalogClassFeature option(String key, String name, String parent) {
		return new CatalogClassFeature(key, name, null, 1, parent, List.of());
	}

	private static FeatureRules.Owner owner(CharacterClass characterClass, Subclass subclass, int level) {
		return owner(characterClass, subclass, level, Set.of());
	}

	private static FeatureRules.Owner owner(CharacterClass characterClass, Subclass subclass, int level,
			Set<FeatureChoice> choices) {
		return new FeatureRules.Owner(characterClass, subclass, level, ability -> 0, choices, NO_VALUES, null);
	}

	private static FeatureRules.Owner owner(CharacterClass characterClass, Subclass subclass, int level,
			CatalogLevelValues values, CatalogBreathWeapon breathWeapon) {
		return new FeatureRules.Owner(characterClass, subclass, level, ability -> 0, Set.of(), values, breathWeapon);
	}

	private static java.util.function.ToIntFunction<AbilityKey> modifiers(AbilityKey ability, int modifier) {
		Map<AbilityKey, Integer> map = Arrays.stream(AbilityKey.values())
				.collect(Collectors.toMap(key -> key, key -> key == ability ? modifier : 0));
		return map::get;
	}

	private static FeatureRules.State state() {
		return state(List.of(), Map.of());
	}

	private static FeatureRules.State state(List<ResourceDefinition> resources, Map<String, Integer> uses) {
		return new FeatureRules.State(resources, uses, Set.of(), false, false, true);
	}

	private static SpellCastRules.Dice dice(int count, Die die, int bonus) {
		return new SpellCastRules.Dice(count, die, bonus);
	}
}
