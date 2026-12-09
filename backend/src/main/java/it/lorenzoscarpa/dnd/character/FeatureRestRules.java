package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The features that act in the rests (docs/domain.md, "Riposi" and the classes): Arcane Recovery and
 * Natural Recovery, Song of Rest, Sorcerous Restoration, Fiendish Resilience. Pure: it reads the state
 * and returns the changes, the service saves them.
 */
final class FeatureRestRules {

	static final String ARCANE_RECOVERY = "ARCANE_RECOVERY";
	static final String NATURAL_RECOVERY = "NATURAL_RECOVERY";
	static final String SORCERY_POINTS = "SORCERY_POINTS";
	/** Sorcerer, Sorcerous Restoration: 4 sorcery points back in a short rest. */
	static final int SORCEROUS_RESTORATION_POINTS = 4;

	private FeatureRestRules() {
	}

	/** Some spell slots of one level recovered in a short rest. */
	record SlotRecovery(int level, int count) {
	}

	/**
	 * Slots recovered with Arcane Recovery or Natural Recovery.
	 *
	 * @param resource  the resource spent
	 * @param used      its new uses
	 * @param slotsUsed the new used spell slots, by level
	 */
	record Recovery(String resource, int used, List<Integer> slotsUsed) {
	}

	/**
	 * The errors of the request alone (400): Song of Rest needs at least one hit die spent, every
	 * level of the recovered slots appears once.
	 */
	static List<InvalidField> checkRequest(List<Integer> hitDiceRolls, Integer songOfRestRoll,
			List<SlotRecovery> slotRecovery) {
		List<InvalidField> errors = new ArrayList<>();
		if (songOfRestRoll != null && hitDiceRolls.isEmpty()) {
			errors.add(new InvalidField("songOfRestRoll", "requires at least one hit die spent"));
		}
		Set<Integer> levels = new HashSet<>();
		slotRecovery.stream()
				.map(SlotRecovery::level)
				.filter(level -> !levels.add(level))
				.distinct()
				.forEach(level -> errors.add(new InvalidField("slotRecovery", "has level " + level + " more than once")));
		return errors;
	}

	/**
	 * Arcane Recovery (wizard) or Natural Recovery (Circle of the Land): once per long rest, slots of
	 * at most ⌈level / 2⌉ levels in all, only slots spent. The 6th level and above are excluded by
	 * the contract (at most 5). Empty without slots to recover: then nothing is spent.
	 *
	 * @param level     the character level
	 * @param resources the resources the character has
	 * @param slotsUsed the used spell slots, by level (index 0 = 1st level)
	 */
	static Optional<Recovery> recoverSlots(List<SlotRecovery> slots, int level, List<ResourceDefinition> resources,
			Map<String, Integer> resourceUses, List<Integer> slotsUsed) {
		if (slots.isEmpty()) {
			return Optional.empty();
		}
		ResourceDefinition resource = resources.stream()
				.filter(candidate -> candidate.key().equals(ARCANE_RECOVERY) || candidate.key().equals(NATURAL_RECOVERY))
				.findFirst()
				.orElseThrow(() -> new RuleViolationException(
						"The character has no arcane-recovery or natural-recovery: it cannot recover spell slots"));
		int used = resourceUses.getOrDefault(resource.key(), 0);
		if (resource.max() != null && used >= resource.max()) {
			throw new RuleViolationException(
					"No %s left: %d of %d used".formatted(resource.key(), used, resource.max()));
		}
		int levels = slots.stream().mapToInt(slot -> slot.level() * slot.count()).sum();
		int limit = (level + 1) / 2;
		if (levels > limit) {
			throw new RuleViolationException(
					"The recovered slots add up to %d levels: at most %d at level %d".formatted(levels, limit, level));
		}
		List<Integer> next = new ArrayList<>(slotsUsed);
		for (SlotRecovery slot : slots) {
			int spent = next.get(slot.level() - 1);
			if (slot.count() > spent) {
				throw new RuleViolationException("Only %d spell slots of level %d are used: %d cannot be recovered"
						.formatted(spent, slot.level(), slot.count()));
			}
			next.set(slot.level() - 1, spent - slot.count());
		}
		return Optional.of(new Recovery(resource.key(), used + 1, List.copyOf(next)));
	}

	/**
	 * Sorcerous Restoration: the new uses of the sorcery points after a short rest, 4 fewer and at
	 * least 0. Empty without the feature.
	 *
	 * @param featureIds the features of the character ({@link FeatureRules#ids})
	 */
	static Optional<Integer> sorcerousRestoration(Set<String> featureIds, Map<String, Integer> resourceUses) {
		if (!featureIds.contains("sorcerous-restoration")) {
			return Optional.empty();
		}
		return Optional.of(Math.max(0, resourceUses.getOrDefault(SORCERY_POINTS, 0) - SORCEROUS_RESTORATION_POINTS));
	}

	/**
	 * Fiendish Resilience: the effect of the chosen type, which replaces the one before.
	 *
	 * @throws RuleViolationException without the feature
	 */
	static String fiendishResilience(DamageType type, Set<String> featureIds) {
		if (!featureIds.contains("fiendish-resilience")) {
			throw new RuleViolationException("The character has no fiendish-resilience");
		}
		return PassiveEffects.FIENDISH_RESILIENCE + type.name();
	}

	/** The Fiendish Resilience effects to end before starting the chosen one. */
	static Set<String> fiendishResilienceEffects(Set<String> activeEffects) {
		Set<String> result = new HashSet<>();
		activeEffects.stream().filter(effect -> effect.startsWith(PassiveEffects.FIENDISH_RESILIENCE)).forEach(result::add);
		return Set.copyOf(result);
	}
}
