package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogBreathWeapon;
import it.lorenzoscarpa.dnd.srd.CatalogClassFeature;
import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.CatalogTrait;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * The automated features of the sheet ({@code features}): which ones the character has, whether
 * they can be used now, their dice and DC (docs/domain.md, "Privilegi automatizzati"). Pure: the
 * catalog decides what the character has, {@link FeatureDefinitions} how each feature works.
 */
final class FeatureRules {

	// ---------- rules written only in the SRD texts ----------

	/** Fighter, Second Wind: 1d10 + fighter level. */
	static final Die SECOND_WIND_DIE = Die.D10;
	/** Open Hand, Wholeness of Body: 3 × monk level hit points. */
	static final int WHOLENESS_OF_BODY_PER_LEVEL = 3;
	/** Life Domain, Divine Strike: 1d8, 2d8 from 14th level. */
	static final Die DIVINE_STRIKE_DIE = Die.D8;
	static final int DIVINE_STRIKE_UPGRADE_LEVEL = 14;
	/** Fiend: Dark One's Own Luck adds a d10; Hurl Through Hell deals 10d10. */
	static final Die DARK_ONES_OWN_LUCK_DIE = Die.D10;
	static final int HURL_THROUGH_HELL_DICE = 10;
	static final Die HURL_THROUGH_HELL_DIE = Die.D10;
	/** Rogue, Sneak Attack: the dice are d6, their number comes from the class table. */
	static final Die SNEAK_ATTACK_DIE = Die.D6;
	/** Barbarian, Relentless Rage: DC 10, + 5 for each use since the last rest. */
	static final int RELENTLESS_RAGE_BASE_DC = 10;
	static final int RELENTLESS_RAGE_DC_PER_USE = 5;
	/** Base of the ki and breath weapon DCs (8 + proficiency bonus + modifier). */
	static final int BASE_DC = 8;

	private static final Set<ActionCost> NEEDS_CONSCIOUS = Set.of(ActionCost.ACTION, ActionCost.BONUS_ACTION,
			ActionCost.REACTION);
	private static final Set<String> KI_DC = Set.of("ki", "stunning-strike", "quivering-palm");
	private static final Set<String> SPELL_DC = Set.of("channel-divinity-turn-undead",
			"channel-divinity-turn-the-unholy", "draconic-presence");
	private static final Set<String> BARDIC_DIE = Set.of("bardic-inspiration", "cutting-words", "peerless-skill");

	private FeatureRules() {
	}

	/**
	 * Who has the features.
	 *
	 * @param subclass     null without an SRD subclass (CUSTOM included)
	 * @param values       the class table at the character level
	 * @param breathWeapon the dragonborn breath weapon at the character level; null otherwise
	 */
	record Owner(CharacterClass characterClass, Subclass subclass, int level, ToIntFunction<AbilityKey> modifier,
			Set<FeatureChoice> featureChoices, CatalogLevelValues values, CatalogBreathWeapon breathWeapon) {
	}

	/**
	 * The saved state the availability depends on.
	 *
	 * @param resources     the resources the character has (ResourceRules)
	 * @param resourceUses  uses spent, by resource key
	 * @param freeSpellSlot at least one spell slot not used
	 * @param freePactSlot  at least one pact slot not used
	 * @param conscious     not dead, above 0 HP and not unconscious
	 */
	record State(List<ResourceDefinition> resources, Map<String, Integer> resourceUses, Set<String> activeEffects,
			boolean freeSpellSlot, boolean freePactSlot, boolean conscious) {
	}

	/**
	 * A feature of the sheet.
	 *
	 * @param resource null without a resource, or when it has no limit at this level
	 * @param dice     null without dice; count 0 and die null for a fixed value
	 * @param saveDc   null without a saving throw
	 */
	record Feature(String key, String name, FeatureKind kind, ActionCost cost, String resource, boolean available,
			SpellCastRules.Dice dice, Integer saveDc) {
	}

	/**
	 * The features of the character: those of the class and subclass up to its level, in catalog
	 * order, then the racial traits. Of the variants of one feature by level only the latest is
	 * shown, where the first one was; the containers of options show the chosen options instead.
	 *
	 * @param classFeatures every feature of the class, options included, in catalog order
	 * @param traits        the traits of the race and subrace
	 * @throws IllegalStateException for a catalog feature not in the tables (see
	 *                               FeatureDefinitionsCatalogTest)
	 */
	static List<Feature> features(Owner owner, List<CatalogClassFeature> classFeatures, List<CatalogTrait> traits,
			State state) {
		return owned(owner, classFeatures, traits).stream()
				.map(feature -> feature(feature.definition(), feature.name(), owner, state))
				.toList();
	}

	/**
	 * What the character has, for the passive rules: the key of every feature of the sheet and the
	 * group of its variants (e.g. {@code extra-attack} for {@code extra-attack-2}).
	 */
	static Set<String> ids(Owner owner, List<CatalogClassFeature> classFeatures, List<CatalogTrait> traits) {
		Set<String> ids = new HashSet<>();
		for (Owned feature : owned(owner, classFeatures, traits)) {
			ids.add(feature.definition().key());
			ids.add(feature.definition().id());
		}
		return Set.copyOf(ids);
	}

	/**
	 * The definition of a feature among those of the sheet, by its key: of the variants by level
	 * only the latest one, as the sheet shows it.
	 */
	static Optional<FeatureDefinition> owned(Owner owner, List<CatalogClassFeature> classFeatures,
			List<CatalogTrait> traits, String key) {
		return owned(owner, classFeatures, traits).stream()
				.map(Owned::definition)
				.filter(definition -> definition.key().equals(key))
				.findFirst();
	}

	/** A feature the character has, with its catalog name. */
	private record Owned(FeatureDefinition definition, String name) {
	}

	private static List<Owned> owned(Owner owner, List<CatalogClassFeature> classFeatures, List<CatalogTrait> traits) {
		Map<String, CatalogClassFeature> byKey = classFeatures.stream()
				.collect(Collectors.toMap(CatalogClassFeature::key, Function.identity()));
		Set<String> options = new HashSet<>();
		classFeatures.forEach(feature -> options.addAll(feature.optionKeys()));

		// by group (or key): a later variant replaces the earlier one in the same place
		Map<String, Owned> result = new LinkedHashMap<>();
		for (CatalogClassFeature feature : classFeatures) {
			if (feature.parentKey() != null || options.contains(feature.key()) || !owns(owner, feature)
					|| FeatureDefinitions.isExcluded(feature.key())) {
				continue;
			}
			if (FeatureDefinitions.CONTAINERS.contains(feature.key())) {
				for (String option : feature.optionKeys()) {
					if (owner.featureChoices().contains(new FeatureChoice(feature.key(), option))) {
						FeatureDefinition definition = definition(option);
						result.putIfAbsent(definition.id(), new Owned(definition, byKey.get(option).name()));
					}
				}
			} else {
				FeatureDefinition definition = definition(feature.key());
				result.put(definition.id(), new Owned(definition, feature.name()));
			}
		}
		List<Owned> list = new ArrayList<>(result.values());
		for (CatalogTrait trait : traits) {
			list.add(new Owned(definition(trait.key()), trait.name()));
		}
		return List.copyOf(list);
	}

	// ---------- one feature ----------

	private static boolean owns(Owner owner, CatalogClassFeature feature) {
		return feature.level() <= owner.level() && (feature.subclass() == null || feature.subclass() == owner.subclass());
	}

	private static FeatureDefinition definition(String key) {
		return FeatureDefinitions.find(key)
				.orElseThrow(() -> new IllegalStateException("No definition for the feature " + key));
	}

	private static Feature feature(FeatureDefinition definition, String name, Owner owner, State state) {
		ResourceDefinition resource = definition.resource() == null ? null : state.resources().stream()
				.filter(candidate -> candidate.key().equals(definition.resource()))
				.findFirst()
				.orElse(null);
		return new Feature(definition.key(), name, definition.kind(), definition.cost(),
				resource == null ? null : resource.key(), available(definition, resource, state),
				dice(definition.id(), owner), saveDc(definition.id(), owner, state));
	}

	/**
	 * Only a USE or EFFECT can be available: with enough of its resource left (a resource without
	 * limit, or a counter, never runs out), a free slot when it spends one, a conscious character
	 * when it costs an action, bonus action or reaction, and none of its blocking effects active.
	 */
	static boolean available(FeatureDefinition definition, ResourceDefinition resource, State state) {
		if (definition.kind() != FeatureKind.USE && definition.kind() != FeatureKind.EFFECT) {
			return false;
		}
		if (resource != null && !resource.isCounter()
				&& resource.max() - state.resourceUses().getOrDefault(resource.key(), 0) < definition.resourceCost()) {
			return false;
		}
		boolean slotMissing = switch (definition.slot()) {
			case NONE -> false;
			case SPELL -> !state.freeSpellSlot();
			case PACT -> !state.freePactSlot();
		};
		if (slotMissing) {
			return false;
		}
		if (definition.cost() != null && NEEDS_CONSCIOUS.contains(definition.cost()) && !state.conscious()) {
			return false;
		}
		return definition.blockingEffects().stream().noneMatch(state.activeEffects()::contains);
	}

	/** The dice shown in the sheet, by feature (or group of variants). */
	static SpellCastRules.Dice dice(String id, Owner owner) {
		CatalogLevelValues values = owner.values();
		int level = owner.level();
		if (BARDIC_DIE.contains(id)) {
			return die(values.classValue(ClassLevelValue.BARDIC_INSPIRATION_DIE).orElse(0));
		}
		return switch (id) {
			case "song-of-rest" -> die(values.classValue(ClassLevelValue.SONG_OF_REST_DIE).orElse(0));
			case "martial-arts" -> die(values.classValue(ClassLevelValue.MARTIAL_ARTS_DIE).orElse(0));
			case "sneak-attack" -> sneakAttackDice(values);
			case "second-wind" -> new SpellCastRules.Dice(1, SECOND_WIND_DIE, level);
			case "wholeness-of-body" -> new SpellCastRules.Dice(0, null, WHOLENESS_OF_BODY_PER_LEVEL * level);
			case "divine-strike" -> divineStrikeDice(level);
			case "dark-ones-own-luck" -> new SpellCastRules.Dice(1, DARK_ONES_OWN_LUCK_DIE, 0);
			case "hurl-through-hell" -> new SpellCastRules.Dice(HURL_THROUGH_HELL_DICE, HURL_THROUGH_HELL_DIE, 0);
			case "breath-weapon" -> owner.breathWeapon() == null ? null
					: new SpellCastRules.Dice(owner.breathWeapon().diceCount(), owner.breathWeapon().die(), 0);
			default -> null;
		};
	}

	/** Sneak Attack: d6 as many as the class table says; null without the value. */
	static SpellCastRules.Dice sneakAttackDice(CatalogLevelValues values) {
		return dice(values.classValue(ClassLevelValue.SNEAK_ATTACK_DICE).orElse(0), SNEAK_ATTACK_DIE);
	}

	static SpellCastRules.Dice divineStrikeDice(int level) {
		return new SpellCastRules.Dice(level >= DIVINE_STRIKE_UPGRADE_LEVEL ? 2 : 1, DIVINE_STRIKE_DIE, 0);
	}

	/** The DC shown in the sheet, by feature (or group of variants). */
	static Integer saveDc(String id, Owner owner, State state) {
		int proficiencyBonus = CharacterRules.proficiencyBonus(owner.level());
		if (KI_DC.contains(id)) {
			return BASE_DC + proficiencyBonus + owner.modifier().applyAsInt(AbilityKey.WIS);
		}
		if (SPELL_DC.contains(id)) {
			return owner.characterClass().spellcastingAbility(owner.level())
					.map(ability -> CharacterRules.spellSaveDc(proficiencyBonus, owner.modifier().applyAsInt(ability)))
					.orElse(null);
		}
		return switch (id) {
			case "relentless-rage" -> relentlessRageDc(state.resourceUses().getOrDefault("RELENTLESS_RAGE", 0));
			case "breath-weapon" -> BASE_DC + proficiencyBonus + owner.modifier().applyAsInt(AbilityKey.CON);
			default -> null;
		};
	}

	/** Relentless Rage: DC 10, + 5 for each use since the last rest. */
	static int relentlessRageDc(int uses) {
		return RELENTLESS_RAGE_BASE_DC + RELENTLESS_RAGE_DC_PER_USE * uses;
	}

	/** Some dice from a value of the class table; null without the value (0). */
	private static SpellCastRules.Dice dice(int count, Die die) {
		return count == 0 ? null : new SpellCastRules.Dice(count, die, 0);
	}

	/** One die with the given faces, from a value of the class table; null without the value (0). */
	static SpellCastRules.Dice die(int faces) {
		if (faces == 0) {
			return null;
		}
		Die die = Arrays.stream(Die.values())
				.filter(candidate -> candidate.faces() == faces)
				.findFirst()
				.orElseThrow(() -> new IllegalStateException("No die with " + faces + " faces"));
		return new SpellCastRules.Dice(1, die, 0);
	}
}
