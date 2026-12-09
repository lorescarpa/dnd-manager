package it.lorenzoscarpa.dnd.character;

import static it.lorenzoscarpa.dnd.character.ActionCost.ACTION;
import static it.lorenzoscarpa.dnd.character.ActionCost.BONUS_ACTION;
import static it.lorenzoscarpa.dnd.character.ActionCost.FREE;
import static it.lorenzoscarpa.dnd.character.ActionCost.PASSIVE;
import static it.lorenzoscarpa.dnd.character.ActionCost.REACTION;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The feature tables of docs/domain.md ("Privilegi automatizzati"), one definition per row, for the
 * classes and the races. Pure data: {@link FeatureRules} decides from the catalog which ones the
 * character has. FeatureDefinitionsCatalogTest checks them against the SRD data: every key exists,
 * and every SRD feature is defined, a container of options or excluded.
 */
final class FeatureDefinitions {

	/**
	 * Features whose options are features: the sheet hides them and shows the chosen options
	 * (featureChoices). Containers of plain values (favored enemies, terrains) are features.
	 */
	static final Set<String> CONTAINERS = Set.of(
			"fighter-fighting-style", "additional-fighting-style", "paladin-fighting-style", "ranger-fighting-style",
			"dragon-ancestor", "metamagic-1", "metamagic-2", "metamagic-3", ResourceRules.INVOCATIONS, "pact-boon",
			"hunters-prey", "defensive-tactics", "multiattack", "superior-hunters-defense");

	/**
	 * SRD features already handled elsewhere in the sheet, so not in the tables (docs/domain.md,
	 * "Regole comuni"): ability score improvements, subclass choice and its "… feature" placeholders,
	 * spells, expertise. Circle of the Land and its terrains choose the circle spells.
	 */
	static final Set<String> EXCLUDED = Set.of(
			"primal-path", "bard-college", "divine-domain", "druid-circle", "martial-archetype", "monastic-tradition",
			"sacred-oath", "ranger-archetype", "roguish-archetype", "sorcerous-origin", "otherworldly-patron",
			"arcane-tradition",
			"additional-magical-secrets", "bonus-cantrip", "oath-spells", "pact-magic", "circle-of-the-land");

	/** The excluded keys that come in numbered series (e.g. {@code bard-ability-score-improvement-3}). */
	static final List<Pattern> EXCLUDED_PATTERNS = List.of(
			Pattern.compile("[a-z]+-ability-score-improvement-\\d"),
			Pattern.compile("[a-z-]+-improvement-\\d"),
			Pattern.compile("spellcasting-[a-z]+"),
			Pattern.compile("(bard|rogue)-expertise-\\d"),
			Pattern.compile("magical-secrets-\\d"),
			Pattern.compile("domain-spells-\\d"),
			Pattern.compile("circle-spells-\\d"),
			Pattern.compile("circle-of-the-land-[a-z]+"));

	/** Effect keys (activeEffects) started by the features. */
	static final String RAGE = "RAGE";
	static final String FRENZY = "FRENZY";
	static final String WILD_SHAPE = "WILD_SHAPE";
	static final String EMPTY_BODY = "EMPTY_BODY";
	static final String SACRED_WEAPON = "SACRED_WEAPON";
	static final String ELEMENTAL_AFFINITY = "ELEMENTAL_AFFINITY";

	/** Metamagic: sorcery points of each option; Twinned costs the spell level, at least 1. */
	static final Map<String, Integer> METAMAGIC_COSTS = Map.of(
			"metamagic-careful-spell", 1, "metamagic-distant-spell", 1, "metamagic-empowered-spell", 1,
			"metamagic-extended-spell", 1, "metamagic-subtle-spell", 1, "metamagic-quickened-spell", 2,
			"metamagic-heightened-spell", 3, "metamagic-twinned-spell", 1);

	/** Flexible Casting: the cheapest slot to create (1st level) costs 2 sorcery points. */
	static final int CHEAPEST_SLOT_COST = 2;

	private static final Map<String, FeatureDefinition> DEFINITIONS = build();

	private FeatureDefinitions() {
	}

	static Optional<FeatureDefinition> find(String key) {
		return Optional.ofNullable(DEFINITIONS.get(key));
	}

	static Set<String> keys() {
		return DEFINITIONS.keySet();
	}

	static boolean isExcluded(String key) {
		return EXCLUDED.contains(key) || EXCLUDED_PATTERNS.stream().anyMatch(p -> p.matcher(key).matches());
	}

	// ---------- the tables ----------

	private static Map<String, FeatureDefinition> build() {
		Map<String, FeatureDefinition> map = new LinkedHashMap<>();
		barbarian(map);
		bard(map);
		cleric(map);
		druid(map);
		fighter(map);
		rogue(map);
		wizard(map);
		monk(map);
		paladin(map);
		ranger(map);
		sorcerer(map);
		warlock(map);
		races(map);
		return Map.copyOf(map);
	}

	private static void barbarian(Map<String, FeatureDefinition> map) {
		add(map, effect("rage", BONUS_ACTION, "RAGE", 1).blockedBy(RAGE));
		add(map, descriptive("barbarian-unarmored-defense", PASSIVE));
		add(map, descriptive("reckless-attack", FREE));
		add(map, descriptive("danger-sense", PASSIVE));
		add(map, effect("frenzy", null, "RAGE", 1).blockedBy(RAGE, FRENZY));
		add(map, passive("barbarian-extra-attack"));
		add(map, passive("fast-movement"));
		add(map, descriptive("mindless-rage", PASSIVE));
		add(map, descriptive("feral-instinct", PASSIVE));
		group(map, "brutal-critical", passive("brutal-critical-1-die"), passive("brutal-critical-2-dice"),
				passive("brutal-critical-3-dice"));
		add(map, descriptive("intimidating-presence", ACTION));
		add(map, use("relentless-rage", null, "RELENTLESS_RAGE", 1));
		add(map, descriptive("retaliation", REACTION));
		add(map, descriptive("persistent-rage", PASSIVE));
		add(map, descriptive("indomitable-might", PASSIVE));
		add(map, descriptive("primal-champion", PASSIVE));
	}

	private static void bard(Map<String, FeatureDefinition> map) {
		group(map, "bardic-inspiration", use("bardic-inspiration-d6", BONUS_ACTION, "BARDIC_INSPIRATION", 1),
				use("bardic-inspiration-d8", BONUS_ACTION, "BARDIC_INSPIRATION", 1),
				use("bardic-inspiration-d10", BONUS_ACTION, "BARDIC_INSPIRATION", 1),
				use("bardic-inspiration-d12", BONUS_ACTION, "BARDIC_INSPIRATION", 1));
		add(map, passive("jack-of-all-trades"));
		group(map, "song-of-rest", passive("song-of-rest-d6", null), passive("song-of-rest-d8", null),
				passive("song-of-rest-d10", null), passive("song-of-rest-d12", null));
		add(map, descriptive("bonus-proficiencies", PASSIVE));
		add(map, use("cutting-words", REACTION, "BARDIC_INSPIRATION", 1));
		add(map, passive("font-of-inspiration"));
		add(map, descriptive("countercharm", ACTION));
		add(map, use("peerless-skill", FREE, "BARDIC_INSPIRATION", 1));
		add(map, descriptive("superior-inspiration", PASSIVE));
	}

	private static void cleric(Map<String, FeatureDefinition> map) {
		add(map, passive("disciple-of-life"));
		add(map, descriptive("bonus-proficiency", PASSIVE));
		group(map, "channel-divinity-rest", resource("channel-divinity-1-rest", "CHANNEL_DIVINITY"),
				resource("channel-divinity-2-rest", "CHANNEL_DIVINITY"),
				resource("channel-divinity-3-rest", "CHANNEL_DIVINITY"));
		add(map, use("channel-divinity-turn-undead", ACTION, "CHANNEL_DIVINITY", 1));
		add(map, use("channel-divinity-preserve-life", ACTION, "CHANNEL_DIVINITY", 1));
		group(map, "destroy-undead", descriptive("destroy-undead-cr-1-2-or-below", PASSIVE),
				descriptive("destroy-undead-cr-1-or-below", PASSIVE), descriptive("destroy-undead-cr-2-or-below", PASSIVE),
				descriptive("destroy-undead-cr-3-or-below", PASSIVE), descriptive("destroy-undead-cr-4-or-below", PASSIVE));
		add(map, descriptive("blessed-healer", PASSIVE));
		add(map, passive("divine-strike"));
		group(map, "divine-intervention", descriptive("divine-intervention", ACTION),
				descriptive("divine-intervention-improvement", ACTION));
		add(map, passive("supreme-healing"));
	}

	private static void druid(Map<String, FeatureDefinition> map) {
		add(map, descriptive("druidic", PASSIVE));
		group(map, "wild-shape",
				effect("wild-shape-cr-1-4-or-below-no-flying-or-swim-speed", ACTION, "WILD_SHAPE", 1).blockedBy(WILD_SHAPE),
				effect("wild-shape-cr-1-2-or-below-no-flying-speed", ACTION, "WILD_SHAPE", 1).blockedBy(WILD_SHAPE),
				effect("wild-shape-cr-1-or-below", ACTION, "WILD_SHAPE", 1).blockedBy(WILD_SHAPE));
		add(map, use("natural-recovery", null, "NATURAL_RECOVERY", 1));
		add(map, descriptive("druid-lands-stride", PASSIVE));
		add(map, passive("natures-ward"));
		add(map, descriptive("natures-sanctuary", PASSIVE));
		add(map, descriptive("druid-timeless-body", PASSIVE));
		add(map, passive("beast-spells"));
		add(map, passive("archdruid"));
	}

	private static void fighter(Map<String, FeatureDefinition> map) {
		add(map, use("second-wind", BONUS_ACTION, "SECOND_WIND", 1));
		add(map, passive("fighter-fighting-style-archery"));
		add(map, descriptive("fighter-fighting-style-defense", PASSIVE));
		add(map, passive("fighter-fighting-style-dueling"));
		add(map, descriptive("fighter-fighting-style-great-weapon-fighting", PASSIVE));
		add(map, descriptive("fighter-fighting-style-protection", REACTION));
		add(map, passive("fighter-fighting-style-two-weapon-fighting"));
		group(map, "action-surge", use("action-surge-1-use", FREE, "ACTION_SURGE", 1),
				use("action-surge-2-uses", FREE, "ACTION_SURGE", 1));
		group(map, "improved-critical", passive("improved-critical"), passive("superior-critical"));
		group(map, "extra-attack", passive("extra-attack-1"), passive("extra-attack-2"), passive("extra-attack-3"));
		add(map, passive("remarkable-athlete"));
		group(map, "indomitable", use("indomitable-1-use", FREE, "INDOMITABLE", 1),
				use("indomitable-2-uses", FREE, "INDOMITABLE", 1), use("indomitable-3-uses", FREE, "INDOMITABLE", 1));
		add(map, descriptive("survivor", PASSIVE));
	}

	private static void rogue(Map<String, FeatureDefinition> map) {
		add(map, passive("sneak-attack"));
		add(map, descriptive("thieves-cant", PASSIVE));
		add(map, descriptive("cunning-action", BONUS_ACTION));
		add(map, descriptive("fast-hands", BONUS_ACTION));
		add(map, descriptive("second-story-work", PASSIVE));
		add(map, descriptive("uncanny-dodge", REACTION));
		add(map, descriptive("rogue-evasion", PASSIVE));
		add(map, descriptive("supreme-sneak", PASSIVE));
		add(map, descriptive("reliable-talent", PASSIVE));
		add(map, descriptive("use-magic-device", PASSIVE));
		add(map, descriptive("blindsense", PASSIVE));
		add(map, passive("slippery-mind"));
		add(map, descriptive("thiefs-reflexes", PASSIVE));
		add(map, descriptive("elusive", PASSIVE));
		add(map, use("stroke-of-luck", FREE, "STROKE_OF_LUCK", 1));
	}

	private static void wizard(Map<String, FeatureDefinition> map) {
		add(map, use("arcane-recovery", null, "ARCANE_RECOVERY", 1));
		add(map, descriptive("evocation-savant", PASSIVE));
		add(map, descriptive("sculpt-spells", PASSIVE));
		add(map, descriptive("potent-cantrip", PASSIVE));
		add(map, passive("empowered-evocation"));
		add(map, use("overchannel", null, "OVERCHANNEL", 1));
		add(map, descriptive("spell-mastery", PASSIVE));
		add(map, descriptive("signature-spell", PASSIVE));
	}

	private static void monk(Map<String, FeatureDefinition> map) {
		add(map, descriptive("monk-unarmored-defense", PASSIVE));
		add(map, passive("martial-arts"));
		add(map, resource("ki", "KI"));
		add(map, use("flurry-of-blows", BONUS_ACTION, "KI", 1));
		add(map, use("patient-defense", BONUS_ACTION, "KI", 1));
		add(map, use("step-of-the-wind", BONUS_ACTION, "KI", 1));
		group(map, "unarmored-movement", passive("unarmored-movement-1"), passive("unarmored-movement-2"));
		add(map, use("deflect-missiles", REACTION, "KI", 1));
		add(map, descriptive("open-hand-technique", PASSIVE));
		add(map, descriptive("slow-fall", REACTION));
		add(map, passive("monk-extra-attack"));
		add(map, use("stunning-strike", FREE, "KI", 1));
		add(map, descriptive("ki-empowered-strikes", PASSIVE));
		add(map, use("wholeness-of-body", ACTION, "WHOLENESS_OF_BODY", 1));
		add(map, descriptive("monk-evasion", PASSIVE));
		add(map, use("stillness-of-mind", ACTION, null, 0));
		add(map, passive("purity-of-body"));
		add(map, descriptive("tranquility", PASSIVE));
		add(map, descriptive("tongue-of-the-sun-and-moon", PASSIVE));
		add(map, use("diamond-soul", FREE, "KI", 1));
		add(map, descriptive("monk-timeless-body", PASSIVE));
		add(map, use("quivering-palm", ACTION, "KI", 3));
		add(map, effect("empty-body", ACTION, "KI", 4).blockedBy(EMPTY_BODY));
		add(map, descriptive("perfect-self", PASSIVE));
	}

	private static void paladin(Map<String, FeatureDefinition> map) {
		add(map, use("divine-sense", ACTION, "DIVINE_SENSE", 1));
		add(map, use("lay-on-hands", ACTION, "LAY_ON_HANDS", 1));
		add(map, use("divine-smite", FREE, null, 0).spending(FeatureDefinition.Slot.SPELL));
		add(map, descriptive("fighting-style-defense", PASSIVE));
		add(map, passive("fighting-style-dueling"));
		add(map, descriptive("fighting-style-great-weapon-fighting", PASSIVE));
		add(map, descriptive("fighting-style-protection", REACTION));
		add(map, descriptive("divine-health", PASSIVE));
		add(map, resource("channel-divinity", "CHANNEL_DIVINITY"));
		add(map, effect("channel-divinity-sacred-weapon", ACTION, "CHANNEL_DIVINITY", 1).blockedBy(SACRED_WEAPON));
		add(map, use("channel-divinity-turn-the-unholy", ACTION, "CHANNEL_DIVINITY", 1));
		add(map, passive("paladin-extra-attack"));
		add(map, passive("aura-of-protection"));
		add(map, descriptive("aura-of-devotion", PASSIVE));
		add(map, descriptive("aura-of-courage", PASSIVE));
		add(map, passive("improved-divine-smite"));
		add(map, use("cleansing-touch", ACTION, "CLEANSING_TOUCH", 1));
		add(map, descriptive("purity-of-spirit", PASSIVE));
		add(map, descriptive("aura-improvements", PASSIVE));
		add(map, use("holy-nimbus", ACTION, "HOLY_NIMBUS", 1));
	}

	private static void ranger(Map<String, FeatureDefinition> map) {
		group(map, "favored-enemy", descriptive("favored-enemy-1-type", PASSIVE),
				descriptive("favored-enemy-2-types", PASSIVE), descriptive("favored-enemy-3-enemies", PASSIVE));
		group(map, "natural-explorer", descriptive("natural-explorer-1-terrain-type", PASSIVE),
				descriptive("natural-explorer-2-terrain-types", PASSIVE),
				descriptive("natural-explorer-3-terrain-types", PASSIVE));
		add(map, passive("ranger-fighting-style-archery"));
		add(map, descriptive("ranger-fighting-style-defense", PASSIVE));
		add(map, passive("ranger-fighting-style-dueling"));
		add(map, passive("ranger-fighting-style-two-weapon-fighting"));
		add(map, use("primeval-awareness", ACTION, null, 0).spending(FeatureDefinition.Slot.SPELL));
		add(map, descriptive("hunters-prey-colossus-slayer", null));
		add(map, descriptive("hunters-prey-giant-killer", null));
		add(map, descriptive("hunters-prey-horde-breaker", null));
		add(map, passive("ranger-extra-attack"));
		add(map, descriptive("defensive-tactics-escape-the-horde", PASSIVE));
		add(map, descriptive("defensive-tactics-multiattack-defense", PASSIVE));
		add(map, descriptive("defensive-tactics-steel-will", PASSIVE));
		add(map, descriptive("ranger-lands-stride", PASSIVE));
		add(map, descriptive("hide-in-plain-sight", ACTION));
		add(map, descriptive("multiattack-volley", ACTION));
		add(map, descriptive("multiattack-whirlwind-attack", ACTION));
		add(map, descriptive("vanish", BONUS_ACTION));
		add(map, descriptive("superior-hunters-defense-evasion", null));
		add(map, descriptive("superior-hunters-defense-stand-against-the-tide", null));
		add(map, descriptive("superior-hunters-defense-uncanny-dodge", null));
		add(map, descriptive("feral-senses", PASSIVE));
		add(map, descriptive("foe-slayer", PASSIVE));
	}

	private static void sorcerer(Map<String, FeatureDefinition> map) {
		add(map, descriptive("draconic-resilience", PASSIVE));
		for (String ancestor : List.of("black---acid", "blue---lightning", "brass---fire", "bronze---lightning",
				"copper---acid", "gold---fire", "green---poison", "red---fire", "silver---cold", "white---cold")) {
			add(map, descriptive("dragon-ancestor-" + ancestor + "-damage", PASSIVE));
		}
		add(map, resource("font-of-magic", "SORCERY_POINTS"));
		add(map, use("flexible-casting-creating-spell-slots", BONUS_ACTION, "SORCERY_POINTS", CHEAPEST_SLOT_COST));
		add(map, use("flexible-casting-converting-spell-slot", BONUS_ACTION, null, 0)
				.spending(FeatureDefinition.Slot.SPELL));
		METAMAGIC_COSTS.forEach((key, points) -> add(map, use(key, null, "SORCERY_POINTS", points)));
		add(map, effect("elemental-affinity", FREE, "SORCERY_POINTS", 1).blockedBy(ELEMENTAL_AFFINITY));
		add(map, descriptive("dragon-wings", BONUS_ACTION));
		add(map, use("draconic-presence", ACTION, "SORCERY_POINTS", 5));
		add(map, passive("sorcerous-restoration"));
	}

	private static void warlock(Map<String, FeatureDefinition> map) {
		add(map, descriptive("dark-ones-blessing", FREE));
		for (String pact : List.of("pact-of-the-blade", "pact-of-the-chain", "pact-of-the-tome")) {
			add(map, descriptive(pact, null));
		}
		add(map, use("dark-ones-own-luck", FREE, "DARK_ONES_OWN_LUCK", 1));
		// the damage type is chosen in the rests: never blocked
		add(map, effect("fiendish-resilience", null, null, 0));
		for (int level = 6; level <= 9; level++) {
			add(map, use("mystic-arcanum-" + level + "th-level", null, "MYSTIC_ARCANUM_" + level, 1));
		}
		add(map, use("hurl-through-hell", FREE, "HURL_THROUGH_HELL", 1));
		add(map, use("eldritch-master", null, "ELDRITCH_MASTER", 1));
		invocations(map);
	}

	private static void invocations(Map<String, FeatureDefinition> map) {
		for (String key : List.of("agonizing-blast", "thirsting-blade", "book-of-ancient-secrets")) {
			add(map, passive("eldritch-invocation-" + key));
		}
		// cast their spell at will, without spending anything
		for (String key : List.of("armor-of-shadows", "ascendant-step", "beast-speech", "chains-of-carceri",
				"eldritch-sight", "fiendish-vigor", "mask-of-many-faces", "master-of-myriad-forms", "misty-visions",
				"otherworldly-leap", "visions-of-distant-realms", "whispers-of-the-grave")) {
			add(map, use("eldritch-invocation-" + key, null, null, 0));
		}
		// once per long rest, with a pact slot
		for (String key : List.of("bewitching-whispers", "dreadful-word", "minions-of-chaos", "mire-the-mind",
				"sculptor-of-flesh", "sign-of-ill-omen", "thief-of-five-fates")) {
			add(map, use("eldritch-invocation-" + key, null, ResourceRules.invocationKey(key), 1)
					.spending(FeatureDefinition.Slot.PACT));
		}
		for (String key : List.of("beguiling-influence", "devils-sight", "eldritch-spear", "eyes-of-the-rune-keeper",
				"gaze-of-two-minds", "lifedrinker", "one-with-shadows", "repelling-blast", "voice-of-the-chain-master",
				"witch-sight")) {
			add(map, descriptive("eldritch-invocation-" + key, null));
		}
	}

	private static void races(Map<String, FeatureDefinition> map) {
		for (String key : List.of("darkvision", "dwarven-combat-training", "tool-proficiency", "stonecunning",
				"dwarven-toughness", "keen-senses", "fey-ancestry", "trance", "elf-weapon-training", "extra-language",
				"lucky", "brave", "halfling-nimbleness", "naturally-stealthy", "draconic-ancestry", "gnome-cunning",
				"artificers-lore", "tinker", "skill-versatility", "menacing")) {
			add(map, descriptive(key, PASSIVE));
		}
		for (String key : List.of("dwarven-resilience", "damage-resistance", "savage-attacks", "hellish-resistance")) {
			add(map, passive(key));
		}
		add(map, use("high-elf-cantrip", null, null, 0));
		add(map, use("breath-weapon", ACTION, "BREATH_WEAPON", 1));
		add(map, use("relentless-endurance", null, "RELENTLESS_ENDURANCE", 1));
		// thaumaturgy at will; Hellish Rebuke and Darkness have a resource each (see resources)
		add(map, use("infernal-legacy", null, null, 0));
	}

	// ---------- builders ----------

	private static FeatureDefinition passive(String key) {
		return passive(key, PASSIVE);
	}

	private static FeatureDefinition passive(String key, ActionCost cost) {
		return new FeatureDefinition(key, FeatureKind.PASSIVE, cost, null, 0, FeatureDefinition.Slot.NONE, null, List.of());
	}

	private static FeatureDefinition descriptive(String key, ActionCost cost) {
		return new FeatureDefinition(key, FeatureKind.DESCRIPTIVE, cost, null, 0, FeatureDefinition.Slot.NONE, null,
				List.of());
	}

	private static FeatureDefinition resource(String key, String resource) {
		return new FeatureDefinition(key, FeatureKind.RESOURCE, PASSIVE, resource, 0, FeatureDefinition.Slot.NONE, null,
				List.of());
	}

	private static FeatureDefinition use(String key, ActionCost cost, String resource, int resourceCost) {
		return new FeatureDefinition(key, FeatureKind.USE, cost, resource, resourceCost, FeatureDefinition.Slot.NONE,
				null, List.of());
	}

	private static FeatureDefinition effect(String key, ActionCost cost, String resource, int resourceCost) {
		return new FeatureDefinition(key, FeatureKind.EFFECT, cost, resource, resourceCost, FeatureDefinition.Slot.NONE,
				null, List.of());
	}

	private static void add(Map<String, FeatureDefinition> map, FeatureDefinition definition) {
		if (map.put(definition.key(), definition) != null) {
			throw new IllegalStateException("Feature defined twice: " + definition.key());
		}
	}

	private static void group(Map<String, FeatureDefinition> map, String group, FeatureDefinition... variants) {
		for (FeatureDefinition variant : variants) {
			add(map, variant.inGroup(group));
		}
	}
}
