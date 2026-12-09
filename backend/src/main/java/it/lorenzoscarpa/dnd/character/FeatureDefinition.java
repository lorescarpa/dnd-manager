package it.lorenzoscarpa.dnd.character;

import java.util.List;

/**
 * One row of the feature tables of docs/domain.md: how the feature works and what it spends.
 *
 * @param key             the catalog key (srd_features or srd_traits)
 * @param cost            null when the table has no ActionCost ("con i danni", "nel lancio", …)
 * @param resource        the resource the feature spends or defines; null without
 * @param resourceCost    how much of the resource one use needs at least (e.g. 3 ki)
 * @param slot            the slot one use spends, besides the resource
 * @param group           the variants of one feature by level (e.g. {@code bardic-inspiration}
 *                        for d6 … d12): the sheet shows only the latest; null without variants
 * @param blockingEffects the active effects that make the feature unavailable (its own effect, for
 *                        Frenzy also Rage)
 */
record FeatureDefinition(String key, FeatureKind kind, ActionCost cost, String resource, int resourceCost,
		Slot slot, String group, List<String> blockingEffects) {

	enum Slot {
		NONE,
		/** A spell slot of any level (e.g. Divine Smite). */
		SPELL,
		/** A pact slot (invocations that cast their spell once per long rest). */
		PACT
	}

	FeatureDefinition {
		blockingEffects = List.copyOf(blockingEffects);
	}

	/** The group, or the key for a feature without variants: what the dice and DCs depend on. */
	String id() {
		return group != null ? group : key;
	}

	FeatureDefinition inGroup(String newGroup) {
		return new FeatureDefinition(key, kind, cost, resource, resourceCost, slot, newGroup, blockingEffects);
	}

	FeatureDefinition spending(Slot newSlot) {
		return new FeatureDefinition(key, kind, cost, resource, resourceCost, newSlot, group, blockingEffects);
	}

	FeatureDefinition blockedBy(String... effects) {
		return new FeatureDefinition(key, kind, cost, resource, resourceCost, slot, group, List.of(effects));
	}
}
