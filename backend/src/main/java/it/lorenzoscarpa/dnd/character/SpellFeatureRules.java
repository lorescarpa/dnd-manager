package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogSpellDetails;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * The features that act on casting spells (docs/domain.md, the classes): the effects that block the
 * cast (Rage, Wild Shape) and those that change the dice of the {@code SpellEffect} (Supreme
 * Healing, Disciple of Life, Empowered Evocation, Elemental Affinity, Agonizing Blast). Pure, as
 * {@link SpellCastRules}.
 */
final class SpellFeatureRules {

	/** Cleric, Disciple of Life: + 2 + the cast level to the healing of 1st level spells and up. */
	static final int DISCIPLE_OF_LIFE_BONUS = 2;
	/** The school of Empowered Evocation, as in the SRD data. */
	static final String EVOCATION = "Evocation";
	static final String ELDRITCH_BLAST = "eldritch-blast";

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
	 * The effect with the features of the caster: on the healing Supreme Healing (dice at their
	 * maximum) then Disciple of Life; on the damage Empowered Evocation and Elemental Affinity (first
	 * entry, of the type of the ancestor for the latter) and Agonizing Blast (every entry: a beam).
	 */
	static SpellCastRules.Effect apply(SpellCastRules.Effect effect, CatalogSpellDetails details, Caster caster) {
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
