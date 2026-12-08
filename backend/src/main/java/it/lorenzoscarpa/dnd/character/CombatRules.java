package it.lorenzoscarpa.dnd.character;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Rules of the combat actions on hit points and death saves (docs/domain.md, "Danni e punti
 * ferita", "Tiri contro la morte"). Pure: each method takes the current state and returns the new
 * one, or throws {@link RuleViolationException} when the state does not allow the action.
 *
 * <p>STABLE is stored as 3 successes. The SRD resets both counters when the character becomes
 * stable or regains hit points, so a stable character always has 0 failures.
 */
public final class CombatRules {

	public static final int DEATH_SAVE_DC = 10;
	private static final int MAX_DEATH_SAVES = 3;
	private static final Set<Condition> CONCENTRATION_BREAKERS = EnumSet.of(Condition.INCAPACITATED,
			Condition.PARALYZED, Condition.PETRIFIED, Condition.STUNNED, Condition.UNCONSCIOUS);

	private CombatRules() {
	}

	/** New state and the amounts to show the user. */
	public record DamageOutcome(VitalState state, int damageAfterDefenses, int temporaryHpLost, int hpLost) {
	}

	/** Immunity (0), then resistance (half, rounded down), then vulnerability (double). */
	public static int damageAfterDefenses(int amount, DamageType type, DamageDefenses defenses) {
		if (defenses.immunities().contains(type)) {
			return 0;
		}
		int damage = amount;
		if (defenses.resistances().contains(type)) {
			damage /= 2;
		}
		if (defenses.vulnerabilities().contains(type)) {
			damage *= 2;
		}
		return damage;
	}

	/**
	 * Temporary HP first, then HP. Dropping to 0 HP: dead if the damage left over is at least the
	 * effective max HP (massive damage), otherwise unconscious. Already at 0 HP: one failure (two
	 * if critical), dead with a damage at least equal to the effective max HP; a stable character
	 * starts rolling again. Damage absorbed entirely by temporary HP changes nothing else.
	 */
	public static DamageOutcome takeDamage(VitalState state, int amount, DamageType type, boolean critical,
			DamageDefenses defenses, int effectiveMaxHp) {
		if (state.dead()) {
			throw new RuleViolationException("A dead character cannot take damage");
		}
		int damage = damageAfterDefenses(amount, type, defenses);
		int temporaryHpLost = Math.min(state.temporaryHp(), damage);
		int remaining = damage - temporaryHpLost;
		VitalState next = state.withTemporaryHp(state.temporaryHp() - temporaryHpLost);
		if (remaining == 0) {
			return new DamageOutcome(next, damage, temporaryHpLost, 0);
		}

		if (state.currentHp() > 0) {
			int hpLost = Math.min(state.currentHp(), remaining);
			next = next.withCurrentHp(state.currentHp() - hpLost);
			if (next.currentHp() == 0 && remaining - hpLost >= effectiveMaxHp) {
				next = next.withDead(true);
			}
			return new DamageOutcome(next, damage, temporaryHpLost, hpLost);
		}

		if (remaining >= effectiveMaxHp) {
			return new DamageOutcome(next.withDead(true), damage, temporaryHpLost, 0);
		}
		// A stable character (3 successes) is dying again: the successes start from 0.
		int successes = state.status() == VitalStatus.STABLE ? 0 : state.deathSaveSuccesses();
		int failures = Math.min(MAX_DEATH_SAVES, state.deathSaveFailures() + (critical ? 2 : 1));
		next = next.withDeathSaves(successes, failures).withDead(failures == MAX_DEATH_SAVES);
		return new DamageOutcome(next, damage, temporaryHpLost, 0);
	}

	/** Up to the effective max HP; from 0 HP the character wakes up and the death saves reset. */
	public static VitalState heal(VitalState state, int amount, int effectiveMaxHp) {
		if (state.dead()) {
			throw new RuleViolationException("A dead character cannot be healed");
		}
		int hp = Math.min(effectiveMaxHp, state.currentHp() + amount);
		VitalState next = state.withCurrentHp(Math.max(state.currentHp(), hp));
		return next.currentHp() > 0 ? next.withDeathSaves(0, 0) : next;
	}

	/** Replaces the temporary HP: they do not add up, the client asks the user which to keep. */
	public static VitalState setTemporaryHp(VitalState state, int amount) {
		if (state.dead()) {
			throw new RuleViolationException("A dead character cannot gain temporary hit points");
		}
		return state.withTemporaryHp(amount);
	}

	/** Natural 20: back to 1 HP. Natural 1: two failures. Otherwise success from 10. */
	public static VitalState rollDeathSave(VitalState state, int roll) {
		requireUnconscious(state);
		if (roll == 20) {
			return state.withCurrentHp(1).withDeathSaves(0, 0);
		}
		if (roll >= DEATH_SAVE_DC) {
			int successes = state.deathSaveSuccesses() + 1;
			return successes == MAX_DEATH_SAVES
					? state.withDeathSaves(MAX_DEATH_SAVES, 0) // stable
					: state.withDeathSaves(successes, state.deathSaveFailures());
		}
		int failures = Math.min(MAX_DEATH_SAVES, state.deathSaveFailures() + (roll == 1 ? 2 : 1));
		return state.withDeathSaves(state.deathSaveSuccesses(), failures).withDead(failures == MAX_DEATH_SAVES);
	}

	/** Stays at 0 HP and stops rolling. */
	public static VitalState stabilize(VitalState state) {
		requireUnconscious(state);
		return state.withDeathSaves(MAX_DEATH_SAVES, 0);
	}

	/** Back to 1 HP with the death saves reset. Not while exhaustion 6 would kill again. */
	public static VitalState revive(VitalState state, int exhaustion) {
		if (!state.dead()) {
			throw new RuleViolationException("Only a dead character can be revived");
		}
		if (exhaustion >= 6) {
			throw new RuleViolationException("Reduce the exhaustion level below 6 before reviving the character");
		}
		return state.withCurrentHp(1).withDeathSaves(0, 0).withDead(false);
	}

	/**
	 * Allowed also when dead. Level 6 kills; lowering the level does not revive. HP above the new
	 * effective max HP (halved from level 4) are lowered to it.
	 */
	public static VitalState changeExhaustion(VitalState state, int level, int maxHp) {
		VitalState next = state.withCurrentHp(Math.min(state.currentHp(), CharacterRules.effectiveMaxHp(maxHp, level)));
		return level >= 6 ? next.withDead(true) : next;
	}

	/**
	 * Concentration ends at 0 HP, at death and with the conditions that incapacitate:
	 * incapacitated, paralyzed, petrified, stunned, unconscious.
	 */
	public static boolean endsConcentration(VitalState state, Set<Condition> conditions) {
		return state.dead() || state.currentHp() == 0 || !Collections.disjoint(conditions, CONCENTRATION_BREAKERS);
	}

	/** DC of the Constitution save to keep concentrating: max(10, ⌊damage / 2⌋). */
	public static int concentrationCheckDc(int damage) {
		return Math.max(10, damage / 2);
	}

	private static void requireUnconscious(VitalState state) {
		if (state.status() != VitalStatus.UNCONSCIOUS) {
			throw new RuleViolationException(
					"Only an unconscious character at 0 hit points can do this; status is " + state.status());
		}
	}
}
