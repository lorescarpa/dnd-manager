package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.character.SpellSlotRules.PactSlots;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.CatalogSpellDetails;
import it.lorenzoscarpa.dnd.srd.CatalogSpellDice;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * Casting a spell (docs/domain.md, "Incantesimi"): whether the character can cast it with the
 * chosen method, what it spends and the dice to roll. Pure, as {@link CombatRules}: the checks on
 * the request alone give field errors (400), those on the state of the character throw
 * {@link RuleViolationException} (422).
 */
final class SpellCastRules {

	/** The warlock invocation that allows casting rituals. */
	static final String BOOK_OF_ANCIENT_SECRETS = "eldritch-invocation-book-of-ancient-secrets";
	/** Mystic Arcanum: spells of level 6 to 9. */
	static final int MYSTIC_ARCANUM_MIN_LEVEL = 6;

	private SpellCastRules() {
	}

	/**
	 * What the character has, as saved.
	 *
	 * @param spells         the spells of the character by key, saved and always prepared, with
	 *                       {@code prepared} (true for the always prepared ones)
	 * @param chosenOptions  the options of the feature choices
	 * @param maxSlots       9 values, see {@link SpellSlotRules#maxSlots}
	 */
	record Caster(CharacterClass characterClass, int level, VitalState state, Set<Condition> conditions,
			Map<String, Boolean> spells, Set<String> chosenOptions, List<Integer> maxSlots, List<Integer> slotsUsed,
			Optional<PactSlots> pactSlots, int pactSlotsUsed) {
	}

	/** The cast level and the slots after the cast. */
	record Cast(int castLevel, List<Integer> slotsUsed, int pactSlotsUsed) {
	}

	/** count × die + bonus; die null with count 0. */
	record Dice(int count, Die die, int bonus) {
	}

	/** @param damageType null if the caster chooses it */
	record Damage(Dice roll, DamageType damageType) {
	}

	/** The values to roll damage or healing; attack and save fields are null when not needed. */
	record Effect(int castLevel, AttackKind attack, Integer attackBonus, AbilityKey saveAbility, Integer saveDc,
			List<Damage> damage, Dice healing) {
	}

	/** As below, without the feature. */
	static List<InvalidField> checkRequest(CastMethod method, Integer slotLevel) {
		return checkRequest(method, slotLevel, null);
	}

	/** {@code slotLevel} only with SLOT, {@code feature} only with FEATURE. */
	static List<InvalidField> checkRequest(CastMethod method, Integer slotLevel, String feature) {
		List<InvalidField> errors = new ArrayList<>();
		if (method == CastMethod.SLOT && slotLevel == null) {
			errors.add(new InvalidField("slotLevel", "is required with SLOT"));
		}
		if (method != CastMethod.SLOT && slotLevel != null) {
			errors.add(new InvalidField("slotLevel", "must be absent with " + method));
		}
		if (method == CastMethod.FEATURE && feature == null) {
			errors.add(new InvalidField("feature", "is required with FEATURE"));
		}
		if (method != CastMethod.FEATURE && feature != null) {
			errors.add(new InvalidField("feature", "must be absent with " + method));
		}
		return errors;
	}

	/** Not dead, above 0 HP and without the unconscious condition (422). */
	static void requireConscious(VitalState state, Set<Condition> conditions) {
		if (state.dead()) {
			throw new RuleViolationException("A dead character cannot cast spells");
		}
		if (state.currentHp() == 0 || conditions.contains(Condition.UNCONSCIOUS)) {
			throw new RuleViolationException("An unconscious character cannot cast spells");
		}
	}

	/**
	 * Checks that the character can cast one of its spells this way and spends the slot. Call it
	 * only with a request that passed {@link #checkRequest}. FEATURE is {@link FeatureSpellRules};
	 * the use of MYSTIC_ARCANUM is spent by {@link FeatureSpellRules#spendMysticArcanum}.
	 */
	static Cast cast(Caster caster, CatalogSpellDetails details, CastMethod method, Integer slotLevel) {
		requireConscious(caster.state(), caster.conditions());
		CatalogSpell spell = details.spell();
		Boolean prepared = caster.spells().get(spell.key());
		if (prepared == null) {
			throw new RuleViolationException(spell.key() + " is not among the spells of the character");
		}
		if (spell.level() == 0 && method != CastMethod.CANTRIP) {
			throw new RuleViolationException(spell.key() + " is a cantrip: cast it with CANTRIP");
		}
		if (spell.level() > 0 && method == CastMethod.CANTRIP) {
			throw new RuleViolationException(
					spell.key() + " is a level " + spell.level() + " spell: CANTRIP is only for cantrips");
		}
		if (caster.characterClass() == CharacterClass.WARLOCK
				&& (method == CastMethod.SLOT || method == CastMethod.PACT_SLOT)) {
			checkWarlockSlot(caster, details);
		}
		return switch (method) {
			case CANTRIP -> new Cast(caster.level(), caster.slotsUsed(), caster.pactSlotsUsed());
			case MYSTIC_ARCANUM -> {
				if (spell.level() < MYSTIC_ARCANUM_MIN_LEVEL) {
					throw new RuleViolationException(spell.key() + " is a level " + spell.level()
							+ " spell: MYSTIC_ARCANUM is only for spells of level 6 to 9");
				}
				yield new Cast(spell.level(), caster.slotsUsed(), caster.pactSlotsUsed());
			}
			case RITUAL -> {
				checkRitual(caster, details, prepared);
				yield new Cast(spell.level(), caster.slotsUsed(), caster.pactSlotsUsed());
			}
			case SLOT -> {
				checkPrepared(caster, spell, prepared);
				yield castWithSlot(caster, spell, slotLevel);
			}
			case PACT_SLOT -> {
				checkPrepared(caster, spell, prepared);
				yield castWithPactSlot(caster, spell);
			}
			case FEATURE -> throw new IllegalArgumentException("FEATURE is cast with FeatureSpellRules");
		};
	}

	/**
	 * Dice for each damage entry and for the healing: the row with the highest level not above the
	 * cast level (SLOT scaling) or the character level (CHARACTER scaling, cantrips).
	 */
	static Effect effect(CatalogSpellDetails details, int castLevel, int characterLevel, int spellcastingModifier,
			int spellAttackBonus, int spellSaveDc) {
		List<Damage> damage = entries(details.dice(), CatalogSpellDice.Effect.DAMAGE, castLevel, characterLevel)
				.stream()
				.map(row -> new Damage(dice(row, spellcastingModifier), row.damageType()))
				.toList();
		Dice healing = entries(details.dice(), CatalogSpellDice.Effect.HEALING, castLevel, characterLevel)
				.stream()
				.findFirst()
				.map(row -> dice(row, spellcastingModifier))
				.orElse(null);
		boolean attack = details.attackKind() != null;
		boolean save = details.saveAbility() != null;
		return new Effect(castLevel, details.attackKind(), attack ? spellAttackBonus : null, details.saveAbility(),
				save ? spellSaveDc : null, damage, healing);
	}

	// ---------- helpers ----------

	/**
	 * A warlock casts its spells of 6th level and up only with Mystic Arcanum, the rituals of Book of
	 * Ancient Secrets (outside its list) only as rituals (docs/decisions.md).
	 */
	private static void checkWarlockSlot(Caster caster, CatalogSpellDetails details) {
		CatalogSpell spell = details.spell();
		if (spell.level() >= MYSTIC_ARCANUM_MIN_LEVEL) {
			throw new RuleViolationException(spell.key() + " is a level " + spell.level()
					+ " spell: a warlock casts it with MYSTIC_ARCANUM");
		}
		if (details.ritual() && !spell.classes().contains(CharacterClass.WARLOCK)
				&& caster.chosenOptions().contains(BOOK_OF_ANCIENT_SECRETS)) {
			throw new RuleViolationException(spell.key() + " is a Book of Ancient Secrets ritual: cast it with RITUAL");
		}
	}

	/**
	 * SRD Ritual Casting: the wizard from the spellbook, even unprepared; cleric and druid if
	 * prepared; the bard if known; the warlock only with Book of Ancient Secrets. The others cannot.
	 */
	private static void checkRitual(Caster caster, CatalogSpellDetails details, boolean prepared) {
		String key = details.spell().key();
		if (!details.ritual()) {
			throw new RuleViolationException(key + " is not a ritual");
		}
		CharacterClass characterClass = caster.characterClass();
		switch (characterClass) {
			case WIZARD, BARD -> {
				// in the spellbook, or known: already checked
			}
			case CLERIC, DRUID -> checkPrepared(caster, details.spell(), prepared);
			case WARLOCK -> {
				if (!caster.chosenOptions().contains(BOOK_OF_ANCIENT_SECRETS)) {
					throw new RuleViolationException(
							"WARLOCK can cast rituals only with the invocation Book of Ancient Secrets");
				}
			}
			default -> throw new RuleViolationException(characterClass + " cannot cast spells as rituals");
		}
	}

	private static void checkPrepared(Caster caster, CatalogSpell spell, boolean prepared) {
		if (SpellRules.preparesSpells(caster.characterClass()) && !prepared) {
			throw new RuleViolationException(spell.key() + " is not prepared");
		}
	}

	private static Cast castWithSlot(Caster caster, CatalogSpell spell, int slotLevel) {
		if (slotLevel < spell.level()) {
			throw new RuleViolationException(spell.key() + " is a level " + spell.level()
					+ " spell: it needs a slot of level " + spell.level() + " or higher");
		}
		int max = caster.maxSlots().get(slotLevel - 1);
		int used = caster.slotsUsed().get(slotLevel - 1);
		if (max == 0) {
			throw new RuleViolationException("The character has no level " + slotLevel + " spell slots");
		}
		if (used >= max) {
			throw new RuleViolationException(
					"No level " + slotLevel + " spell slots left: " + used + " of " + max + " used");
		}
		return new Cast(slotLevel, SpellSlotRules.spend(caster.slotsUsed(), slotLevel), caster.pactSlotsUsed());
	}

	private static Cast castWithPactSlot(Caster caster, CatalogSpell spell) {
		PactSlots pact = caster.pactSlots()
				.orElseThrow(() -> new RuleViolationException("The character has no pact slots"));
		if (spell.level() > pact.level()) {
			throw new RuleViolationException(
					spell.key() + " is a level " + spell.level() + " spell, above the pact slot level " + pact.level());
		}
		if (caster.pactSlotsUsed() >= pact.max()) {
			throw new RuleViolationException(
					"No pact slots left: " + caster.pactSlotsUsed() + " of " + pact.max() + " used");
		}
		return new Cast(pact.level(), caster.slotsUsed(), caster.pactSlotsUsed() + 1);
	}

	/** One row per position (damage type), in position order. */
	private static List<CatalogSpellDice> entries(List<CatalogSpellDice> dice, CatalogSpellDice.Effect effect,
			int castLevel, int characterLevel) {
		Map<Integer, CatalogSpellDice> byPosition = new TreeMap<>();
		for (CatalogSpellDice row : dice) {
			int reached = row.scaling() == CatalogSpellDice.Scaling.CHARACTER ? characterLevel : castLevel;
			if (row.effect() == effect && row.level() <= reached) {
				byPosition.merge(row.position(), row, (a, b) -> a.level() >= b.level() ? a : b);
			}
		}
		return List.copyOf(byPosition.values());
	}

	private static Dice dice(CatalogSpellDice row, int spellcastingModifier) {
		return new Dice(row.diceCount(), row.die(), row.bonus() + (row.addsModifier() ? spellcastingModifier : 0));
	}
}
