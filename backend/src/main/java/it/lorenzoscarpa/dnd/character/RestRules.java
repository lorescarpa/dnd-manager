package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.ArrayList;
import java.util.List;

/**
 * Rules of the short and long rest (docs/domain.md, "Riposi"). Pure, like {@link CombatRules}:
 * each method takes the current state and returns the new one, or throws
 * {@link RuleViolationException} when the state does not allow the rest.
 *
 * <p>Resources and active effects do not exist yet; slots, concentration and custom
 * features are recharged by the service, which owns the entities.
 */
public final class RestRules {

	private RestRules() {
	}

	public record ShortRestOutcome(VitalState state, int hitDiceSpent) {
	}

	public record LongRestOutcome(VitalState state, int hitDiceSpent, int exhaustion) {
	}

	/** Each roll between 1 and the faces of the class's hit die: an error per wrong roll (400). */
	public static List<InvalidField> checkHitDiceRolls(List<Integer> rolls, Die hitDie) {
		List<InvalidField> errors = new ArrayList<>();
		for (int i = 0; i < rolls.size(); i++) {
			int roll = rolls.get(i);
			if (roll < 1 || roll > hitDie.faces()) {
				errors.add(new InvalidField("hitDiceRolls[" + i + "]",
						"must be between 1 and " + hitDie.faces() + " (hit die " + hitDie + ")"));
			}
		}
		return errors;
	}

	/**
	 * Every hit die spent heals its roll plus the Constitution modifier, at least 0 per die
	 * (docs/decisions.md), up to the effective max HP. Allowed at 0 HP: healing wakes the
	 * character up as any other healing.
	 */
	public static ShortRestOutcome shortRest(VitalState state, int hitDiceSpent, int level, List<Integer> rolls,
			int constitutionModifier, int effectiveMaxHp) {
		if (state.dead()) {
			throw new RuleViolationException("A dead character cannot rest");
		}
		int available = level - hitDiceSpent;
		if (rolls.size() > available) {
			throw new RuleViolationException(
					"Not enough hit dice: " + rolls.size() + " spent, " + available + " available");
		}
		int healing = rolls.stream().mapToInt(roll -> Math.max(0, roll + constitutionModifier)).sum();
		VitalState next = healing > 0 ? CombatRules.heal(state, healing, effectiveMaxHp) : state;
		return new ShortRestOutcome(next, hitDiceSpent + rolls.size());
	}

	/** The long rest is possible: not dead and at least 1 HP. */
	public static void requireLongRest(VitalState state) {
		if (state.dead()) {
			throw new RuleViolationException("A dead character cannot rest");
		}
		if (state.currentHp() < 1) {
			throw new RuleViolationException("A long rest requires at least 1 hit point");
		}
	}

	/**
	 * Requires at least 1 HP and not dead (a character killed by exhaustion 6 keeps its HP).
	 * Exhaustion − 1 first, so the HP go to the max of the new level; temporary HP and death saves
	 * to 0; half the hit dice back (level / 2, at least 1).
	 */
	public static LongRestOutcome longRest(VitalState state, int hitDiceSpent, int level, int exhaustion,
			int maxHp) {
		requireLongRest(state);
		int newExhaustion = Math.max(0, exhaustion - 1);
		VitalState next = new VitalState(CharacterRules.effectiveMaxHp(maxHp, newExhaustion), 0, 0, 0, false);
		int recovered = Math.max(1, level / 2);
		return new LongRestOutcome(next, Math.max(0, hitDiceSpent - recovered), newExhaustion);
	}
}
