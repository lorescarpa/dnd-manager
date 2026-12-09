package it.lorenzoscarpa.dnd.character;

import java.util.EnumSet;
import java.util.Set;

/**
 * D&D 5e (SRD 5.1) formulas for the computed fields of a character sheet (see docs/domain.md).
 * Pure functions: no Spring, no persistence, no state.
 */
public final class CharacterRules {

	/** Name of the unarmed strike in the attack options (SRD texts stay in English). */
	public static final String UNARMED_STRIKE = "Unarmed Strike";

	/** Conditions that leave a creature unable to move (speed 0). */
	private static final Set<Condition> IMMOBILIZING = EnumSet.of(
			Condition.GRAPPLED, Condition.RESTRAINED, Condition.PARALYZED, Condition.PETRIFIED,
			Condition.STUNNED, Condition.UNCONSCIOUS);

	private CharacterRules() {
	}

	/** How proficient a character is in a skill. */
	public enum Proficiency {
		NONE, PROFICIENT, EXPERTISE
	}

	/**
	 * ⌊(score − 10) / 2⌋. {@code Math.floorDiv} rounds down; plain {@code /} would round toward
	 * zero and give −4 instead of −5 for a score of 1.
	 */
	public static int abilityModifier(int score) {
		return Math.floorDiv(score - 10, 2);
	}

	/** 2 + ⌊(level − 1) / 4⌋. level ≥ 1, so plain integer division already rounds down. */
	public static int proficiencyBonus(int level) {
		return 2 + (level - 1) / 4;
	}

	/** modifier of the skill's ability + (proficient ? proficiencyBonus : 0). */
	public static int skill(int modifier, boolean proficient, int proficiencyBonus) {
		return modifier + (proficient ? proficiencyBonus : 0);
	}

	/**
	 * modifier + 2 × proficiencyBonus with expertise, proficiencyBonus with proficiency, otherwise
	 * the bonus to checks without proficiency (see {@link #untrainedCheckBonus}).
	 */
	public static int skill(int modifier, Proficiency proficiency, int proficiencyBonus, int untrainedBonus) {
		return modifier + switch (proficiency) {
			case EXPERTISE -> 2 * proficiencyBonus;
			case PROFICIENT -> proficiencyBonus;
			case NONE -> untrainedBonus;
		};
	}

	/**
	 * Bonus to ability checks that do not already include the proficiency bonus:
	 * ⌊proficiencyBonus / 2⌋ with Jack of All Trades (bard from level 2), ⌈proficiencyBonus / 2⌉
	 * on STR, DEX and CON checks with Remarkable Athlete (Champion from level 7), otherwise 0.
	 * Without multiclassing the two never apply together; the higher one would win.
	 */
	public static int untrainedCheckBonus(AbilityKey ability, CharacterClass characterClass, Subclass subclass,
			int level) {
		int proficiencyBonus = proficiencyBonus(level);
		int bonus = 0;
		if (characterClass == CharacterClass.BARD && level >= 2) {
			bonus = proficiencyBonus / 2;
		}
		if (subclass == Subclass.CHAMPION && level >= 7
				&& (ability == AbilityKey.STR || ability == AbilityKey.DEX || ability == AbilityKey.CON)) {
			bonus = Math.max(bonus, (proficiencyBonus + 1) / 2);
		}
		return bonus;
	}

	/** modifier of the ability + (proficient ? proficiencyBonus : 0). */
	public static int savingThrow(int modifier, boolean proficient, int proficiencyBonus) {
		return modifier + (proficient ? proficiencyBonus : 0);
	}

	/** Dexterity modifier. */
	public static int initiative(AbilityScores scores) {
		return initiative(scores, 0);
	}

	/** Dexterity modifier + bonus to Dexterity checks without proficiency: initiative is one. */
	public static int initiative(AbilityScores scores, int untrainedDexterityBonus) {
		return abilityModifier(scores.dexterity()) + untrainedDexterityBonus;
	}

	/** 10 + skill(PERCEPTION). */
	public static int passivePerception(AbilityScores scores, int level, Set<SkillKey> skillProficiencies) {
		SkillKey perception = SkillKey.PERCEPTION;
		return 10 + skill(
				abilityModifier(scores.score(perception.ability())),
				skillProficiencies.contains(perception),
				proficiencyBonus(level));
	}

	/** 10 + the Perception skill value, already computed with expertise and untrained bonuses. */
	public static int passivePerception(int perceptionSkill) {
		return 10 + perceptionSkill;
	}

	/**
	 * Skills with expertise allowed: rogue 2 from level 1 and 4 from level 6, bard 2 from level 3
	 * and 4 from level 10, nobody else.
	 */
	public static int maxExpertise(CharacterClass characterClass, int level) {
		return switch (characterClass) {
			case ROGUE -> level >= 6 ? 4 : 2;
			case BARD -> level >= 10 ? 4 : level >= 3 ? 2 : 0;
			default -> 0;
		};
	}

	// ---------- hit points and state ----------

	/** maxHp, halved rounding down with exhaustion 4 or more. */
	public static int effectiveMaxHp(int maxHp, int exhaustion) {
		return exhaustion >= 4 ? maxHp / 2 : maxHp;
	}

	/**
	 * DEAD if the dead flag is set; CONSCIOUS above 0 HP; at 0 HP STABLE after 3 successes,
	 * otherwise UNCONSCIOUS.
	 */
	public static VitalStatus vitalStatus(boolean dead, int currentHp, int deathSaveSuccesses) {
		if (dead) {
			return VitalStatus.DEAD;
		}
		if (currentHp > 0) {
			return VitalStatus.CONSCIOUS;
		}
		return deathSaveSuccesses >= 3 ? VitalStatus.STABLE : VitalStatus.UNCONSCIOUS;
	}

	/**
	 * 0 when the character cannot move (not conscious, a condition that prevents movement,
	 * exhaustion 5 or more), halved rounding down with exhaustion 2 or more, otherwise the base
	 * speed.
	 *
	 * @param speed the base speed with the bonuses of the features (PassiveEffects.speedBonus)
	 */
	public static int effectiveSpeed(int speed, int exhaustion, Set<Condition> conditions, VitalStatus status) {
		if (status != VitalStatus.CONSCIOUS || exhaustion >= 5
				|| conditions.stream().anyMatch(IMMOBILIZING::contains)) {
			return 0;
		}
		return exhaustion >= 2 ? speed / 2 : speed;
	}

	// ---------- spells ----------

	/** 8 + proficiencyBonus + modifier of the spellcasting ability. */
	public static int spellSaveDc(int proficiencyBonus, int spellcastingModifier) {
		return 8 + proficiencyBonus + spellcastingModifier;
	}

	/** proficiencyBonus + modifier of the spellcasting ability. */
	public static int spellAttackBonus(int proficiencyBonus, int spellcastingModifier) {
		return proficiencyBonus + spellcastingModifier;
	}

	// ---------- attacks ----------

	/** d20 + modifier + (proficient ? proficiencyBonus : 0) + magic bonus. */
	public static int attackBonus(int modifier, boolean proficient, int proficiencyBonus, int magicBonus) {
		return modifier + (proficient ? proficiencyBonus : 0) + magicBonus;
	}

	/** Fixed part of the damage: modifier + magic bonus. */
	public static int damageBonus(int modifier, int magicBonus) {
		return modifier + magicBonus;
	}

	/** Unarmed strike: everyone is proficient, damage is 1 + Strength modifier (bludgeoning). */
	public static int unarmedDamage(int strengthModifier) {
		return 1 + strengthModifier;
	}

	/**
	 * Lowest natural d20 roll that is a critical hit: 20, 19 with Improved Critical (Champion
	 * from level 3), 18 with Superior Critical (Champion from level 15).
	 */
	public static int criticalRange(Subclass subclass, int level) {
		if (subclass != Subclass.CHAMPION || level < 3) {
			return 20;
		}
		return level >= 15 ? 18 : 19;
	}

	// ---------- defenses ----------

	/**
	 * Resistances from race and draconic ancestry: dwarves to poison (Dwarven Resilience),
	 * tieflings to fire (Hellish Resistance), dragonborn to the damage type of their ancestry
	 * (none until the ancestry is set).
	 */
	public static Set<DamageType> racialResistances(Race race, DraconicAncestry ancestry) {
		return switch (race) {
			case DWARF -> EnumSet.of(DamageType.POISON);
			case TIEFLING -> EnumSet.of(DamageType.FIRE);
			case DRAGONBORN -> ancestry == null ? EnumSet.noneOf(DamageType.class) : EnumSet.of(ancestry.damageType());
			default -> EnumSet.noneOf(DamageType.class);
		};
	}
}
