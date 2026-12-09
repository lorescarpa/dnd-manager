package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * The passive effects of the automated features on the sheet (docs/domain.md, "Privilegi
 * automatizzati"): attacks per action, speed, saving throws, defenses and attack options. Pure: what
 * the character has comes from the feature list ({@link FeatureRules#ids}), the values per level
 * from the class table, the rules written only in the SRD texts are the constants below.
 */
final class PassiveEffects {

	// ---------- rules written only in the SRD texts ----------

	/** Extra Attack of barbarian, monk, paladin and ranger; Thirsting Blade. */
	static final int EXTRA_ATTACK_ATTACKS = 2;
	/** Barbarian, Fast Movement: + 10 ft without heavy armor. */
	static final int FAST_MOVEMENT_BONUS = 10;
	/** Fighting styles: Archery + 2 to hit with ranged attacks, Dueling + 2 damage. */
	static final int ARCHERY_BONUS = 2;
	static final int DUELING_BONUS = 2;
	/** Paladin, Improved Divine Smite: + 1d8 radiant with every melee weapon hit. */
	static final Die IMPROVED_DIVINE_SMITE_DIE = Die.D8;
	/** Savage Attacks: one more weapon die in the critical hits of melee attacks. */
	static final int SAVAGE_ATTACKS_DICE = 1;

	static final String RAGE = FeatureDefinitions.RAGE;
	static final String FRENZY = FeatureDefinitions.FRENZY;
	static final String EMPTY_BODY = FeatureDefinitions.EMPTY_BODY;
	static final String SACRED_WEAPON = FeatureDefinitions.SACRED_WEAPON;
	static final String ELEMENTAL_AFFINITY = FeatureDefinitions.ELEMENTAL_AFFINITY;
	/** Prefix of the Fiendish Resilience effect, followed by the damage type. */
	static final String FIENDISH_RESILIENCE = "FIENDISH_RESILIENCE_";

	private static final Set<String> TWO_ATTACKS = Set.of("barbarian-extra-attack", "monk-extra-attack",
			"paladin-extra-attack", "ranger-extra-attack", "eldritch-invocation-thirsting-blade");
	private static final Set<String> ARCHERY = Set.of("fighter-fighting-style-archery", "ranger-fighting-style-archery");
	private static final Set<String> DUELING = Set.of("fighter-fighting-style-dueling", "fighting-style-dueling",
			"ranger-fighting-style-dueling");
	private static final Set<String> TWO_WEAPON_FIGHTING = Set.of("fighter-fighting-style-two-weapon-fighting",
			"ranger-fighting-style-two-weapon-fighting");
	private static final Set<DamageType> RAGE_RESISTANCES = EnumSet.of(DamageType.BLUDGEONING, DamageType.PIERCING,
			DamageType.SLASHING);
	private static final String DRAGON_ANCESTOR = "dragon-ancestor";

	private PassiveEffects() {
	}

	/**
	 * What the passive effects depend on.
	 *
	 * @param features  the keys and groups of the features the character has ({@link FeatureRules#ids})
	 * @param values    the class table at the character level
	 * @param conscious not dead, above 0 HP and not unconscious
	 */
	record Owner(Set<String> features, int level, ToIntFunction<AbilityKey> modifier, CatalogLevelValues values,
			Set<String> activeEffects, Set<FeatureChoice> featureChoices, Race race, DraconicAncestry draconicAncestry,
			ArmorCategory armorWorn, boolean shieldEquipped, boolean conscious) {

		boolean has(String feature) {
			return features.contains(feature);
		}

		boolean hasAny(Set<String> keys) {
			return keys.stream().anyMatch(features::contains);
		}

		boolean active(String effect) {
			return activeEffects.contains(effect);
		}

		/** Rage gives its benefits only without heavy armor. */
		boolean raging() {
			return active(RAGE) && armorWorn != ArmorCategory.HEAVY;
		}

		/** Martial Arts and Unarmored Movement: no armor and no shield. */
		boolean unarmored() {
			return armorWorn == ArmorCategory.NONE && !shieldEquipped;
		}

		boolean martialArts() {
			return has("martial-arts") && unarmored();
		}

		int value(ClassLevelValue key) {
			return values.classValue(key).orElse(0);
		}
	}

	// ---------- attacks per action, speed, saving throws ----------

	/** Fighter: 1 + the extra attacks of the class table; the others with Extra Attack: 2. */
	static int attacksPerAction(Owner owner) {
		int attacks = 1;
		if (owner.has("extra-attack")) {
			attacks = 1 + owner.value(ClassLevelValue.EXTRA_ATTACKS);
		}
		if (owner.hasAny(TWO_ATTACKS)) {
			attacks = Math.max(attacks, EXTRA_ATTACK_ATTACKS);
		}
		return attacks;
	}

	/** Added to the base speed before the limits of exhaustion and conditions. */
	static int speedBonus(Owner owner) {
		int bonus = 0;
		if (owner.has("fast-movement") && owner.armorWorn() != ArmorCategory.HEAVY) {
			bonus += FAST_MOVEMENT_BONUS;
		}
		if (owner.has("unarmored-movement") && owner.unarmored()) {
			bonus += owner.value(ClassLevelValue.UNARMORED_MOVEMENT);
		}
		return bonus;
	}

	/** Saved proficiency, or one given by Slippery Mind (WIS) or Diamond Soul (all). */
	static boolean savingThrowProficient(Owner owner, AbilityKey ability, Set<AbilityKey> savedProficiencies) {
		return savedProficiencies.contains(ability) || owner.has("diamond-soul")
				|| (ability == AbilityKey.WIS && owner.has("slippery-mind"));
	}

	/** Aura of Protection: the CHA modifier (at least + 1) to every save, while conscious. */
	static int savingThrowBonus(Owner owner) {
		return owner.has("aura-of-protection") && owner.conscious()
				? Math.max(1, owner.modifier().applyAsInt(AbilityKey.CHA))
				: 0;
	}

	// ---------- defenses ----------

	/**
	 * Race and ancestry, Rage (without heavy armor), Empty Body, Elemental Affinity, Fiendish
	 * Resilience; poison immunity of Nature's Ward and Purity of Body. A type with immunity is not
	 * also a resistance.
	 */
	static DamageDefenses defenses(Owner owner) {
		Set<DamageType> resistances = EnumSet.noneOf(DamageType.class);
		resistances.addAll(CharacterRules.racialResistances(owner.race(), owner.draconicAncestry()));
		if (owner.raging()) {
			resistances.addAll(RAGE_RESISTANCES);
		}
		if (owner.active(EMPTY_BODY)) {
			resistances.addAll(EnumSet.complementOf(EnumSet.of(DamageType.FORCE)));
		}
		if (owner.active(ELEMENTAL_AFFINITY)) {
			dragonAncestorDamageType(owner.featureChoices()).ifPresent(resistances::add);
		}
		for (String effect : owner.activeEffects()) {
			if (effect.startsWith(FIENDISH_RESILIENCE)) {
				damageType(effect.substring(FIENDISH_RESILIENCE.length())).ifPresent(resistances::add);
			}
		}
		Set<DamageType> immunities = EnumSet.noneOf(DamageType.class);
		if (owner.has("natures-ward") || owner.has("purity-of-body")) {
			immunities.add(DamageType.POISON);
		}
		resistances.removeAll(immunities);
		return new DamageDefenses(resistances, immunities, Set.of());
	}

	/** The damage type of the ancestor chosen in {@code dragon-ancestor} (e.g. red: fire). */
	static Optional<DamageType> dragonAncestorDamageType(Set<FeatureChoice> choices) {
		String prefix = DRAGON_ANCESTOR + "-";
		return choices.stream()
				.filter(choice -> choice.feature().equals(DRAGON_ANCESTOR) && choice.option().startsWith(prefix))
				.map(choice -> choice.option().substring(prefix.length()).split("-")[0].toUpperCase(Locale.ROOT))
				.flatMap(color -> Arrays.stream(DraconicAncestry.values()).filter(a -> a.name().equals(color)))
				.map(DraconicAncestry::damageType)
				.findFirst();
	}

	private static Optional<DamageType> damageType(String name) {
		return Arrays.stream(DamageType.values()).filter(type -> type.name().equals(name)).findFirst();
	}

	// ---------- attacks ----------

	/**
	 * An attack of the character, as saved.
	 *
	 * @param monkWeapon the SRD weapon has the monk property
	 */
	record Weapon(AttackKind kind, AbilityKey ability, boolean proficient, int diceCount, Die die, Die versatileDie,
			int magicBonus, Set<WeaponProperty> properties, boolean monkWeapon) {
	}

	/**
	 * Damage added by a feature.
	 *
	 * @param damageType null for the type of the weapon
	 */
	record ExtraDamage(String feature, SpellCastRules.Dice roll, DamageType damageType) {
	}

	/**
	 * An attack ready for the roll.
	 *
	 * @param versatileDamage   null without a versatile die
	 * @param bonusActionDamage null when the attack cannot be made with the bonus action
	 */
	record AttackValues(int toHitBonus, SpellCastRules.Dice damage, SpellCastRules.Dice versatileDamage,
			int criticalExtraDice, List<ExtraDamage> oncePerTurnDamage, List<ExtraDamage> extraDamage,
			SpellCastRules.Dice bonusActionDamage) {

		AttackValues {
			oncePerTurnDamage = List.copyOf(oncePerTurnDamage);
			extraDamage = List.copyOf(extraDamage);
		}
	}

	/** An attack with a weapon (docs/domain.md, "Attacchi" and the feature rules). */
	static AttackValues weaponAttack(Owner owner, Weapon weapon) {
		int proficiencyBonus = CharacterRules.proficiencyBonus(owner.level());
		int modifier = owner.modifier().applyAsInt(weapon.ability());
		boolean melee = weapon.kind() == AttackKind.MELEE;

		int toHit = CharacterRules.attackBonus(modifier, weapon.proficient(), proficiencyBonus, weapon.magicBonus());
		if (!melee && owner.hasAny(ARCHERY)) {
			toHit += ARCHERY_BONUS;
		}
		if (owner.active(SACRED_WEAPON)) {
			toHit += Math.max(1, owner.modifier().applyAsInt(AbilityKey.CHA));
		}

		Die die = weapon.die();
		if (weapon.monkWeapon() && owner.martialArts() && weapon.diceCount() == 1) {
			die = larger(die, martialArtsDie(owner));
		}
		int rage = melee && weapon.ability() == AbilityKey.STR ? rageBonus(owner) : 0;
		int baseBonus = CharacterRules.damageBonus(modifier, weapon.magicBonus()) + rage;
		boolean dueling = melee && owner.hasAny(DUELING) && !weapon.properties().contains(WeaponProperty.TWO_HANDED);
		SpellCastRules.Dice damage = new SpellCastRules.Dice(weapon.diceCount(), die,
				baseBonus + (dueling ? DUELING_BONUS : 0));
		SpellCastRules.Dice versatile = weapon.versatileDie() == null ? null
				: new SpellCastRules.Dice(weapon.diceCount(), weapon.versatileDie(), baseBonus);

		List<ExtraDamage> oncePerTurn = new ArrayList<>();
		if (owner.has("sneak-attack")
				&& (weapon.properties().contains(WeaponProperty.FINESSE) || weapon.kind() == AttackKind.RANGED)) {
			SpellCastRules.Dice sneak = FeatureRules.sneakAttackDice(owner.values());
			if (sneak != null) {
				oncePerTurn.add(new ExtraDamage("sneak-attack", sneak, null));
			}
		}
		if (owner.has("divine-strike")) {
			oncePerTurn.add(new ExtraDamage("divine-strike", FeatureRules.divineStrikeDice(owner.level()),
					DamageType.RADIANT));
		}
		List<ExtraDamage> extra = new ArrayList<>();
		if (melee && owner.has("improved-divine-smite")) {
			extra.add(new ExtraDamage("improved-divine-smite", new SpellCastRules.Dice(1, IMPROVED_DIVINE_SMITE_DIE, 0),
					DamageType.RADIANT));
		}

		SpellCastRules.Dice bonusAction = null;
		if (melee && owner.active(FRENZY)) {
			bonusAction = damage;
		} else if (melee && weapon.properties().contains(WeaponProperty.LIGHT)) {
			// two-weapon fighting: no positive modifier, unless with the fighting style
			int twoWeaponModifier = owner.hasAny(TWO_WEAPON_FIGHTING) ? modifier : Math.min(modifier, 0);
			bonusAction = new SpellCastRules.Dice(weapon.diceCount(), die,
					CharacterRules.damageBonus(twoWeaponModifier, weapon.magicBonus()) + rage);
		}
		return new AttackValues(toHit, damage, versatile, melee ? criticalExtraDice(owner) : 0, oncePerTurn, extra,
				bonusAction);
	}

	/**
	 * The unarmed strike: with Martial Arts the better of STR and DEX and the martial arts die,
	 * also with the bonus action. Not a weapon for Sneak Attack, Divine Strike, Sacred Weapon and
	 * Improved Divine Smite (docs/decisions.md).
	 */
	static AttackValues unarmedStrike(Owner owner) {
		int proficiencyBonus = CharacterRules.proficiencyBonus(owner.level());
		int strength = owner.modifier().applyAsInt(AbilityKey.STR);
		boolean martialArts = owner.martialArts();
		Die martialDie = martialArts ? martialArtsDie(owner) : null;
		int modifier = martialDie != null ? Math.max(strength, owner.modifier().applyAsInt(AbilityKey.DEX)) : strength;
		int rage = rageBonus(owner);
		SpellCastRules.Dice damage = martialDie != null
				? new SpellCastRules.Dice(1, martialDie, modifier + rage)
				: new SpellCastRules.Dice(0, null, CharacterRules.unarmedDamage(strength) + rage);
		SpellCastRules.Dice bonusAction = martialDie != null || owner.active(FRENZY) ? damage : null;
		return new AttackValues(CharacterRules.attackBonus(modifier, true, proficiencyBonus, 0), damage, null,
				martialDie != null ? criticalExtraDice(owner) : 0, List.of(), List.of(), bonusAction);
	}

	/** Brutal Critical (class table) and Savage Attacks, for melee attacks with weapon dice. */
	private static int criticalExtraDice(Owner owner) {
		int dice = owner.has("brutal-critical") ? owner.value(ClassLevelValue.BRUTAL_CRITICAL_DICE) : 0;
		return dice + (owner.has("savage-attacks") ? SAVAGE_ATTACKS_DICE : 0);
	}

	private static int rageBonus(Owner owner) {
		return owner.raging() ? owner.value(ClassLevelValue.RAGE_DAMAGE_BONUS) : 0;
	}

	/** null without the value of the class table. */
	private static Die martialArtsDie(Owner owner) {
		SpellCastRules.Dice dice = FeatureRules.die(owner.value(ClassLevelValue.MARTIAL_ARTS_DIE));
		return dice == null ? null : dice.die();
	}

	private static Die larger(Die die, Die other) {
		return other != null && other.faces() > die.faces() ? other : die;
	}
}
