package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * The resources of the automated features a character has, with their maximum and recharge
 * (docs/domain.md, "Privilegi automatizzati"). Pure: the values per level come from the catalog,
 * the rules written only in the SRD texts are the constants below (docs/decisions.md).
 */
public final class ResourceRules {

	// ---------- rules written only in the SRD texts ----------

	/** Bard, Font of Inspiration: Bardic Inspiration comes back with a short rest from this level. */
	static final int FONT_OF_INSPIRATION_LEVEL = 5;
	/** Barbarian, Relentless Rage. */
	static final int RELENTLESS_RAGE_LEVEL = 11;
	/** Druid, Wild Shape: uses from 2nd level, no limit with Archdruid. */
	static final int WILD_SHAPE_LEVEL = 2;
	static final int WILD_SHAPE_USES = 2;
	static final int ARCHDRUID_LEVEL = 20;
	/** Druid of the Land, Natural Recovery. */
	static final int NATURAL_RECOVERY_LEVEL = 2;
	/** Monk of the Open Hand, Wholeness of Body. */
	static final int WHOLENESS_OF_BODY_LEVEL = 6;
	/** Paladin, Lay on Hands: a pool of 5 × paladin level hit points. */
	static final int LAY_ON_HANDS_PER_LEVEL = 5;
	/** Paladin, Channel Divinity: one use from 3rd level (Sacred Oath). */
	static final int PALADIN_CHANNEL_DIVINITY_LEVEL = 3;
	static final int PALADIN_CHANNEL_DIVINITY_USES = 1;
	/** Paladin, Cleansing Touch. */
	static final int CLEANSING_TOUCH_LEVEL = 14;
	/** Rogue, Stroke of Luck; Devotion, Holy Nimbus; warlock, Eldritch Master. */
	static final int CAPSTONE_LEVEL = 20;
	/** Fiend: Dark One's Own Luck and Hurl Through Hell. */
	static final int DARK_ONES_OWN_LUCK_LEVEL = 6;
	static final int HURL_THROUGH_HELL_LEVEL = 14;
	/** School of Evocation, Overchannel. */
	static final int OVERCHANNEL_LEVEL = 14;
	/** Tiefling, Infernal Legacy: Hellish Rebuke from 3rd level, Darkness from 5th. */
	static final int HELLISH_REBUKE_LEVEL = 3;
	static final int DARKNESS_LEVEL = 5;

	/** Feature of the eldritch invocations and prefix of its options (catalog keys). */
	static final String INVOCATIONS = "eldritch-invocations";
	private static final String INVOCATION_PREFIX = "eldritch-invocation-";

	/** Invocations that cast their spell once per long rest with a pact slot: one use each. */
	private static final Map<String, String> ONCE_PER_LONG_REST_INVOCATIONS = invocations(
			"bewitching-whispers", "Bewitching Whispers",
			"dreadful-word", "Dreadful Word",
			"minions-of-chaos", "Minions of Chaos",
			"mire-the-mind", "Mire the Mind",
			"sculptor-of-flesh", "Sculptor of Flesh",
			"sign-of-ill-omen", "Sign of Ill Omen",
			"thief-of-five-fates", "Thief of Five Fates");

	private static final Map<Integer, ClassLevelValue> MYSTIC_ARCANUM = Map.of(
			6, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_6, 7, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_7,
			8, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_8, 9, ClassLevelValue.MYSTIC_ARCANUM_LEVEL_9);

	private ResourceRules() {
	}

	/**
	 * What the resources depend on.
	 *
	 * @param subclass null without subclass; CUSTOM has no SRD resources
	 * @param values   the class table at the character level, with the subclass values
	 */
	public record Owner(CharacterClass characterClass, Subclass subclass, int level, Race race,
			ToIntFunction<AbilityKey> modifier, Set<FeatureChoice> featureChoices, CatalogLevelValues values) {
	}

	/**
	 * The resources of the character: class and subclass first, then race. A resource without limit
	 * at this level (Rage at 20th, Wild Shape with Archdruid) is left out: it is not spent.
	 */
	public static List<ResourceDefinition> resources(Owner owner) {
		List<ResourceDefinition> result = new ArrayList<>();
		int level = owner.level();
		Subclass subclass = owner.subclass();
		switch (owner.characterClass()) {
			case BARBARIAN -> {
				fromTable(result, "RAGE", "Rage", owner.values().classValue(ClassLevelValue.RAGE_COUNT), Recharge.LONG_REST);
				if (level >= RELENTLESS_RAGE_LEVEL) {
					result.add(new ResourceDefinition("RELENTLESS_RAGE", "Relentless Rage", null, Recharge.SHORT_REST));
				}
			}
			case BARD -> result.add(new ResourceDefinition("BARDIC_INSPIRATION", "Bardic Inspiration",
					Math.max(1, owner.modifier().applyAsInt(AbilityKey.CHA)),
					level >= FONT_OF_INSPIRATION_LEVEL ? Recharge.SHORT_REST : Recharge.LONG_REST));
			case CLERIC -> fromTable(result, "CHANNEL_DIVINITY", "Channel Divinity",
					owner.values().classValue(ClassLevelValue.CHANNEL_DIVINITY_CHARGES), Recharge.SHORT_REST);
			case DRUID -> {
				if (level >= WILD_SHAPE_LEVEL && level < ARCHDRUID_LEVEL) {
					result.add(new ResourceDefinition("WILD_SHAPE", "Wild Shape", WILD_SHAPE_USES, Recharge.SHORT_REST));
				}
				if (subclass == Subclass.LAND && level >= NATURAL_RECOVERY_LEVEL) {
					result.add(new ResourceDefinition("NATURAL_RECOVERY", "Natural Recovery", 1, Recharge.LONG_REST));
				}
			}
			case FIGHTER -> {
				result.add(new ResourceDefinition("SECOND_WIND", "Second Wind", 1, Recharge.SHORT_REST));
				fromTable(result, "ACTION_SURGE", "Action Surge",
						owner.values().classValue(ClassLevelValue.ACTION_SURGES), Recharge.SHORT_REST);
				fromTable(result, "INDOMITABLE", "Indomitable",
						owner.values().classValue(ClassLevelValue.INDOMITABLE_USES), Recharge.LONG_REST);
			}
			case MONK -> {
				fromTable(result, "KI", "Ki", owner.values().classValue(ClassLevelValue.KI_POINTS), Recharge.SHORT_REST);
				if (subclass == Subclass.OPEN_HAND && level >= WHOLENESS_OF_BODY_LEVEL) {
					result.add(new ResourceDefinition("WHOLENESS_OF_BODY", "Wholeness of Body", 1, Recharge.LONG_REST));
				}
			}
			case PALADIN -> paladin(result, owner);
			case RANGER -> {
				// no resources: Primeval Awareness spends spell slots
			}
			case ROGUE -> {
				if (level >= CAPSTONE_LEVEL) {
					result.add(new ResourceDefinition("STROKE_OF_LUCK", "Stroke of Luck", 1, Recharge.SHORT_REST));
				}
			}
			case SORCERER -> fromTable(result, "SORCERY_POINTS", "Sorcery Points",
					owner.values().classValue(ClassLevelValue.SORCERY_POINTS), Recharge.LONG_REST);
			case WARLOCK -> warlock(result, owner);
			case WIZARD -> {
				result.add(new ResourceDefinition("ARCANE_RECOVERY", "Arcane Recovery", 1, Recharge.LONG_REST));
				if (subclass == Subclass.EVOCATION && level >= OVERCHANNEL_LEVEL) {
					result.add(new ResourceDefinition("OVERCHANNEL", "Overchannel", null, Recharge.LONG_REST));
				}
			}
		}
		race(result, owner.race(), level);
		return List.copyOf(result);
	}

	/**
	 * The uses spent that are still valid: those of resources the character no longer has go away,
	 * those above the new maximum go back to it (counters have none). Zeros are left out.
	 */
	public static Map<String, Integer> clampUses(Map<String, Integer> used, List<ResourceDefinition> resources) {
		Map<String, Integer> result = new HashMap<>();
		for (ResourceDefinition resource : resources) {
			int value = used.getOrDefault(resource.key(), 0);
			if (!resource.isCounter()) {
				value = Math.min(value, resource.max());
			}
			if (value > 0) {
				result.put(resource.key(), value);
			}
		}
		return result;
	}

	// ---------- helpers ----------

	private static void paladin(List<ResourceDefinition> result, Owner owner) {
		int level = owner.level();
		int charisma = owner.modifier().applyAsInt(AbilityKey.CHA);
		result.add(new ResourceDefinition("DIVINE_SENSE", "Divine Sense", Math.max(0, 1 + charisma), Recharge.LONG_REST));
		result.add(new ResourceDefinition("LAY_ON_HANDS", "Lay on Hands", LAY_ON_HANDS_PER_LEVEL * level,
				Recharge.LONG_REST));
		if (level >= PALADIN_CHANNEL_DIVINITY_LEVEL) {
			result.add(new ResourceDefinition("CHANNEL_DIVINITY", "Channel Divinity", PALADIN_CHANNEL_DIVINITY_USES,
					Recharge.SHORT_REST));
		}
		if (level >= CLEANSING_TOUCH_LEVEL) {
			result.add(new ResourceDefinition("CLEANSING_TOUCH", "Cleansing Touch", Math.max(1, charisma),
					Recharge.LONG_REST));
		}
		if (owner.subclass() == Subclass.DEVOTION && level >= CAPSTONE_LEVEL) {
			result.add(new ResourceDefinition("HOLY_NIMBUS", "Holy Nimbus", 1, Recharge.LONG_REST));
		}
	}

	private static void warlock(List<ResourceDefinition> result, Owner owner) {
		int level = owner.level();
		boolean fiend = owner.subclass() == Subclass.FIEND;
		if (fiend && level >= DARK_ONES_OWN_LUCK_LEVEL) {
			result.add(new ResourceDefinition("DARK_ONES_OWN_LUCK", "Dark One's Own Luck", 1, Recharge.SHORT_REST));
		}
		for (int spellLevel = 6; spellLevel <= 9; spellLevel++) {
			fromTable(result, "MYSTIC_ARCANUM_" + spellLevel, "Mystic Arcanum (" + ordinal(spellLevel) + " level)",
					owner.values().classValue(MYSTIC_ARCANUM.get(spellLevel)), Recharge.LONG_REST);
		}
		if (fiend && level >= HURL_THROUGH_HELL_LEVEL) {
			result.add(new ResourceDefinition("HURL_THROUGH_HELL", "Hurl Through Hell", 1, Recharge.LONG_REST));
		}
		if (level >= CAPSTONE_LEVEL) {
			result.add(new ResourceDefinition("ELDRITCH_MASTER", "Eldritch Master", 1, Recharge.LONG_REST));
		}
		owner.featureChoices().stream()
				.filter(choice -> choice.feature().equals(INVOCATIONS))
				.map(choice -> choice.option().substring(INVOCATION_PREFIX.length()))
				.filter(ONCE_PER_LONG_REST_INVOCATIONS::containsKey)
				.sorted()
				.forEach(invocation -> result.add(new ResourceDefinition(invocationKey(invocation),
						ONCE_PER_LONG_REST_INVOCATIONS.get(invocation), 1, Recharge.LONG_REST)));
	}

	private static void race(List<ResourceDefinition> result, Race race, int level) {
		switch (race) {
			case DRAGONBORN -> result.add(new ResourceDefinition("BREATH_WEAPON", "Breath Weapon", 1, Recharge.SHORT_REST));
			case HALF_ORC -> result.add(new ResourceDefinition("RELENTLESS_ENDURANCE", "Relentless Endurance", 1,
					Recharge.LONG_REST));
			case TIEFLING -> {
				if (level >= HELLISH_REBUKE_LEVEL) {
					result.add(new ResourceDefinition("INFERNAL_LEGACY_HELLISH_REBUKE", "Infernal Legacy (Hellish Rebuke)",
							1, Recharge.LONG_REST));
				}
				if (level >= DARKNESS_LEVEL) {
					result.add(new ResourceDefinition("INFERNAL_LEGACY_DARKNESS", "Infernal Legacy (Darkness)", 1,
							Recharge.LONG_REST));
				}
			}
			default -> {
				// no resources
			}
		}
	}

	/** A value of the class table: none before the feature (0), none without limit (empty). */
	private static void fromTable(List<ResourceDefinition> result, String key, String name, OptionalInt max,
			Recharge recharge) {
		if (max.isPresent() && max.getAsInt() > 0) {
			result.add(new ResourceDefinition(key, name, max.getAsInt(), recharge));
		}
	}

	/** {@code bewitching-whispers} → {@code BEWITCHING_WHISPERS}. */
	static String invocationKey(String invocation) {
		return invocation.toUpperCase(Locale.ROOT).replace('-', '_');
	}

	private static String ordinal(int level) {
		return level + "th";
	}

	private static Map<String, String> invocations(String... keysAndNames) {
		Map<String, String> result = new LinkedHashMap<>();
		for (int i = 0; i < keysAndNames.length; i += 2) {
			result.put(keysAndNames[i], keysAndNames[i + 1]);
		}
		return Map.copyOf(result);
	}
}
