package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.character.SpellSlotRules.PactSlots;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The spells granted by the features (docs/domain.md, "Incantesimi dei privilegi"), cast with the
 * method FEATURE, and the uses of Mystic Arcanum. The SRD data give the granted spells only in the
 * text of the features, so they are named constants here (docs/decisions.md). Pure: it reads the
 * state and returns what the cast spends.
 */
final class FeatureSpellRules {

	static final String INFERNAL_LEGACY = "infernal-legacy";
	static final String HIGH_ELF_CANTRIP = "high-elf-cantrip";
	/** Infernal Legacy: Hellish Rebuke from 3rd level, cast as a 2nd level spell; Darkness from 5th. */
	static final int HELLISH_REBUKE_LEVEL = 3;
	static final int HELLISH_REBUKE_CAST_LEVEL = 2;
	static final int DARKNESS_LEVEL = 5;

	private static final String INVOCATION_PREFIX = "eldritch-invocation-";

	/** Invocations that cast their spell at will, without spending anything. */
	private static final Map<String, String> AT_WILL_INVOCATIONS = Map.ofEntries(
			Map.entry("armor-of-shadows", "mage-armor"),
			Map.entry("ascendant-step", "levitate"),
			Map.entry("beast-speech", "speak-with-animals"),
			Map.entry("chains-of-carceri", "hold-monster"),
			Map.entry("eldritch-sight", "detect-magic"),
			Map.entry("fiendish-vigor", "false-life"),
			Map.entry("mask-of-many-faces", "disguise-self"),
			Map.entry("master-of-myriad-forms", "alter-self"),
			Map.entry("misty-visions", "silent-image"),
			Map.entry("otherworldly-leap", "jump"),
			Map.entry("visions-of-distant-realms", "arcane-eye"),
			Map.entry("whispers-of-the-grave", "speak-with-dead"));

	/** Invocations that cast their spell once per long rest, with a pact slot (ResourceRules). */
	private static final Map<String, String> ONCE_PER_LONG_REST_INVOCATIONS = Map.of(
			"bewitching-whispers", "compulsion",
			"dreadful-word", "confusion",
			"minions-of-chaos", "conjure-elemental",
			"mire-the-mind", "slow",
			"sculptor-of-flesh", "polymorph",
			"sign-of-ill-omen", "bestow-curse",
			"thief-of-five-fates", "bane");

	private FeatureSpellRules() {
	}

	/**
	 * What the character has, as saved.
	 *
	 * @param featureIds the features of the character ({@link FeatureRules#ids})
	 * @param resources  the resources the character has
	 */
	record Caster(int level, Set<String> featureIds, Set<FeatureChoice> featureChoices,
			List<ResourceDefinition> resources, Map<String, Integer> resourceUses, Optional<PactSlots> pactSlots,
			int pactSlotsUsed) {
	}

	/**
	 * The cast of a granted spell.
	 *
	 * @param ability      the ability of the spell attack and save DC
	 * @param resourceUses the new uses of the resource spent; empty if none
	 */
	record Cast(int castLevel, AbilityKey ability, Map<String, Integer> resourceUses, int pactSlotsUsed) {
	}

	/** Every spell granted by an invocation, by invocation key (the option of the choice). */
	static Map<String, String> invocationSpells() {
		Map<String, String> result = new HashMap<>();
		AT_WILL_INVOCATIONS.forEach((invocation, spell) -> result.put(INVOCATION_PREFIX + invocation, spell));
		ONCE_PER_LONG_REST_INVOCATIONS.forEach((invocation, spell) -> result.put(INVOCATION_PREFIX + invocation, spell));
		return Map.copyOf(result);
	}

	/**
	 * Casting the spell granted by the feature: 422 if the character does not have the feature, if
	 * the feature does not grant the spell (at this level) or if the use or the pact slot is spent.
	 * Cantrips are cast at the character level, as with CANTRIP.
	 */
	static Cast cast(String feature, CatalogSpell spell, Caster caster) {
		if (!caster.featureIds().contains(feature)) {
			throw new RuleViolationException("The character has no " + feature);
		}
		String key = spell.key();
		int atWill = spell.level() == 0 ? caster.level() : spell.level();
		if (feature.equals(HIGH_ELF_CANTRIP)) {
			if (!caster.featureChoices().contains(new FeatureChoice(HIGH_ELF_CANTRIP, key))) {
				throw notGranted(feature, key);
			}
			return new Cast(atWill, AbilityKey.INT, Map.of(), caster.pactSlotsUsed());
		}
		if (feature.equals(INFERNAL_LEGACY)) {
			return switch (key) {
				case "thaumaturgy" -> new Cast(atWill, AbilityKey.CHA, Map.of(), caster.pactSlotsUsed());
				case "hellish-rebuke" -> infernalLegacy(caster, feature, key, HELLISH_REBUKE_LEVEL,
						HELLISH_REBUKE_CAST_LEVEL, "INFERNAL_LEGACY_HELLISH_REBUKE");
				case "darkness" -> infernalLegacy(caster, feature, key, DARKNESS_LEVEL, spell.level(),
						"INFERNAL_LEGACY_DARKNESS");
				default -> throw notGranted(feature, key);
			};
		}
		if (feature.startsWith(INVOCATION_PREFIX)) {
			String invocation = feature.substring(INVOCATION_PREFIX.length());
			if (key.equals(AT_WILL_INVOCATIONS.get(invocation))) {
				return new Cast(atWill, AbilityKey.CHA, Map.of(), caster.pactSlotsUsed());
			}
			if (key.equals(ONCE_PER_LONG_REST_INVOCATIONS.get(invocation))) {
				Map<String, Integer> uses = spend(ResourceRules.invocationKey(invocation), caster);
				PactSlots pact = caster.pactSlots()
						.orElseThrow(() -> new RuleViolationException("The character has no pact slots"));
				if (caster.pactSlotsUsed() >= pact.max()) {
					throw new RuleViolationException(
							"No pact slots left: " + caster.pactSlotsUsed() + " of " + pact.max() + " used");
				}
				return new Cast(pact.level(), AbilityKey.CHA, uses, caster.pactSlotsUsed() + 1);
			}
		}
		throw notGranted(feature, key);
	}

	/**
	 * Mystic Arcanum: the new uses of the resource of the spell level; 422 without it or if spent.
	 */
	static Map<String, Integer> spendMysticArcanum(int spellLevel, List<ResourceDefinition> resources,
			Map<String, Integer> resourceUses) {
		String key = "MYSTIC_ARCANUM_" + spellLevel;
		if (resources.stream().noneMatch(resource -> resource.key().equals(key))) {
			throw new RuleViolationException("The character has no Mystic Arcanum of level " + spellLevel);
		}
		return spend(key, resources, resourceUses);
	}

	private static Cast infernalLegacy(Caster caster, String feature, String key, int fromLevel, int castLevel,
			String resource) {
		if (caster.level() < fromLevel) {
			throw new RuleViolationException(
					feature + " grants " + key + " from level " + fromLevel + ": the character is level " + caster.level());
		}
		return new Cast(castLevel, AbilityKey.CHA, spend(resource, caster), caster.pactSlotsUsed());
	}

	private static Map<String, Integer> spend(String key, Caster caster) {
		return spend(key, caster.resources(), caster.resourceUses());
	}

	private static Map<String, Integer> spend(String key, List<ResourceDefinition> resources,
			Map<String, Integer> resourceUses) {
		ResourceDefinition resource = resources.stream()
				.filter(candidate -> candidate.key().equals(key))
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("The feature has no resource " + key));
		int used = resourceUses.getOrDefault(key, 0);
		if (resource.max() != null && used >= resource.max()) {
			throw new RuleViolationException("No %s left: %d of %d used".formatted(key, used, resource.max()));
		}
		return Map.of(key, used + 1);
	}

	private static RuleViolationException notGranted(String feature, String spell) {
		return new RuleViolationException(feature + " does not grant " + spell);
	}
}
