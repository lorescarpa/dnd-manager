package it.lorenzoscarpa.dnd.srd;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Keys of the values per level of the class tables (table {@code srd_class_level_values}). The
 * database key is the constant name in lower case (e.g. {@code rage_count}); SrdFeatureDataTest
 * checks that the two lists match.
 */
public enum ClassLevelValue {
	// barbarian
	RAGE_COUNT, RAGE_DAMAGE_BONUS, BRUTAL_CRITICAL_DICE,
	// bard (Lore: additional magical secrets)
	BARDIC_INSPIRATION_DIE, SONG_OF_REST_DIE, MAGICAL_SECRETS_MAX_5, MAGICAL_SECRETS_MAX_7, MAGICAL_SECRETS_MAX_9,
	ADDITIONAL_MAGICAL_SECRETS_MAX_LVL,
	// cleric
	CHANNEL_DIVINITY_CHARGES,
	// fighter
	ACTION_SURGES, INDOMITABLE_USES, EXTRA_ATTACKS,
	// monk
	MARTIAL_ARTS_DIE, KI_POINTS, UNARMORED_MOVEMENT,
	// paladin (Devotion: range of Aura of Devotion)
	AURA_RANGE,
	// ranger
	FAVORED_ENEMIES, FAVORED_TERRAIN,
	// rogue
	SNEAK_ATTACK_DICE,
	// sorcerer
	SORCERY_POINTS, METAMAGIC_KNOWN, CREATING_SPELL_SLOT_COST_1, CREATING_SPELL_SLOT_COST_2,
	CREATING_SPELL_SLOT_COST_3, CREATING_SPELL_SLOT_COST_4, CREATING_SPELL_SLOT_COST_5,
	// warlock
	INVOCATIONS_KNOWN, MYSTIC_ARCANUM_LEVEL_6, MYSTIC_ARCANUM_LEVEL_7, MYSTIC_ARCANUM_LEVEL_8,
	MYSTIC_ARCANUM_LEVEL_9,
	// wizard
	ARCANE_RECOVERY_LEVELS;

	private static final Map<String, ClassLevelValue> BY_KEY = Arrays.stream(values())
			.collect(Collectors.toMap(ClassLevelValue::key, Function.identity()));

	/** The key in the database. */
	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** @throws IllegalArgumentException for a key without a constant */
	public static ClassLevelValue fromKey(String key) {
		ClassLevelValue value = BY_KEY.get(key);
		if (value == null) {
			throw new IllegalArgumentException("Unknown class level value " + key);
		}
		return value;
	}
}
