package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.CatalogSpellcasting;
import it.lorenzoscarpa.dnd.srd.CatalogSubclassSpell;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Rule "Incantesimi del personaggio" of docs/domain.md and the spells always prepared by the
 * subclass, checked against the SRD class tables. Pure, as {@link FeatureChoiceRules}.
 */
final class SpellRules {

	/** Circle of the Land, Bonus Cantrip: one more druid cantrip from 2nd level. */
	static final int LAND_BONUS_CANTRIP_LEVEL = 2;
	/** Pact of the Tome: three cantrips of any list, beyond the limit. */
	static final int TOME_CANTRIPS = 3;
	static final String PACT_OF_THE_TOME = "pact-of-the-tome";
	/** Mystic Arcanum: one spell for each of these levels, when the class table gives its use. */
	private static final Map<Integer, ClassLevelValue> MYSTIC_ARCANUM = Map.of(
			6, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_6, 7, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_7,
			8, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_8, 9, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_9);

	private SpellRules() {
	}

	/**
	 * The spells beyond the class limits (docs/domain.md, "Incantesimi del personaggio").
	 *
	 * @param extraCantrips       cantrips beyond the limit (Circle of the Land, Pact of the Tome)
	 * @param anyListCantrips     cantrips that can come from any list (Pact of the Tome)
	 * @param bookRituals         with Book of Ancient Secrets, the rituals among the spells; empty
	 *                            without the invocation
	 * @param mysticArcanumLevels the levels (6–9) of Mystic Arcanum reached
	 */
	record Extras(int extraCantrips, int anyListCantrips, Set<String> bookRituals, Set<Integer> mysticArcanumLevels) {

		static final Extras NONE = new Extras(0, 0, Set.of(), Set.of());
	}

	/**
	 * @param chosenOptions the options of the feature choices
	 * @param values        the class table at the level
	 * @param rituals       the spells of the request that are rituals
	 */
	static Extras extras(Subclass subclass, int level, Set<String> chosenOptions, CatalogLevelValues values,
			Set<String> rituals) {
		boolean tome = chosenOptions.contains(PACT_OF_THE_TOME);
		int extraCantrips = (subclass == Subclass.LAND && level >= LAND_BONUS_CANTRIP_LEVEL ? 1 : 0)
				+ (tome ? TOME_CANTRIPS : 0);
		Set<Integer> arcanum = new HashSet<>();
		MYSTIC_ARCANUM.forEach((spellLevel, key) -> {
			if (values.classValue(key).orElse(0) > 0) {
				arcanum.add(spellLevel);
			}
		});
		boolean book = chosenOptions.contains(SpellCastRules.BOOK_OF_ANCIENT_SECRETS);
		return new Extras(extraCantrips, tome ? TOME_CANTRIPS : 0, book ? Set.copyOf(rituals) : Set.of(),
				Set.copyOf(arcanum));
	}

	/** The highest level of the Book of Ancient Secrets rituals: half the level, rounded up. */
	static int bookRitualMaxLevel(int level) {
		return (level + 1) / 2;
	}

	/** SRD classes that prepare their spells each day; the others know a fixed number of them. */
	static boolean preparesSpells(CharacterClass characterClass) {
		return switch (characterClass) {
			case CLERIC, DRUID, PALADIN, WIZARD -> true;
			default -> false;
		};
	}

	/**
	 * Domain, oath and circle spells are always prepared; the spells of the Fiend are only added to
	 * the list the warlock can choose from.
	 */
	static boolean alwaysPreparesSubclassSpells(Subclass subclass) {
		return subclass == Subclass.LIFE || subclass == Subclass.DEVOTION || subclass == Subclass.LAND;
	}

	/** Highest level with at least one slot (the pact slots for the warlock); 0 without slots. */
	static int maxSpellLevel(CatalogSpellcasting table) {
		List<Integer> slots = table.slots();
		for (int level = slots.size(); level >= 1; level--) {
			if (slots.get(level - 1) > 0) {
				return level;
			}
		}
		return 0;
	}

	/** Spellcasting modifier + level (half level for the paladin, rounded down), at least 1. */
	static int maxPrepared(CharacterClass characterClass, int level, int spellcastingModifier) {
		int levelPart = characterClass == CharacterClass.PALADIN ? level / 2 : level;
		return Math.max(1, spellcastingModifier + levelPart);
	}

	/**
	 * Bard spells that may come from other lists: 2 for each Magical Secrets (levels 10, 14, 18),
	 * plus 2 with Additional Magical Secrets (Lore, level 6).
	 */
	static int magicalSecrets(CharacterClass characterClass, Subclass subclass, int level) {
		if (characterClass != CharacterClass.BARD) {
			return 0;
		}
		int secrets = 0;
		for (int secretsLevel : new int[] { 10, 14, 18 }) {
			if (level >= secretsLevel) {
				secrets += 2;
			}
		}
		if (subclass == Subclass.LORE && level >= 6) {
			secrets += 2;
		}
		return secrets;
	}

	/**
	 * Spells known from the class table; the 2 spells of Additional Magical Secrets (Lore) do not
	 * count against it. Null for the classes that prepare their spells.
	 */
	static Integer maxKnown(CatalogSpellcasting table, Subclass subclass, int level) {
		if (table.spellsKnown() == null) {
			return null;
		}
		return table.spellsKnown() + (subclass == Subclass.LORE && level >= 6 ? 2 : 0);
	}

	/**
	 * Spells always prepared by the subclass at this level, sorted by key, without repetitions (a
	 * Land spell can come from two terrains). Land spells need the terrain among the choices.
	 */
	static List<CatalogSpell> alwaysPrepared(Subclass subclass, int level, List<CatalogSubclassSpell> subclassSpells,
			Set<String> chosenOptions) {
		if (!alwaysPreparesSubclassSpells(subclass)) {
			return List.of();
		}
		Map<String, CatalogSpell> spells = new LinkedHashMap<>();
		for (CatalogSubclassSpell granted : subclassSpells) {
			if (granted.minLevel() <= level
					&& (granted.requiredFeature() == null || chosenOptions.contains(granted.requiredFeature()))) {
				spells.putIfAbsent(granted.spell().key(), granted.spell());
			}
		}
		return List.copyOf(spells.values());
	}

	/**
	 * The spells to save: {@code prepared} is kept only where it means something, for the levelled
	 * spells of the classes that prepare them (api.yaml: ignored for the others).
	 */
	static List<CharacterSpell> normalize(List<CharacterSpell> spells, CharacterClass characterClass,
			Map<String, CatalogSpell> catalog) {
		return spells.stream()
				.map(spell -> {
					CatalogSpell data = catalog.get(spell.spell());
					boolean prepared = spell.prepared() && preparesSpells(characterClass) && data != null
							&& data.level() > 0;
					return new CharacterSpell(spell.spell(), prepared);
				})
				.toList();
	}

	/**
	 * @param spells               in the order of the request, for the index in the error field
	 * @param spellcastingModifier modifier of the spellcasting ability (unused without spells)
	 * @param table                the class table at this level; empty for the classes without spells
	 * @param catalog              the spells of the request found in the catalog, by key
	 * @param subclassSpells       the spells given by the subclass, at any level
	 * @param alwaysPrepared       keys of the spells always prepared by the subclass at this level
	 */
	static List<InvalidField> check(List<CharacterSpell> spells, CharacterClass characterClass, Subclass subclass,
			int level, int spellcastingModifier, Optional<CatalogSpellcasting> table, Map<String, CatalogSpell> catalog,
			List<CatalogSubclassSpell> subclassSpells, Set<String> alwaysPrepared) {
		return check(spells, characterClass, subclass, level, spellcastingModifier, table, catalog, subclassSpells,
				alwaysPrepared, Extras.NONE);
	}

	/** As above, with the spells beyond the class limits. */
	static List<InvalidField> check(List<CharacterSpell> spells, CharacterClass characterClass, Subclass subclass,
			int level, int spellcastingModifier, Optional<CatalogSpellcasting> table, Map<String, CatalogSpell> catalog,
			List<CatalogSubclassSpell> subclassSpells, Set<String> alwaysPrepared, Extras extras) {
		List<InvalidField> errors = new ArrayList<>();
		if (spells.isEmpty()) {
			return errors;
		}
		boolean hasCantrips = table.map(row -> row.cantripsKnown() != null && row.cantripsKnown() > 0).orElse(false);
		int maxSpellLevel = table.map(SpellRules::maxSpellLevel).orElse(0);
		if (!hasCantrips && maxSpellLevel == 0) {
			errors.add(new InvalidField("spells", characterClass + " has no spells at level " + level));
			return errors;
		}
		Set<String> expandedList = new HashSet<>();
		if (!alwaysPreparesSubclassSpells(subclass)) {
			subclassSpells.forEach(granted -> expandedList.add(granted.spell().key()));
		}
		int secretsAllowed = magicalSecrets(characterClass, subclass, level);

		Set<String> seen = new HashSet<>();
		Set<Integer> arcanumLevels = new HashSet<>();
		int cantrips = 0;
		int levelled = 0;
		int prepared = 0;
		int fromOtherLists = 0;
		int anyListCantrips = 0;
		for (int i = 0; i < spells.size(); i++) {
			CharacterSpell spell = spells.get(i);
			String field = "spells[" + i + "].spell";
			if (!seen.add(spell.spell())) {
				errors.add(new InvalidField(field, "is repeated"));
				continue;
			}
			CatalogSpell data = catalog.get(spell.spell());
			if (data == null) {
				errors.add(new InvalidField(field, "is not an SRD spell"));
				continue;
			}
			if (alwaysPrepared.contains(data.key())) {
				errors.add(new InvalidField(field, "is always prepared by the subclass"));
				continue;
			}
			boolean inList = data.classes().contains(characterClass) || expandedList.contains(data.key());
			boolean bookRitual = !inList && extras.bookRituals().contains(data.key());
			if (data.level() == 0) {
				cantrips++;
				if (!hasCantrips) {
					errors.add(new InvalidField(field, characterClass + " has no cantrips"));
				}
				if (!inList && anyListCantrips < extras.anyListCantrips()) {
					anyListCantrips++; // Pact of the Tome
					continue;
				}
			} else if (extras.mysticArcanumLevels().contains(data.level())) {
				if (!arcanumLevels.add(data.level())) {
					errors.add(new InvalidField(field, "is a second Mystic Arcanum spell of level " + data.level()));
				}
			} else if (bookRitual) {
				int maxRitualLevel = bookRitualMaxLevel(level);
				if (data.level() > maxRitualLevel) {
					errors.add(new InvalidField(field, "is a Book of Ancient Secrets ritual above level " + maxRitualLevel));
				}
				continue; // any list, beyond the limits
			} else {
				levelled++;
				if (spell.prepared()) {
					prepared++;
				}
				if (data.level() > maxSpellLevel) {
					errors.add(new InvalidField(field,
							"is above the highest spell level available at level " + level + ": " + maxSpellLevel));
				}
			}
			if (!inList) {
				fromOtherLists++;
				if (fromOtherLists > secretsAllowed) {
					errors.add(new InvalidField(field, secretsAllowed == 0
							? "is not in the " + characterClass + " spell list"
							: "is not in the " + characterClass + " spell list and Magical Secrets allow "
									+ secretsAllowed + " spells from other lists"));
				}
			}
		}

		CatalogSpellcasting row = table.orElseThrow(); // present: the class has spells
		int maxCantrips = hasCantrips ? row.cantripsKnown() + extras.extraCantrips() : 0;
		if (hasCantrips && cantrips > maxCantrips) {
			errors.add(new InvalidField("spells", "allows at most " + maxCantrips + " cantrips at level " + level));
		}
		Integer maxKnown = maxKnown(row, subclass, level);
		if (maxKnown != null && levelled > maxKnown) {
			errors.add(new InvalidField("spells", "allows at most " + maxKnown + " known spells at level " + level));
		}
		if (preparesSpells(characterClass)) {
			int maxPrepared = maxPrepared(characterClass, level, spellcastingModifier);
			if (prepared > maxPrepared) {
				errors.add(new InvalidField("spells",
						"allows at most " + maxPrepared + " prepared spells at level " + level));
			}
		}
		return errors;
	}
}
