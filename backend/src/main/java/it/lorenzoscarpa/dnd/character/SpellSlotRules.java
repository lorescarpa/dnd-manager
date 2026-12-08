package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogSpellcasting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Spell slots and pact slots (docs/domain.md, "spellSlotsMax", "pactSlots"). Pure: lists of 9
 * values, one per spell level (index 0 = 1st level).
 *
 * <p>The class table stores the warlock pact slots in the column of their level: for the warlock
 * they are pact slots, not spell slots.
 */
final class SpellSlotRules {

	static final int LEVELS = 9;

	/** All the pact slots have the same level. */
	record PactSlots(int level, int max) {
	}

	private SpellSlotRules() {
	}

	static List<Integer> none() {
		return Collections.nCopies(LEVELS, 0);
	}

	/** Slots of the class table plus the extra slots (Flexible Casting); none from the table for the warlock. */
	static List<Integer> maxSlots(CharacterClass characterClass, Optional<CatalogSpellcasting> table,
			List<Integer> extra) {
		List<Integer> fromTable = characterClass == CharacterClass.WARLOCK
				? none()
				: table.map(CatalogSpellcasting::slots).orElse(none());
		List<Integer> max = new ArrayList<>(LEVELS);
		for (int i = 0; i < LEVELS; i++) {
			max.add(fromTable.get(i) + extra.get(i));
		}
		return List.copyOf(max);
	}

	/** Only for the warlock: the slots of the table, at the highest level that has any. */
	static Optional<PactSlots> pactSlots(CharacterClass characterClass, Optional<CatalogSpellcasting> table) {
		if (characterClass != CharacterClass.WARLOCK) {
			return Optional.empty();
		}
		return table.flatMap(row -> {
			int level = SpellRules.maxSpellLevel(row);
			return level == 0 ? Optional.empty() : Optional.of(new PactSlots(level, row.slots().get(level - 1)));
		});
	}

	/** Used slots above the new maximum go back to it (a level or class change in the PUT). */
	static List<Integer> clampUsed(List<Integer> used, List<Integer> max) {
		List<Integer> clamped = new ArrayList<>(LEVELS);
		for (int i = 0; i < LEVELS; i++) {
			clamped.add(Math.min(used.get(i), max.get(i)));
		}
		return List.copyOf(clamped);
	}

	static int clampPactUsed(int used, Optional<PactSlots> pact) {
		return Math.min(used, pact.map(PactSlots::max).orElse(0));
	}

	/** One more slot of the level (1–9) used. */
	static List<Integer> spend(List<Integer> used, int level) {
		List<Integer> next = new ArrayList<>(used);
		next.set(level - 1, used.get(level - 1) + 1);
		return List.copyOf(next);
	}
}
