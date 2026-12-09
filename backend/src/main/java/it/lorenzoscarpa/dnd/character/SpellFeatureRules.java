package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogSpellDetails;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.ToIntFunction;

/**
 * The features that act on casting spells (docs/domain.md, the classes): the effects that block the
 * cast (Rage, Wild Shape) and those that change the dice of the {@code SpellEffect} (Supreme
 * Healing, Disciple of Life, Empowered Evocation, Elemental Affinity, Agonizing Blast, Overchannel),
 * and what metamagic and Overchannel spend. Pure, as
 * {@link SpellCastRules}.
 */
final class SpellFeatureRules {

	/** Cleric, Disciple of Life: + 2 + the cast level to the healing of 1st level spells and up. */
	static final int DISCIPLE_OF_LIFE_BONUS = 2;
	/** The school of Empowered Evocation, as in the SRD data. */
	static final String EVOCATION = "Evocation";
	static final String ELDRITCH_BLAST = "eldritch-blast";
	static final String SORCERY_POINTS = "SORCERY_POINTS";
	/** The metamagic option that can join another one (SRD Empowered Spell). */
	static final String EMPOWERED_SPELL = "metamagic-empowered-spell";
	/** Twinned Spell costs the cast level, 1 for cantrips. */
	static final String TWINNED_SPELL = "metamagic-twinned-spell";
	static final String OVERCHANNEL = "OVERCHANNEL";
	/** Overchannel: wizard spells of 1st to 5th level. */
	static final int OVERCHANNEL_MAX_LEVEL = 5;

	private SpellFeatureRules() {
	}

	/**
	 * What the features of the caster need.
	 *
	 * @param featureIds        the features of the character ({@link FeatureRules#ids})
	 * @param modifier          the ability modifiers
	 * @param dragonAncestorType the damage type of the draconic ancestor (Elemental Affinity); empty
	 *                          without the choice
	 */
	record Caster(Set<String> featureIds, ToIntFunction<AbilityKey> modifier, Optional<DamageType> dragonAncestorType) {
	}

	/** No spells with Rage active, nor in Wild Shape without Beast Spells (422). */
	static void checkCanCast(Set<String> featureIds, Set<String> activeEffects) {
		if (activeEffects.contains(FeatureDefinitions.RAGE)) {
			throw new RuleViolationException("A raging character cannot cast spells");
		}
		if (activeEffects.contains(FeatureDefinitions.WILD_SHAPE) && !featureIds.contains("beast-spells")) {
			throw new RuleViolationException("A character in Wild Shape cannot cast spells without beast-spells");
		}
	}

	/**
	 * The cost of the metamagic options in sorcery points: the new uses, empty without options. 422
	 * for an option not chosen, for two options besides Empowered Spell, if the points are not enough.
	 *
	 * @param options       the options of the request
	 * @param chosenOptions the options of the feature choices
	 */
	static Map<String, Integer> metamagic(Set<String> options, Set<String> chosenOptions, int spellLevel,
			int castLevel, List<ResourceDefinition> resources, Map<String, Integer> resourceUses) {
		if (options.isEmpty()) {
			return Map.of();
		}
		Set<String> sorted = new TreeSet<>(options); // the messages name them in order
		for (String option : sorted) {
			if (!chosenOptions.contains(option) || !FeatureDefinitions.METAMAGIC_COSTS.containsKey(option)) {
				throw new RuleViolationException("The character has not chosen " + option);
			}
		}
		List<String> others = sorted.stream().filter(option -> !option.equals(EMPOWERED_SPELL)).toList();
		if (others.size() > 1) {
			throw new RuleViolationException(
					"Only one metamagic option per spell, besides " + EMPOWERED_SPELL + ": " + String.join(", ", others));
		}
		int cost = sorted.stream()
				.mapToInt(option -> option.equals(TWINNED_SPELL)
						? (spellLevel == 0 ? 1 : castLevel)
						: FeatureDefinitions.METAMAGIC_COSTS.get(option))
				.sum();
		ResourceDefinition points = resources.stream()
				.filter(resource -> resource.key().equals(SORCERY_POINTS))
				.findFirst()
				.orElseThrow(() -> new RuleViolationException("The character has no sorcery points"));
		int used = resourceUses.getOrDefault(SORCERY_POINTS, 0);
		int left = points.max() == null ? Integer.MAX_VALUE : points.max() - used;
		if (cost > left) {
			throw new RuleViolationException("Metamagic needs %d sorcery points: %d left".formatted(cost, left));
		}
		return Map.of(SORCERY_POINTS, used + cost);
	}

	/**
	 * Overchannel on this cast.
	 *
	 * @param used       the new uses of the counter
	 * @param selfDamage the necrotic damage the wizard takes from the second use on; null before
	 */
	record Overchannel(int used, SpellCastRules.Damage selfDamage) {
	}

	/**
	 * Overchannel: 422 without the feature, outside the spells of 1st to 5th level or without damage.
	 * From the second use since the long rest the wizard takes 2d12 necrotic per cast level, one d12
	 * per level more at each further use.
	 *
	 * @param effect the effect of the spell, to know whether it deals damage
	 */
	static Overchannel overchannel(Set<String> featureIds, CatalogSpellDetails details, SpellCastRules.Effect effect,
			Map<String, Integer> resourceUses) {
		if (!featureIds.contains("overchannel")) {
			throw new RuleViolationException("The character has no overchannel");
		}
		int level = details.spell().level();
		if (level < 1 || level > OVERCHANNEL_MAX_LEVEL) {
			throw new RuleViolationException("overchannel works with spells of level 1 to " + OVERCHANNEL_MAX_LEVEL + ": "
					+ details.spell().key() + " is level " + level);
		}
		if (effect.damage().isEmpty()) {
			throw new RuleViolationException("overchannel needs a spell that deals damage: " + details.spell().key());
		}
		int used = resourceUses.getOrDefault(OVERCHANNEL, 0);
		SpellCastRules.Damage selfDamage = used == 0 ? null
				: new SpellCastRules.Damage(new SpellCastRules.Dice((used + 1) * effect.castLevel(), Die.D12, 0),
						DamageType.NECROTIC);
		return new Overchannel(used + 1, selfDamage);
	}

	/** As below, without Overchannel. */
	static SpellCastRules.Effect apply(SpellCastRules.Effect effect, CatalogSpellDetails details, Caster caster) {
		return apply(effect, details, caster, false);
	}

	/**
	 * The effect with the features of the caster: on the healing Supreme Healing (dice at their
	 * maximum) then Disciple of Life; on the damage Empowered Evocation and Elemental Affinity (first
	 * entry, of the type of the ancestor for the latter) and Agonizing Blast (every entry: a beam),
	 * after Overchannel has set the damage dice at their maximum.
	 */
	static SpellCastRules.Effect apply(SpellCastRules.Effect effect, CatalogSpellDetails details, Caster caster,
			boolean overchannel) {
		Set<String> features = caster.featureIds();
		SpellCastRules.Dice healing = effect.healing();
		if (healing != null) {
			if (features.contains("supreme-healing")) {
				healing = maximum(healing);
			}
			if (features.contains("disciple-of-life") && details.spell().level() > 0) {
				healing = plus(healing, DISCIPLE_OF_LIFE_BONUS + effect.castLevel());
			}
		}

		List<SpellCastRules.Damage> damage = new ArrayList<>(effect.damage());
		if (overchannel) { // the dice at their maximum, then the bonuses of the features
			damage.replaceAll(entry -> new SpellCastRules.Damage(maximum(entry.roll()), entry.damageType()));
		}
		if (!damage.isEmpty() && features.contains("empowered-evocation") && EVOCATION.equals(details.school())) {
			damage.set(0, plus(damage.get(0), caster.modifier().applyAsInt(AbilityKey.INT)));
		}
		if (features.contains("elemental-affinity")) {
			caster.dragonAncestorType().ifPresent(type -> {
				for (int i = 0; i < damage.size(); i++) {
					if (damage.get(i).damageType() == type) {
						damage.set(i, plus(damage.get(i), caster.modifier().applyAsInt(AbilityKey.CHA)));
						return;
					}
				}
			});
		}
		if (features.contains("eldritch-invocation-agonizing-blast") && details.spell().key().equals(ELDRITCH_BLAST)) {
			damage.replaceAll(entry -> plus(entry, caster.modifier().applyAsInt(AbilityKey.CHA)));
		}
		return new SpellCastRules.Effect(effect.castLevel(), effect.attack(), effect.attackBonus(),
				effect.saveAbility(), effect.saveDc(), List.copyOf(damage), healing);
	}

	/** The dice at their maximum: a fixed value. */
	static SpellCastRules.Dice maximum(SpellCastRules.Dice dice) {
		int rolled = dice.die() == null ? 0 : dice.count() * dice.die().faces();
		return new SpellCastRules.Dice(0, null, rolled + dice.bonus());
	}

	private static SpellCastRules.Dice plus(SpellCastRules.Dice dice, int bonus) {
		return new SpellCastRules.Dice(dice.count(), dice.die(), dice.bonus() + bonus);
	}

	private static SpellCastRules.Damage plus(SpellCastRules.Damage damage, int bonus) {
		return new SpellCastRules.Damage(plus(damage.roll(), bonus), damage.damageType());
	}
}
