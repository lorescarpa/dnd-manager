package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.character.CharacterRules.Proficiency;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.EnumSource.Mode;

/**
 * Formulas added for the combat sheet (docs/domain.md, "Campi calcolati" and "Combattimento").
 * The original formulas are in CharacterRulesTest. Expected values come from the SRD 5.1 rules,
 * with the edge cases of each formula (levels where a value changes, odd numbers when halving).
 */
class CharacterRulesCombatTest {

	// ---------- skills: expertise and untrained bonus ----------

	@ParameterizedTest(name = "modifier {0}, {1}, untrained bonus {2} → {3}")
	@CsvSource({
			"2, EXPERTISE, 0, 8", // 2 + 2 × 3
			"2, PROFICIENT, 0, 5",
			"2, NONE, 0, 2",
			"2, NONE, 1, 3", // the untrained bonus applies only without proficiency
			"2, PROFICIENT, 1, 5",
			"2, EXPERTISE, 1, 8",
			"-1, EXPERTISE, 0, 5" // negative modifier
	})
	void skillWithProficiencyLevels(int modifier, Proficiency proficiency, int untrainedBonus, int expected) {
		assertThat(CharacterRules.skill(modifier, proficiency, 3, untrainedBonus)).isEqualTo(expected);
	}

	@ParameterizedTest(name = "bard level {0} → {1}")
	@CsvSource({
			"1, 0", // Jack of All Trades from level 2
			"2, 1", // ⌊2 / 2⌋
			"5, 1", // ⌊3 / 2⌋: rounds down
			"9, 2", // ⌊4 / 2⌋
			"13, 2", // ⌊5 / 2⌋
			"17, 3" // ⌊6 / 2⌋
	})
	void jackOfAllTradesIsHalfProficiencyRoundedDown(int level, int expected) {
		for (AbilityKey ability : AbilityKey.values()) {
			assertThat(CharacterRules.untrainedCheckBonus(ability, CharacterClass.BARD, null, level))
					.as(ability.name())
					.isEqualTo(expected);
		}
	}

	@ParameterizedTest(name = "champion level {0} → {1}")
	@CsvSource({
			"6, 0", // Remarkable Athlete from level 7
			"7, 2", // ⌈3 / 2⌉: rounds up
			"9, 2", // ⌈4 / 2⌉
			"13, 3", // ⌈5 / 2⌉
			"17, 3" // ⌈6 / 2⌉
	})
	void remarkableAthleteIsHalfProficiencyRoundedUpOnPhysicalAbilities(int level, int expected) {
		for (AbilityKey ability : EnumSet.of(AbilityKey.STR, AbilityKey.DEX, AbilityKey.CON)) {
			assertThat(CharacterRules.untrainedCheckBonus(ability, CharacterClass.FIGHTER, Subclass.CHAMPION, level))
					.as(ability.name())
					.isEqualTo(expected);
		}
	}

	@ParameterizedTest
	@EnumSource(value = AbilityKey.class, names = { "INT", "WIS", "CHA" })
	void remarkableAthleteDoesNotApplyToMentalAbilities(AbilityKey ability) {
		assertThat(CharacterRules.untrainedCheckBonus(ability, CharacterClass.FIGHTER, Subclass.CHAMPION, 20))
				.isZero();
	}

	@ParameterizedTest
	@EnumSource(value = CharacterClass.class, names = "BARD", mode = Mode.EXCLUDE)
	void otherClassesHaveNoUntrainedBonus(CharacterClass characterClass) {
		assertThat(CharacterRules.untrainedCheckBonus(AbilityKey.DEX, characterClass, null, 20)).isZero();
		assertThat(CharacterRules.untrainedCheckBonus(AbilityKey.DEX, characterClass, Subclass.CUSTOM, 20)).isZero();
	}

	@Test
	void initiativeAddsTheUntrainedDexterityBonus() {
		AbilityScores scores = new AbilityScores(10, 14, 10, 10, 10, 10);

		assertThat(CharacterRules.initiative(scores, 0)).isEqualTo(2);
		assertThat(CharacterRules.initiative(scores, 2)).isEqualTo(4);
		assertThat(CharacterRules.initiative(scores)).isEqualTo(CharacterRules.initiative(scores, 0));
	}

	@Test
	void passivePerceptionIsTenPlusTheSkill() {
		assertThat(CharacterRules.passivePerception(5)).isEqualTo(15);
		assertThat(CharacterRules.passivePerception(-1)).isEqualTo(9);
	}

	@ParameterizedTest(name = "{0} level {1} → {2}")
	@CsvSource({
			"ROGUE, 1, 2",
			"ROGUE, 5, 2",
			"ROGUE, 6, 4",
			"ROGUE, 20, 4",
			"BARD, 2, 0",
			"BARD, 3, 2",
			"BARD, 9, 2",
			"BARD, 10, 4",
			"FIGHTER, 20, 0",
			"WIZARD, 20, 0"
	})
	void maxExpertise(CharacterClass characterClass, int level, int expected) {
		assertThat(CharacterRules.maxExpertise(characterClass, level)).isEqualTo(expected);
	}

	// ---------- hit points and state ----------

	@ParameterizedTest(name = "maxHp {0}, exhaustion {1} → {2}")
	@CsvSource({
			"20, 0, 20",
			"20, 3, 20",
			"20, 4, 10",
			"21, 4, 10", // rounds down
			"21, 6, 10",
			"1, 4, 0" // halving 1 rounds down to 0, as the rule says
	})
	void effectiveMaxHp(int maxHp, int exhaustion, int expected) {
		assertThat(CharacterRules.effectiveMaxHp(maxHp, exhaustion)).isEqualTo(expected);
	}

	@ParameterizedTest(name = "dead {0}, hp {1}, successes {2} → {3}")
	@CsvSource({
			"false, 5, 0, CONSCIOUS",
			"false, 1, 3, CONSCIOUS",
			"false, 0, 0, UNCONSCIOUS",
			"false, 0, 2, UNCONSCIOUS",
			"false, 0, 3, STABLE",
			"true, 0, 0, DEAD",
			"true, 10, 3, DEAD" // dead wins over everything (e.g. massive damage)
	})
	void vitalStatus(boolean dead, int currentHp, int successes, VitalStatus expected) {
		assertThat(CharacterRules.vitalStatus(dead, currentHp, successes)).isEqualTo(expected);
	}

	@ParameterizedTest(name = "speed {0}, exhaustion {1} → {2}")
	@CsvSource({
			"30, 0, 30",
			"30, 1, 30",
			"30, 2, 15",
			"25, 2, 12", // rounds down
			"25, 4, 12",
			"30, 5, 0",
			"30, 6, 0"
	})
	void effectiveSpeedWithExhaustion(int speed, int exhaustion, int expected) {
		assertThat(CharacterRules.effectiveSpeed(speed, exhaustion, Set.of(), VitalStatus.CONSCIOUS))
				.isEqualTo(expected);
	}

	@ParameterizedTest
	@EnumSource(value = Condition.class,
			names = { "GRAPPLED", "RESTRAINED", "PARALYZED", "PETRIFIED", "STUNNED", "UNCONSCIOUS" })
	void conditionsThatPreventMovementSetSpeedToZero(Condition condition) {
		assertThat(CharacterRules.effectiveSpeed(30, 0, Set.of(condition), VitalStatus.CONSCIOUS)).isZero();
	}

	@ParameterizedTest
	@EnumSource(value = Condition.class,
			names = { "GRAPPLED", "RESTRAINED", "PARALYZED", "PETRIFIED", "STUNNED", "UNCONSCIOUS" },
			mode = Mode.EXCLUDE)
	void otherConditionsKeepTheSpeed(Condition condition) {
		assertThat(CharacterRules.effectiveSpeed(30, 0, Set.of(condition), VitalStatus.CONSCIOUS)).isEqualTo(30);
	}

	@ParameterizedTest
	@EnumSource(value = VitalStatus.class, names = "CONSCIOUS", mode = Mode.EXCLUDE)
	void aCharacterThatIsNotConsciousCannotMove(VitalStatus status) {
		assertThat(CharacterRules.effectiveSpeed(30, 0, Set.of(), status)).isZero();
	}

	// ---------- spells ----------

	@Test
	void spellSaveDcAndAttackBonus() {
		// Level 5 wizard with INT 18: proficiency 3, modifier 4.
		assertThat(CharacterRules.spellSaveDc(3, 4)).isEqualTo(15);
		assertThat(CharacterRules.spellAttackBonus(3, 4)).isEqualTo(7);
		// Negative modifier.
		assertThat(CharacterRules.spellSaveDc(2, -1)).isEqualTo(9);
		assertThat(CharacterRules.spellAttackBonus(2, -1)).isEqualTo(1);
	}

	@Test
	void spellcastingAbilityDependsOnClassAndLevel() {
		assertThat(CharacterClass.WIZARD.spellcastingAbility(1)).contains(AbilityKey.INT);
		assertThat(CharacterClass.CLERIC.spellcastingAbility(1)).contains(AbilityKey.WIS);
		assertThat(CharacterClass.DRUID.spellcastingAbility(1)).contains(AbilityKey.WIS);
		assertThat(CharacterClass.BARD.spellcastingAbility(1)).contains(AbilityKey.CHA);
		assertThat(CharacterClass.SORCERER.spellcastingAbility(1)).contains(AbilityKey.CHA);
		assertThat(CharacterClass.WARLOCK.spellcastingAbility(1)).contains(AbilityKey.CHA);
		// Paladins and rangers cast spells from level 2.
		assertThat(CharacterClass.PALADIN.spellcastingAbility(1)).isEmpty();
		assertThat(CharacterClass.PALADIN.spellcastingAbility(2)).contains(AbilityKey.CHA);
		assertThat(CharacterClass.RANGER.spellcastingAbility(1)).isEmpty();
		assertThat(CharacterClass.RANGER.spellcastingAbility(2)).contains(AbilityKey.WIS);
		for (CharacterClass nonCaster : EnumSet.of(CharacterClass.BARBARIAN, CharacterClass.FIGHTER,
				CharacterClass.MONK, CharacterClass.ROGUE)) {
			assertThat(nonCaster.spellcastingAbility(20)).as(nonCaster.name()).isEmpty();
		}
	}

	// ---------- attacks ----------

	@ParameterizedTest(name = "modifier {0}, proficient {1}, proficiency {2}, magic {3} → {4}")
	@CsvSource({
			"3, true, 2, 0, 5",
			"3, false, 2, 0, 3",
			"3, true, 2, 1, 6",
			"-1, true, 3, 3, 5",
			"0, false, 6, 2, 2"
	})
	void attackBonus(int modifier, boolean proficient, int proficiencyBonus, int magicBonus, int expected) {
		assertThat(CharacterRules.attackBonus(modifier, proficient, proficiencyBonus, magicBonus)).isEqualTo(expected);
	}

	@Test
	void damageBonusAddsModifierAndMagicBonusButNotProficiency() {
		assertThat(CharacterRules.damageBonus(3, 0)).isEqualTo(3);
		assertThat(CharacterRules.damageBonus(3, 2)).isEqualTo(5);
		assertThat(CharacterRules.damageBonus(-1, 1)).isZero();
	}

	@ParameterizedTest(name = "STR modifier {0} → {1}")
	@CsvSource({ "-1, 0", "0, 1", "3, 4" })
	void unarmedStrikeDealsOnePlusStrength(int strengthModifier, int expected) {
		assertThat(CharacterRules.unarmedDamage(strengthModifier)).isEqualTo(expected);
	}

	@ParameterizedTest(name = "champion level {0} → {1}")
	@CsvSource({ "2, 20", "3, 19", "14, 19", "15, 18", "20, 18" })
	void championImprovesTheCriticalRange(int level, int expected) {
		assertThat(CharacterRules.criticalRange(Subclass.CHAMPION, level)).isEqualTo(expected);
	}

	@ParameterizedTest
	@EnumSource(value = Subclass.class, names = "CHAMPION", mode = Mode.EXCLUDE)
	void otherSubclassesCritOnlyOnTwenty(Subclass subclass) {
		assertThat(CharacterRules.criticalRange(subclass, 20)).isEqualTo(20);
		assertThat(CharacterRules.criticalRange(null, 20)).isEqualTo(20);
	}

	// ---------- defenses ----------

	@Test
	void racialResistances() {
		assertThat(CharacterRules.racialResistances(Race.DWARF, null)).containsExactly(DamageType.POISON);
		assertThat(CharacterRules.racialResistances(Race.TIEFLING, null)).containsExactly(DamageType.FIRE);
		assertThat(CharacterRules.racialResistances(Race.DRAGONBORN, DraconicAncestry.SILVER))
				.containsExactly(DamageType.COLD);
		assertThat(CharacterRules.racialResistances(Race.DRAGONBORN, null)).isEmpty(); // ancestry not set yet
		for (Race race : EnumSet.of(Race.ELF, Race.GNOME, Race.HALF_ELF, Race.HALFLING, Race.HALF_ORC, Race.HUMAN)) {
			assertThat(CharacterRules.racialResistances(race, null)).as(race.name()).isEmpty();
		}
	}

	@ParameterizedTest(name = "{0} → {1}")
	@CsvSource({
			"BLACK, ACID", "BLUE, LIGHTNING", "BRASS, FIRE", "BRONZE, LIGHTNING", "COPPER, ACID",
			"GOLD, FIRE", "GREEN, POISON", "RED, FIRE", "SILVER, COLD", "WHITE, COLD"
	})
	void draconicAncestryDamageTypes(DraconicAncestry ancestry, DamageType expected) {
		assertThat(ancestry.damageType()).isEqualTo(expected);
	}

	@ParameterizedTest(name = "{0} → {1}")
	@CsvSource({
			"BARBARIAN, D12", "BARD, D8", "CLERIC, D8", "DRUID, D8", "FIGHTER, D10", "MONK, D8",
			"PALADIN, D10", "RANGER, D10", "ROGUE, D8", "SORCERER, D6", "WARLOCK, D8", "WIZARD, D6"
	})
	void hitDiceOfTheClasses(CharacterClass characterClass, Die expected) {
		assertThat(characterClass.hitDie()).isEqualTo(expected);
	}
}
