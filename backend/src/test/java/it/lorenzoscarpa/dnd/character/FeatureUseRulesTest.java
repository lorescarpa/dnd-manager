package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.AreaShape;
import it.lorenzoscarpa.dnd.srd.CatalogBreathWeapon;
import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Using the automated features (docs/domain.md, "Privilegi automatizzati"): fields, common rules
 * and the features of the martial classes. The character state is given by hand.
 */
class FeatureUseRulesTest {

	private static final ResourceDefinition KI_10 = new ResourceDefinition("KI", "Ki", 10, Recharge.SHORT_REST);
	private static final ResourceDefinition RAGE_4 = new ResourceDefinition("RAGE", "Rage", 4, Recharge.LONG_REST);
	private static final ResourceDefinition CHANNEL_DIVINITY = new ResourceDefinition("CHANNEL_DIVINITY",
			"Channel Divinity", 1, Recharge.SHORT_REST);

	// ---------- fields ----------

	@Test
	void secondWindNeedsTheRoll() {
		assertThat(check("second-wind", null, request("second-wind")))
				.containsExactly(new InvalidField("roll", "is required by second-wind"));
		assertThat(check("second-wind", null, request("second-wind").withRoll(7))).isEmpty();
	}

	@Test
	void secondWindRollIsAD10() {
		assertThat(check("second-wind", null, request("second-wind").withRoll(11)))
				.containsExactly(new InvalidField("roll", "must be between 1 and 10"));
	}

	@Test
	void fieldsNotUsedMustBeAbsent() {
		assertThat(check("action-surge-1-use", null, request("action-surge-1-use").withRoll(3).withSelf(true)))
				.containsExactly(new InvalidField("roll", "is not used by action-surge-1-use: must be absent"),
						new InvalidField("self", "is not used by action-surge-1-use: must be absent"));
	}

	@Test
	void rageNeedsFrenzyOnlyForTheBerserker() {
		assertThat(check("rage", Subclass.BERSERKER, request("rage")))
				.containsExactly(new InvalidField("frenzy", "is required by rage"));
		assertThat(check("rage", Subclass.BERSERKER, request("rage").withFrenzy(false))).isEmpty();
		assertThat(check("rage", null, request("rage").withFrenzy(true)))
				.containsExactly(new InvalidField("frenzy", "is not used by rage: must be absent"));
	}

	@Test
	void fieldsOfTheFeaturesWithSlotsAndAmounts() {
		assertThat(check("divine-smite", null, request("divine-smite"))).extracting(InvalidField::field)
				.containsExactly("slotLevel", "undeadOrFiend");
		assertThat(check("lay-on-hands", null, request("lay-on-hands"))).extracting(InvalidField::field)
				.containsExactly("amount", "self");
		assertThat(check("primeval-awareness", null, request("primeval-awareness"))).extracting(InvalidField::field)
				.containsExactly("slotLevel");
		assertThat(check("channel-divinity-preserve-life", null, request("channel-divinity-preserve-life")))
				.extracting(InvalidField::field).containsExactly("amount");
	}

	@Test
	void createdSlotsAreUpToTheFifthLevel() {
		assertThat(check("flexible-casting-creating-spell-slots", null,
				request("flexible-casting-creating-spell-slots").withSlotLevel(6)))
				.containsExactly(new InvalidField("slotLevel", "must be between 1 and 5"));
	}

	// ---------- common rules ----------

	@ParameterizedTest(name = "{0}: {1}")
	@CsvSource(delimiter = '|', value = {
			"relentless-rage | relentless-rage is used with the damage taken (relentlessRageSave)",
			"relentless-endurance | relentless-endurance is used with the damage taken (useRelentlessEndurance)",
			"arcane-recovery | arcane-recovery is used in the short rest (slotRecovery)",
			"overchannel | overchannel is used when casting a spell (overchannel)",
			"metamagic-quickened-spell | metamagic-quickened-spell is used when casting a spell (metamagic)",
			"mystic-arcanum-7th-level | mystic-arcanum-7th-level is used when casting a spell (method MYSTIC_ARCANUM)",
			"eldritch-invocation-armor-of-shadows | eldritch-invocation-armor-of-shadows casts its spell with castSpell and the method FEATURE",
			"infernal-legacy | infernal-legacy casts its spells with castSpell and the method FEATURE",
			"fiendish-resilience | fiendish-resilience is chosen in the rests (fiendishResilience)",
			"frenzy | frenzy is chosen when Rage starts (frenzy)" })
	void featuresUsedWithAnotherAction(String key, String message) {
		assertRuleViolation(key, new User().build(), request(key), message);
	}

	@Test
	void passiveResourceAndDescriptiveFeaturesHaveNothingToUse() {
		assertRuleViolation("fast-movement", new User().build(), request("fast-movement"),
				"fast-movement is a passive feature: there is nothing to use");
		assertRuleViolation("ki", new User().build(), request("ki"), "ki is a resource feature: there is nothing to use");
		assertRuleViolation("cunning-action", new User().build(), request("cunning-action"),
				"cunning-action is a descriptive feature: there is nothing to use");
	}

	@Test
	void aDeadCharacterCannotUseFeatures() {
		assertRuleViolation("stunning-strike", new User().resources(KI_10).dead().build(), request("stunning-strike"),
				"A dead character cannot use features");
	}

	@Test
	void actionsBonusActionsAndReactionsNeedAConsciousCharacter() {
		User unconscious = new User().resources(KI_10).hp(0);

		assertRuleViolation("flurry-of-blows", unconscious.build(), request("flurry-of-blows"),
				"An unconscious character cannot use flurry-of-blows");
		assertRuleViolation("deflect-missiles", new User().resources(KI_10).conditions(Condition.UNCONSCIOUS).build(),
				request("deflect-missiles"), "An unconscious character cannot use deflect-missiles");
		// FREE
		assertThat(use("stunning-strike", unconscious.build(), request("stunning-strike")).resourceUses())
				.containsEntry("KI", 1);
	}

	@Test
	void anActiveEffectCannotStartAgain() {
		assertRuleViolation("rage", new User().resources(RAGE_4).effects("RAGE").build(), request("rage"),
				"RAGE is already active");
	}

	@Test
	void noUsesLeft() {
		assertRuleViolation("rage", new User().resources(RAGE_4).uses("RAGE", 4).build(), request("rage"),
				"No RAGE left: 4 of 4 used");
	}

	@Test
	void notEnoughOfTheResourceForTheCost() {
		assertRuleViolation("quivering-palm", new User().level(17).resources(KI_10).uses("KI", 8).build(),
				request("quivering-palm"), "quivering-palm needs 3 KI: 2 left");
	}

	@Test
	void aResourceWithoutLimitIsNotSpent() {
		// Rage at 20th level: no RAGE among the resources
		FeatureUseRules.Outcome outcome = use("rage", new User().level(20).build(), request("rage"));

		assertThat(outcome.resourceUses()).isEmpty();
		assertThat(outcome.startedEffects()).containsExactly("RAGE");
	}

	// ---------- barbarian and fighter ----------

	@Test
	void rageSpendsAUseStartsTheEffectAndEndsTheConcentration() {
		FeatureUseRules.Outcome outcome = use("rage", new User().resources(RAGE_4).uses("RAGE", 1).build(),
				request("rage"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("RAGE", 2));
		assertThat(outcome.startedEffects()).containsExactly("RAGE");
		assertThat(outcome.endsConcentration()).isTrue();
		assertThat(outcome.effect()).isEqualTo(FeatureUseRules.Effect.NONE);
	}

	@Test
	void rageWithFrenzy() {
		FeatureUseRules.Outcome outcome = use("rage",
				new User().subclass(Subclass.BERSERKER).resources(RAGE_4).build(), request("rage").withFrenzy(true));

		assertThat(outcome.startedEffects()).containsExactlyInAnyOrder("RAGE", "FRENZY");
	}

	@ParameterizedTest(name = "HP {0}/30, roll {1}, level 5: healed {2}")
	@CsvSource({ "10, 7, 12", "25, 7, 5" })
	void secondWindHealsTheRollPlusTheLevel(int hp, int roll, int healed) {
		ResourceDefinition secondWind = new ResourceDefinition("SECOND_WIND", "Second Wind", 1, Recharge.SHORT_REST);

		FeatureUseRules.Outcome outcome = use("second-wind", new User().level(5).hp(hp).resources(secondWind).build(),
				request("second-wind").withRoll(roll));

		assertThat(outcome.state().currentHp()).isEqualTo(hp + healed);
		assertThat(outcome.effect().hpHealed()).isEqualTo(healed);
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("SECOND_WIND", 1));
	}

	@Test
	void actionSurgeOnlySpendsTheUse() {
		ResourceDefinition actionSurge = new ResourceDefinition("ACTION_SURGE", "Action Surge", 1, Recharge.SHORT_REST);
		FeatureUseRules.User user = new User().resources(actionSurge).build();

		FeatureUseRules.Outcome outcome = use("action-surge-1-use", user, request("action-surge-1-use"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("ACTION_SURGE", 1));
		assertThat(outcome.state()).isEqualTo(user.state());
		assertThat(outcome.slotsUsed()).isEqualTo(user.slotsUsed());
		assertThat(outcome.startedEffects()).isEmpty();
		assertThat(outcome.endsConcentration()).isFalse();
		assertThat(outcome.effect()).isEqualTo(FeatureUseRules.Effect.NONE);
	}

	// ---------- monk ----------

	@Test
	void stunningStrikeAndQuiveringPalmShowTheKiDc() {
		// WIS + 3, proficiency + 6 at 17th level
		User monk = new User().level(17).modifier(AbilityKey.WIS, 3).resources(KI_10);

		FeatureUseRules.Outcome stunning = use("stunning-strike", monk.build(), request("stunning-strike"));
		FeatureUseRules.Outcome palm = use("quivering-palm", monk.build(), request("quivering-palm"));

		assertThat(stunning.effect()).isEqualTo(new FeatureUseRules.Effect(null, AbilityKey.CON, 17, null));
		assertThat(stunning.resourceUses()).isEqualTo(Map.of("KI", 1));
		assertThat(palm.effect().saveDc()).isEqualTo(17);
		assertThat(palm.resourceUses()).isEqualTo(Map.of("KI", 3));
	}

	@Test
	void wholenessOfBodyHealsThreeTimesTheLevel() {
		ResourceDefinition wholeness = new ResourceDefinition("WHOLENESS_OF_BODY", "Wholeness of Body", 1,
				Recharge.LONG_REST);

		FeatureUseRules.Outcome outcome = use("wholeness-of-body",
				new User().level(6).hp(5).maxHp(40).resources(wholeness).build(), request("wholeness-of-body"));

		assertThat(outcome.effect().hpHealed()).isEqualTo(18);
	}

	@Test
	void stillnessOfMindEndsCharmedAndFrightened() {
		FeatureUseRules.Outcome outcome = use("stillness-of-mind",
				new User().conditions(Condition.CHARMED, Condition.PRONE).build(), request("stillness-of-mind"));

		assertThat(outcome.removedConditions()).containsExactlyInAnyOrder(Condition.CHARMED, Condition.FRIGHTENED);
		assertThat(outcome.resourceUses()).isEmpty();
	}

	@Test
	void emptyBodySpendsFourKi() {
		FeatureUseRules.Outcome outcome = use("empty-body", new User().level(18).resources(KI_10).build(),
				request("empty-body"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("KI", 4));
		assertThat(outcome.startedEffects()).containsExactly("EMPTY_BODY");
		assertThat(outcome.endsConcentration()).isFalse();
	}

	// ---------- paladin and ranger ----------

	@Test
	void layOnHandsSpendsThePointsAndHealsOnlyItself() {
		ResourceDefinition pool = new ResourceDefinition("LAY_ON_HANDS", "Lay on Hands", 25, Recharge.LONG_REST);
		User paladin = new User().hp(10).resources(pool).uses("LAY_ON_HANDS", 5);

		FeatureUseRules.Outcome self = use("lay-on-hands", paladin.build(),
				request("lay-on-hands").withAmount(8).withSelf(true));
		FeatureUseRules.Outcome other = use("lay-on-hands", paladin.build(),
				request("lay-on-hands").withAmount(8).withSelf(false));

		assertThat(self.resourceUses()).isEqualTo(Map.of("LAY_ON_HANDS", 13));
		assertThat(self.effect().hpHealed()).isEqualTo(8);
		assertThat(other.resourceUses()).isEqualTo(Map.of("LAY_ON_HANDS", 13));
		assertThat(other.state().currentHp()).isEqualTo(10);
		assertThat(other.effect()).isEqualTo(FeatureUseRules.Effect.NONE);
	}

	@Test
	void layOnHandsCannotSpendMoreThanThePool() {
		ResourceDefinition pool = new ResourceDefinition("LAY_ON_HANDS", "Lay on Hands", 25, Recharge.LONG_REST);

		assertRuleViolation("lay-on-hands", new User().resources(pool).uses("LAY_ON_HANDS", 20).build(),
				request("lay-on-hands").withAmount(6).withSelf(true), "lay-on-hands needs 6 LAY_ON_HANDS: 5 left");
	}

	@ParameterizedTest(name = "slot level {0}, undead or fiend {1}: {2}d8")
	@CsvSource({ "1, false, 2", "3, true, 5", "4, false, 5", "5, false, 5", "5, true, 6" })
	void divineSmiteDice(int slotLevel, boolean undeadOrFiend, int dice) {
		FeatureUseRules.Outcome outcome = use("divine-smite", new User().slots(1, 1, 1, 1, 1).build(),
				request("divine-smite").withSlotLevel(slotLevel).withUndeadOrFiend(undeadOrFiend));

		assertThat(outcome.effect().damage()).isEqualTo(new SpellCastRules.Damage(
				new SpellCastRules.Dice(dice, Die.D8, 0), DamageType.RADIANT));
		assertThat(outcome.slotsUsed().get(slotLevel - 1)).isEqualTo(1);
	}

	@Test
	void divineSmiteNeedsAFreeSlotOfThatLevel() {
		User paladin = new User().slots(2, 0).slotsUsed(2, 0);

		assertRuleViolation("divine-smite", paladin.build(),
				request("divine-smite").withSlotLevel(1).withUndeadOrFiend(false),
				"No level 1 spell slots left: 2 of 2 used");
		assertRuleViolation("divine-smite", paladin.build(),
				request("divine-smite").withSlotLevel(2).withUndeadOrFiend(false),
				"The character has no level 2 spell slots");
	}

	@Test
	void primevalAwarenessSpendsTheSlot() {
		FeatureUseRules.Outcome outcome = use("primeval-awareness", new User().slots(4, 2).slotsUsed(1, 0).build(),
				request("primeval-awareness").withSlotLevel(2));

		assertThat(outcome.slotsUsed().subList(0, 2)).containsExactly(1, 1);
		assertThat(outcome.effect()).isEqualTo(FeatureUseRules.Effect.NONE);
	}

	@Test
	void sacredWeaponSpendsChannelDivinity() {
		FeatureUseRules.Outcome outcome = use("channel-divinity-sacred-weapon",
				new User().resources(CHANNEL_DIVINITY).build(), request("channel-divinity-sacred-weapon"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("CHANNEL_DIVINITY", 1));
		assertThat(outcome.startedEffects()).containsExactly("SACRED_WEAPON");
	}

	@Test
	void turnTheUnholyShowsTheSpellSaveDc() {
		// CHA + 4, proficiency + 2 at 3rd level
		FeatureUseRules.Outcome outcome = use("channel-divinity-turn-the-unholy",
				new User().characterClass(CharacterClass.PALADIN).level(3).modifier(AbilityKey.CHA, 4)
						.resources(CHANNEL_DIVINITY).build(),
				request("channel-divinity-turn-the-unholy"));

		assertThat(outcome.effect()).isEqualTo(new FeatureUseRules.Effect(null, AbilityKey.WIS, 14, null));
	}

	// ---------- bard and cleric ----------

	@Test
	void bardicInspirationCuttingWordsAndPeerlessSkillSpendAUse() {
		ResourceDefinition inspiration = new ResourceDefinition("BARDIC_INSPIRATION", "Bardic Inspiration", 3,
				Recharge.LONG_REST);
		User bard = new User().characterClass(CharacterClass.BARD).level(14).resources(inspiration)
				.uses("BARDIC_INSPIRATION", 1);

		for (String key : List.of("bardic-inspiration-d10", "cutting-words", "peerless-skill")) {
			FeatureUseRules.Outcome outcome = use(key, bard.build(), request(key));

			assertThat(outcome.resourceUses()).as(key).isEqualTo(Map.of("BARDIC_INSPIRATION", 2));
			assertThat(outcome.effect()).as(key).isEqualTo(FeatureUseRules.Effect.NONE);
		}
	}

	@Test
	void turnUndeadShowsTheSpellSaveDc() {
		// WIS + 3, proficiency + 2 at 2nd level
		FeatureUseRules.Outcome outcome = use("channel-divinity-turn-undead",
				new User().characterClass(CharacterClass.CLERIC).level(2).modifier(AbilityKey.WIS, 3)
						.resources(CHANNEL_DIVINITY).build(),
				request("channel-divinity-turn-undead"));

		assertThat(outcome.effect()).isEqualTo(new FeatureUseRules.Effect(null, AbilityKey.WIS, 13, null));
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("CHANNEL_DIVINITY", 1));
	}

	@ParameterizedTest(name = "HP {0}/40, {1} asked: healed {2}")
	@CsvSource({ "5, 30, 15", "5, 10, 10", "25, 10, 0" })
	void preserveLifeHealsTheClericUpToHalfItsMaximum(int hp, int amount, int healed) {
		FeatureUseRules.Outcome outcome = use("channel-divinity-preserve-life",
				new User().characterClass(CharacterClass.CLERIC).level(6).hp(hp).maxHp(40).resources(CHANNEL_DIVINITY)
						.build(),
				request("channel-divinity-preserve-life").withAmount(amount));

		assertThat(outcome.effect().hpHealed()).isEqualTo(healed);
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("CHANNEL_DIVINITY", 1));
	}

	@Test
	void preserveLifeRestoresAtMostFiveTimesTheLevel() {
		assertRuleViolation("channel-divinity-preserve-life",
				new User().characterClass(CharacterClass.CLERIC).level(2).resources(CHANNEL_DIVINITY).build(),
				request("channel-divinity-preserve-life").withAmount(11),
				"channel-divinity-preserve-life restores at most 10 hit points: 11 is too many");
	}

	// ---------- druid ----------

	@Test
	void wildShapeStartsTheEffect() {
		ResourceDefinition wildShape = new ResourceDefinition("WILD_SHAPE", "Wild Shape", 2, Recharge.SHORT_REST);

		FeatureUseRules.Outcome outcome = use("wild-shape-cr-1-or-below",
				new User().characterClass(CharacterClass.DRUID).level(8).resources(wildShape).build(),
				request("wild-shape-cr-1-or-below"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("WILD_SHAPE", 1));
		assertThat(outcome.startedEffects()).containsExactly("WILD_SHAPE");
		assertThat(outcome.endsConcentration()).isFalse();
	}

	@Test
	void wildShapeAlreadyActive() {
		assertRuleViolation("wild-shape-cr-1-or-below", new User().level(20).effects("WILD_SHAPE").build(),
				request("wild-shape-cr-1-or-below"), "WILD_SHAPE is already active");
	}

	// ---------- sorcerer ----------

	@Test
	void creatingASlotCostsThePointsOfTheClassTable() {
		FeatureUseRules.Outcome outcome = use("flexible-casting-creating-spell-slots",
				sorcerer().uses("SORCERY_POINTS", 2).build(),
				request("flexible-casting-creating-spell-slots").withSlotLevel(3));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("SORCERY_POINTS", 7));
		assertThat(outcome.createdSlotLevel()).isEqualTo(3);
	}

	@Test
	void creatingASlotNeedsEnoughPoints() {
		assertRuleViolation("flexible-casting-creating-spell-slots", sorcerer().uses("SORCERY_POINTS", 6).build(),
				request("flexible-casting-creating-spell-slots").withSlotLevel(3),
				"flexible-casting-creating-spell-slots needs 5 SORCERY_POINTS: 4 left");
	}

	@ParameterizedTest(name = "{0} points spent, slot level {1}: {2} spent after")
	@CsvSource({ "6, 2, 4", "1, 3, 0" })
	void convertingASlotRecoversPointsUpToTheMaximum(int spent, int slotLevel, int after) {
		FeatureUseRules.Outcome outcome = use("flexible-casting-converting-spell-slot",
				sorcerer().uses("SORCERY_POINTS", spent).slots(4, 3, 3).build(),
				request("flexible-casting-converting-spell-slot").withSlotLevel(slotLevel));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("SORCERY_POINTS", after));
		assertThat(outcome.slotsUsed().get(slotLevel - 1)).isEqualTo(1);
		assertThat(outcome.createdSlotLevel()).isNull();
	}

	@Test
	void elementalAffinityNeedsTheDragonAncestor() {
		assertRuleViolation("elemental-affinity", sorcerer().build(), request("elemental-affinity"),
				"elemental-affinity needs a dragon ancestor: choose it in featureChoices (dragon-ancestor)");

		FeatureUseRules.Outcome outcome = use("elemental-affinity",
				sorcerer().choices(new FeatureChoice("dragon-ancestor", "dragon-ancestor-red---fire-damage")).build(),
				request("elemental-affinity"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("SORCERY_POINTS", 1));
		assertThat(outcome.startedEffects()).containsExactly("ELEMENTAL_AFFINITY");
	}

	@Test
	void draconicPresenceSpendsFivePointsAndEndsTheConcentration() {
		// CHA + 5, proficiency + 6 at 18th level
		FeatureUseRules.Outcome outcome = use("draconic-presence",
				sorcerer().level(18).modifier(AbilityKey.CHA, 5).build(), request("draconic-presence"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("SORCERY_POINTS", 5));
		assertThat(outcome.endsConcentration()).isTrue();
		assertThat(outcome.effect()).isEqualTo(new FeatureUseRules.Effect(null, AbilityKey.WIS, 19, null));
	}

	// ---------- warlock ----------

	@Test
	void eldritchMasterRecoversThePactSlots() {
		ResourceDefinition master = new ResourceDefinition("ELDRITCH_MASTER", "Eldritch Master", 1, Recharge.LONG_REST);

		FeatureUseRules.Outcome outcome = use("eldritch-master",
				new User().characterClass(CharacterClass.WARLOCK).level(20).resources(master).build(),
				request("eldritch-master"));

		assertThat(outcome.pactSlotsRecovered()).isTrue();
		assertThat(outcome.resourceUses()).isEqualTo(Map.of("ELDRITCH_MASTER", 1));
	}

	@Test
	void darkOnesOwnLuckAndHurlThroughHellOnlySpendTheUse() {
		ResourceDefinition luck = new ResourceDefinition("DARK_ONES_OWN_LUCK", "Dark One's Own Luck", 1,
				Recharge.SHORT_REST);
		ResourceDefinition hurl = new ResourceDefinition("HURL_THROUGH_HELL", "Hurl Through Hell", 1,
				Recharge.LONG_REST);
		User warlock = new User().characterClass(CharacterClass.WARLOCK).level(14).resources(luck, hurl);

		assertThat(use("dark-ones-own-luck", warlock.build(), request("dark-ones-own-luck")).resourceUses())
				.isEqualTo(Map.of("DARK_ONES_OWN_LUCK", 1));
		FeatureUseRules.Outcome hurled = use("hurl-through-hell", warlock.build(), request("hurl-through-hell"));
		assertThat(hurled.resourceUses()).isEqualTo(Map.of("HURL_THROUGH_HELL", 1));
		assertThat(hurled.effect()).isEqualTo(FeatureUseRules.Effect.NONE);
		assertThat(hurled.pactSlotsRecovered()).isFalse();
	}

	// ---------- races ----------

	@Test
	void breathWeaponUsesTheAncestryAndConstitution() {
		// 6th level red dragonborn: 3d6 fire, DEX save; CON + 2, proficiency + 3
		CatalogBreathWeapon red = new CatalogBreathWeapon(DamageType.FIRE, AreaShape.CONE, 15, AbilityKey.DEX, 3,
				Die.D6);

		FeatureUseRules.Outcome outcome = use("breath-weapon",
				dragonborn().level(6).modifier(AbilityKey.CON, 2).breathWeapon(red).build(), request("breath-weapon"));

		assertThat(outcome.resourceUses()).isEqualTo(Map.of("BREATH_WEAPON", 1));
		assertThat(outcome.effect()).isEqualTo(new FeatureUseRules.Effect(new SpellCastRules.Damage(
				new SpellCastRules.Dice(3, Die.D6, 0), DamageType.FIRE), AbilityKey.DEX, 13, null));
	}

	@Test
	void breathWeaponOnceUntilARest() {
		assertRuleViolation("breath-weapon", dragonborn().uses("BREATH_WEAPON", 1).build(), request("breath-weapon"),
				"No BREATH_WEAPON left: 1 of 1 used");
	}

	@Test
	void anUnconsciousDragonbornCannotBreathe() {
		assertRuleViolation("breath-weapon", dragonborn().hp(0).build(), request("breath-weapon"),
				"An unconscious character cannot use breath-weapon");
	}

	/** 1st level fighter with the breath weapon of a white dragon (2d6 cold, CON save). */
	private static User dragonborn() {
		return new User().characterClass(CharacterClass.FIGHTER)
				.resources(new ResourceDefinition("BREATH_WEAPON", "Breath Weapon", 1, Recharge.SHORT_REST))
				.breathWeapon(new CatalogBreathWeapon(DamageType.COLD, AreaShape.CONE, 15, AbilityKey.CON, 2, Die.D6));
	}

	/** 10th level sorcerer: 10 sorcery points; a 3rd level slot costs 5. */
	private static User sorcerer() {
		ResourceDefinition points = new ResourceDefinition("SORCERY_POINTS", "Sorcery Points", 10, Recharge.LONG_REST);
		return new User().characterClass(CharacterClass.SORCERER).subclass(Subclass.DRACONIC).level(10)
				.resources(points).value(ClassLevelValue.CREATING_SPELL_SLOT_COST_3, 5);
	}

	// ---------- helpers ----------

	private static List<InvalidField> check(String key, Subclass subclass, Request request) {
		return FeatureUseRules.checkRequest(definition(key), subclass, request.build());
	}

	private static FeatureUseRules.Outcome use(String key, FeatureUseRules.User user, Request request) {
		return FeatureUseRules.use(definition(key), user, request.build());
	}

	private static void assertRuleViolation(String key, FeatureUseRules.User user, Request request, String message) {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> use(key, user, request))
				.withMessage(message);
	}

	private static FeatureDefinition definition(String key) {
		return FeatureDefinitions.find(key).orElseThrow();
	}

	private static Request request(String feature) {
		return new Request(feature, null, null, null, null, null, null);
	}

	/** The request with "with" methods, to keep the tests short. */
	private record Request(String feature, Integer roll, Integer slotLevel, Integer amount, Boolean self,
			Boolean undeadOrFiend, Boolean frenzy) {

		Request withRoll(int value) {
			return new Request(feature, value, slotLevel, amount, self, undeadOrFiend, frenzy);
		}

		Request withSlotLevel(int value) {
			return new Request(feature, roll, value, amount, self, undeadOrFiend, frenzy);
		}

		Request withAmount(int value) {
			return new Request(feature, roll, slotLevel, value, self, undeadOrFiend, frenzy);
		}

		Request withSelf(boolean value) {
			return new Request(feature, roll, slotLevel, amount, value, undeadOrFiend, frenzy);
		}

		Request withUndeadOrFiend(boolean value) {
			return new Request(feature, roll, slotLevel, amount, self, value, frenzy);
		}

		Request withFrenzy(boolean value) {
			return new Request(feature, roll, slotLevel, amount, self, undeadOrFiend, value);
		}

		FeatureUseRules.Request build() {
			return new FeatureUseRules.Request(feature, roll, slotLevel, amount, self, undeadOrFiend, frenzy);
		}
	}

	/** Builder of the user: 1st level monk at 20/30 HP, conscious, no resources, slots or effects. */
	private static final class User {

		private CharacterClass characterClass = CharacterClass.MONK;
		private Subclass subclass;
		private int level = 1;
		private final Map<AbilityKey, Integer> modifiers = new EnumMap<>(AbilityKey.class);
		private int hp = 20;
		private int maxHp = 30;
		private boolean dead;
		private Set<Condition> conditions = Set.of();
		private List<ResourceDefinition> resources = List.of();
		private final Map<String, Integer> uses = new java.util.HashMap<>();
		private Set<String> effects = Set.of();
		private Set<FeatureChoice> choices = Set.of();
		private final Map<ClassLevelValue, OptionalInt> values = new EnumMap<>(ClassLevelValue.class);
		private final List<Integer> maxSlots = new ArrayList<>(Collections.nCopies(9, 0));
		private final List<Integer> slotsUsed = new ArrayList<>(Collections.nCopies(9, 0));
		private CatalogBreathWeapon breathWeapon;

		User() {
			Arrays.stream(AbilityKey.values()).forEach(ability -> modifiers.put(ability, 0));
		}

		User characterClass(CharacterClass value) {
			characterClass = value;
			return this;
		}

		User subclass(Subclass value) {
			subclass = value;
			return this;
		}

		User level(int value) {
			level = value;
			return this;
		}

		User modifier(AbilityKey ability, int value) {
			modifiers.put(ability, value);
			return this;
		}

		User hp(int value) {
			hp = value;
			return this;
		}

		User maxHp(int value) {
			maxHp = value;
			return this;
		}

		User dead() {
			dead = true;
			hp = 0;
			return this;
		}

		User conditions(Condition... values) {
			conditions = Set.of(values);
			return this;
		}

		User resources(ResourceDefinition... values) {
			resources = List.of(values);
			return this;
		}

		User uses(String key, int value) {
			uses.put(key, value);
			return this;
		}

		User effects(String... values) {
			effects = Set.of(values);
			return this;
		}

		User choices(FeatureChoice... newChoices) {
			choices = Set.of(newChoices);
			return this;
		}

		User value(ClassLevelValue key, int value) {
			values.put(key, OptionalInt.of(value));
			return this;
		}

		User slots(int... values) {
			for (int i = 0; i < values.length; i++) {
				maxSlots.set(i, values[i]);
			}
			return this;
		}

		User slotsUsed(int... values) {
			for (int i = 0; i < values.length; i++) {
				slotsUsed.set(i, values[i]);
			}
			return this;
		}

		User breathWeapon(CatalogBreathWeapon value) {
			breathWeapon = value;
			return this;
		}

		FeatureUseRules.User build() {
			FeatureRules.Owner owner = new FeatureRules.Owner(characterClass, subclass, level, modifiers::get, choices,
					new CatalogLevelValues(values, Map.of()), breathWeapon);
			return new FeatureUseRules.User(owner, new VitalState(hp, 0, 0, 0, dead), conditions, maxHp, resources,
					Map.copyOf(uses), effects, List.copyOf(maxSlots), List.copyOf(slotsUsed));
		}
	}
}
