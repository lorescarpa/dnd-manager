package it.lorenzoscarpa.dnd.character;

/**
 * The saved fields that the combat actions change: what {@link CombatRules} reads and returns.
 * A copy, not the entity, so the rules stay pure and can be tested without JPA.
 */
public record VitalState(int currentHp, int temporaryHp, int deathSaveSuccesses, int deathSaveFailures,
		boolean dead) {

	public VitalStatus status() {
		return CharacterRules.vitalStatus(dead, currentHp, deathSaveSuccesses);
	}

	VitalState withCurrentHp(int value) {
		return new VitalState(value, temporaryHp, deathSaveSuccesses, deathSaveFailures, dead);
	}

	VitalState withTemporaryHp(int value) {
		return new VitalState(currentHp, value, deathSaveSuccesses, deathSaveFailures, dead);
	}

	VitalState withDeathSaves(int successes, int failures) {
		return new VitalState(currentHp, temporaryHp, successes, failures, dead);
	}

	VitalState withDead(boolean value) {
		return new VitalState(currentHp, temporaryHp, deathSaveSuccesses, deathSaveFailures, value);
	}
}
