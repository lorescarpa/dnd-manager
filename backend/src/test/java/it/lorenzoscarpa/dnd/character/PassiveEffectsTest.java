package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * The passive effects of the automated features (docs/domain.md, "Privilegi automatizzati"). What
 * the character has is given by hand as feature keys and groups; FeatureRulesTest tests how they
 * come from the catalog.
 */
class PassiveEffectsTest {

	// ---------- attacks per action ----------

	@ParameterizedTest(name = "fighter with {0} extra attacks: {1}")
	@CsvSource({ "1, 2", "2, 3", "3, 4" })
	void fighterExtraAttacksComeFromTheClassTable(int extra, int attacks) {
		Owner owner = new Owner().features("extra-attack", "extra-attack-2").value(ClassLevelValue.EXTRA_ATTACKS, extra);

		assertThat(PassiveEffects.attacksPerAction(owner.build())).isEqualTo(attacks);
	}

	@ParameterizedTest(name = "{0}: 2 attacks")
	@CsvSource({ "barbarian-extra-attack", "monk-extra-attack", "paladin-extra-attack", "ranger-extra-attack",
			"eldritch-invocation-thirsting-blade" })
	void extraAttackOfTheOtherClassesAndThirstingBlade(String feature) {
		assertThat(PassiveEffects.attacksPerAction(new Owner().features(feature).build())).isEqualTo(2);
	}

	@Test
	void oneAttackWithoutExtraAttack() {
		assertThat(PassiveEffects.attacksPerAction(new Owner().build())).isEqualTo(1);
	}

	// ---------- speed ----------

	@ParameterizedTest(name = "Fast Movement with {0} armor: + {1}")
	@CsvSource({ "NONE, 10", "MEDIUM, 10", "HEAVY, 0" })
	void fastMovementWithoutHeavyArmor(ArmorCategory armor, int bonus) {
		assertThat(PassiveEffects.speedBonus(new Owner().features("fast-movement").armor(armor).build()))
				.isEqualTo(bonus);
	}

	@ParameterizedTest(name = "Unarmored Movement, armor {0}, shield {1}: + {2}")
	@CsvSource({ "NONE, false, 15", "LIGHT, false, 0", "NONE, true, 0" })
	void unarmoredMovementWithoutArmorAndShield(ArmorCategory armor, boolean shield, int bonus) {
		Owner owner = new Owner().features("unarmored-movement").value(ClassLevelValue.UNARMORED_MOVEMENT, 15)
				.armor(armor).shield(shield);

		assertThat(PassiveEffects.speedBonus(owner.build())).isEqualTo(bonus);
	}

	// ---------- saving throws ----------

	@Test
	void savedProficienciesWithoutFeatures() {
		PassiveEffects.Owner owner = new Owner().build();

		assertThat(PassiveEffects.savingThrowProficient(owner, AbilityKey.STR, Set.of(AbilityKey.STR))).isTrue();
		assertThat(PassiveEffects.savingThrowProficient(owner, AbilityKey.WIS, Set.of(AbilityKey.STR))).isFalse();
	}

	@Test
	void slipperyMindGivesWisdomSaves() {
		PassiveEffects.Owner owner = new Owner().features("slippery-mind").build();

		assertThat(PassiveEffects.savingThrowProficient(owner, AbilityKey.WIS, Set.of())).isTrue();
		assertThat(PassiveEffects.savingThrowProficient(owner, AbilityKey.CHA, Set.of())).isFalse();
	}

	@Test
	void diamondSoulGivesEverySave() {
		PassiveEffects.Owner owner = new Owner().features("diamond-soul").build();

		assertThat(AbilityKey.values())
				.allMatch(ability -> PassiveEffects.savingThrowProficient(owner, ability, Set.of()));
	}

	@ParameterizedTest(name = "CHA modifier {0}, conscious {1}: + {2}")
	@CsvSource({ "3, true, 3", "-1, true, 1", "0, true, 1", "3, false, 0" })
	void auraOfProtectionAddsCharismaWhileConscious(int charisma, boolean conscious, int bonus) {
		Owner owner = new Owner().features("aura-of-protection").modifier(AbilityKey.CHA, charisma).conscious(conscious);

		assertThat(PassiveEffects.savingThrowBonus(owner.build())).isEqualTo(bonus);
	}

	@Test
	void noSaveBonusWithoutTheAura() {
		assertThat(PassiveEffects.savingThrowBonus(new Owner().modifier(AbilityKey.CHA, 3).build())).isZero();
	}

	// ---------- defenses ----------

	@Test
	void racialResistancesStay() {
		DamageDefenses defenses = PassiveEffects.defenses(new Owner().race(Race.TIEFLING).build());

		assertThat(defenses.resistances()).containsExactly(DamageType.FIRE);
		assertThat(defenses.immunities()).isEmpty();
		assertThat(defenses.vulnerabilities()).isEmpty();
	}

	@ParameterizedTest(name = "raging with {0} armor: resistances {1}")
	@CsvSource({ "MEDIUM, true", "HEAVY, false" })
	void rageResistsPhysicalDamageWithoutHeavyArmor(ArmorCategory armor, boolean resists) {
		DamageDefenses defenses = PassiveEffects.defenses(new Owner().effects("RAGE").armor(armor).build());

		assertThat(defenses.resistances().containsAll(
				Set.of(DamageType.BLUDGEONING, DamageType.PIERCING, DamageType.SLASHING))).isEqualTo(resists);
	}

	@Test
	void emptyBodyResistsEverythingButForce() {
		DamageDefenses defenses = PassiveEffects.defenses(new Owner().effects("EMPTY_BODY").build());

		assertThat(defenses.resistances()).isEqualTo(EnumSet.complementOf(EnumSet.of(DamageType.FORCE)));
	}

	@Test
	void elementalAffinityResistsTheTypeOfTheAncestor() {
		Owner owner = new Owner().effects("ELEMENTAL_AFFINITY")
				.choices(new FeatureChoice("dragon-ancestor", "dragon-ancestor-silver---cold-damage"));

		assertThat(PassiveEffects.defenses(owner.build()).resistances()).containsExactly(DamageType.COLD);
	}

	@Test
	void elementalAffinityWithoutAncestorResistsNothing() {
		assertThat(PassiveEffects.defenses(new Owner().effects("ELEMENTAL_AFFINITY").build()).resistances()).isEmpty();
	}

	@Test
	void dragonAncestorDamageTypes() {
		assertThat(PassiveEffects.dragonAncestorDamageType(
				Set.of(new FeatureChoice("dragon-ancestor", "dragon-ancestor-black---acid-damage"))))
				.contains(DamageType.ACID);
		assertThat(PassiveEffects.dragonAncestorDamageType(
				Set.of(new FeatureChoice("dragon-ancestor", "dragon-ancestor-blue---lightning-damage"))))
				.contains(DamageType.LIGHTNING);
		assertThat(PassiveEffects.dragonAncestorDamageType(Set.of())).isEmpty();
	}

	@Test
	void fiendishResilienceResistsItsType() {
		assertThat(PassiveEffects.defenses(new Owner().effects("FIENDISH_RESILIENCE_NECROTIC").build()).resistances())
				.containsExactly(DamageType.NECROTIC);
	}

	@ParameterizedTest(name = "{0}: immune to poison")
	@CsvSource({ "natures-ward", "purity-of-body" })
	void poisonImmunity(String feature) {
		DamageDefenses defenses = PassiveEffects.defenses(new Owner().features(feature).race(Race.DWARF).build());

		assertThat(defenses.immunities()).containsExactly(DamageType.POISON);
		assertThat(defenses.resistances()).isEmpty(); // the dwarf resistance is not listed twice
	}

	// ---------- weapon attacks ----------

	@Test
	void anAttackWithoutFeatures() {
		// STR +3, proficiency +2 at 1st level, + 1 magic
		PassiveEffects.AttackValues values = PassiveEffects.weaponAttack(
				new Owner().modifier(AbilityKey.STR, 3).build(), longsword(1));

		assertThat(values).isEqualTo(new PassiveEffects.AttackValues(6, dice(1, Die.D8, 4), dice(1, Die.D10, 4), 0,
				List.of(), List.of(), null));
	}

	@Test
	void archeryOnlyForRangedAttacks() {
		Owner owner = new Owner().features("fighter-fighting-style-archery").modifier(AbilityKey.DEX, 3)
				.modifier(AbilityKey.STR, 3);

		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).toHitBonus()).isEqualTo(7);
		assertThat(PassiveEffects.weaponAttack(owner.build(), longsword(0)).toHitBonus()).isEqualTo(5);
	}

	@Test
	void duelingAddsToOneHandedMeleeDamageButNotToTheVersatileOne() {
		Owner owner = new Owner().features("fighting-style-dueling").modifier(AbilityKey.STR, 3);

		PassiveEffects.AttackValues longsword = PassiveEffects.weaponAttack(owner.build(), longsword(0));

		assertThat(longsword.damage()).isEqualTo(dice(1, Die.D8, 5));
		assertThat(longsword.versatileDamage()).isEqualTo(dice(1, Die.D10, 3));
		assertThat(PassiveEffects.weaponAttack(owner.build(), greatsword()).damage()).isEqualTo(dice(2, Die.D6, 3));
		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).damage()).isEqualTo(dice(1, Die.D8, 0));
	}

	@Test
	void sacredWeaponAddsCharismaToHitWithWeapons() {
		Owner owner = new Owner().effects("SACRED_WEAPON").modifier(AbilityKey.STR, 3).modifier(AbilityKey.CHA, -1);

		assertThat(PassiveEffects.weaponAttack(owner.build(), longsword(0)).toHitBonus()).isEqualTo(6); // at least + 1
		assertThat(PassiveEffects.unarmedStrike(owner.build()).toHitBonus()).isEqualTo(5); // not a weapon
	}

	@ParameterizedTest(name = "armor {0}: + {1}")
	@CsvSource({ "MEDIUM, 3", "HEAVY, 0" })
	void rageAddsToMeleeStrengthDamage(ArmorCategory armor, int bonus) {
		Owner owner = new Owner().effects("RAGE").value(ClassLevelValue.RAGE_DAMAGE_BONUS, 3).armor(armor)
				.modifier(AbilityKey.STR, 3);

		PassiveEffects.AttackValues values = PassiveEffects.weaponAttack(owner.build(), longsword(0));

		assertThat(values.damage().bonus()).isEqualTo(3 + bonus);
		assertThat(values.versatileDamage().bonus()).isEqualTo(3 + bonus);
		assertThat(PassiveEffects.unarmedStrike(owner.build()).damage().bonus()).isEqualTo(4 + bonus);
	}

	@Test
	void rageDoesNotAddToRangedOrDexterityAttacks() {
		Owner owner = new Owner().effects("RAGE").value(ClassLevelValue.RAGE_DAMAGE_BONUS, 2).modifier(AbilityKey.DEX, 3);
		PassiveEffects.Weapon rapier = new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.DEX, true, 1, Die.D8,
				null, 0, Set.of(WeaponProperty.FINESSE), false);

		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).damage().bonus()).isEqualTo(3);
		assertThat(PassiveEffects.weaponAttack(owner.build(), rapier).damage().bonus()).isEqualTo(3);
	}

	@Test
	void criticalExtraDiceInMeleeOnly() {
		Owner owner = new Owner().features("brutal-critical", "savage-attacks")
				.value(ClassLevelValue.BRUTAL_CRITICAL_DICE, 2);

		assertThat(PassiveEffects.weaponAttack(owner.build(), greatsword()).criticalExtraDice()).isEqualTo(3);
		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).criticalExtraDice()).isZero();
		assertThat(PassiveEffects.unarmedStrike(owner.build()).criticalExtraDice()).isZero(); // no weapon die
	}

	@Test
	void sneakAttackWithFinesseOrRangedWeapons() {
		Owner owner = new Owner().features("sneak-attack").value(ClassLevelValue.SNEAK_ATTACK_DICE, 3);
		PassiveEffects.Weapon dagger = new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.DEX, true, 1, Die.D4,
				null, 0, Set.of(WeaponProperty.FINESSE, WeaponProperty.LIGHT), false);
		PassiveEffects.ExtraDamage sneak = new PassiveEffects.ExtraDamage("sneak-attack", dice(3, Die.D6, 0), null);

		assertThat(PassiveEffects.weaponAttack(owner.build(), dagger).oncePerTurnDamage()).containsExactly(sneak);
		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).oncePerTurnDamage()).containsExactly(sneak);
		assertThat(PassiveEffects.weaponAttack(owner.build(), longsword(0)).oncePerTurnDamage()).isEmpty();
		assertThat(PassiveEffects.unarmedStrike(owner.build()).oncePerTurnDamage()).isEmpty();
	}

	@ParameterizedTest(name = "level {0}: {1}d8 radiant")
	@CsvSource({ "8, 1", "14, 2" })
	void divineStrikeOnWeaponAttacks(int level, int count) {
		Owner owner = new Owner().features("divine-strike").level(level);
		PassiveEffects.ExtraDamage strike = new PassiveEffects.ExtraDamage("divine-strike", dice(count, Die.D8, 0),
				DamageType.RADIANT);

		assertThat(PassiveEffects.weaponAttack(owner.build(), longsword(0)).oncePerTurnDamage()).containsExactly(strike);
		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).oncePerTurnDamage()).containsExactly(strike);
		assertThat(PassiveEffects.unarmedStrike(owner.build()).oncePerTurnDamage()).isEmpty();
	}

	@Test
	void improvedDivineSmiteOnEveryMeleeWeaponHit() {
		Owner owner = new Owner().features("improved-divine-smite");
		PassiveEffects.ExtraDamage smite = new PassiveEffects.ExtraDamage("improved-divine-smite", dice(1, Die.D8, 0),
				DamageType.RADIANT);

		assertThat(PassiveEffects.weaponAttack(owner.build(), longsword(0)).extraDamage()).containsExactly(smite);
		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).extraDamage()).isEmpty();
		assertThat(PassiveEffects.unarmedStrike(owner.build()).extraDamage()).isEmpty();
	}

	// ---------- bonus action ----------

	@Test
	void secondLightWeaponWithoutPositiveModifier() {
		Owner owner = new Owner().modifier(AbilityKey.STR, 3);

		assertThat(PassiveEffects.weaponAttack(owner.build(), shortsword(1)).bonusActionDamage())
				.isEqualTo(dice(1, Die.D6, 1)); // only the magic bonus
		assertThat(PassiveEffects.weaponAttack(owner.build(), longsword(0)).bonusActionDamage()).isNull();
		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).bonusActionDamage()).isNull();
	}

	@Test
	void aNegativeModifierStaysOnTheSecondWeapon() {
		Owner owner = new Owner().modifier(AbilityKey.STR, -1);

		assertThat(PassiveEffects.weaponAttack(owner.build(), shortsword(0)).bonusActionDamage())
				.isEqualTo(dice(1, Die.D6, -1));
	}

	@Test
	void twoWeaponFightingAddsTheModifier() {
		Owner owner = new Owner().features("ranger-fighting-style-two-weapon-fighting").modifier(AbilityKey.STR, 3);

		assertThat(PassiveEffects.weaponAttack(owner.build(), shortsword(0)).bonusActionDamage())
				.isEqualTo(dice(1, Die.D6, 3));
	}

	@Test
	void frenzyGivesEveryMeleeAttackWithTheBonusAction() {
		Owner owner = new Owner().effects("RAGE", "FRENZY").value(ClassLevelValue.RAGE_DAMAGE_BONUS, 2)
				.modifier(AbilityKey.STR, 3);

		assertThat(PassiveEffects.weaponAttack(owner.build(), greatsword()).bonusActionDamage())
				.isEqualTo(dice(2, Die.D6, 5));
		assertThat(PassiveEffects.unarmedStrike(owner.build()).bonusActionDamage()).isEqualTo(dice(0, null, 6));
		assertThat(PassiveEffects.weaponAttack(owner.build(), longbow()).bonusActionDamage()).isNull();
	}

	// ---------- unarmed strike and Martial Arts ----------

	@Test
	void unarmedStrikeWithoutMartialArts() {
		PassiveEffects.AttackValues values = PassiveEffects.unarmedStrike(
				new Owner().modifier(AbilityKey.STR, 2).modifier(AbilityKey.DEX, 4).build());

		assertThat(values).isEqualTo(new PassiveEffects.AttackValues(4, dice(0, null, 3), null, 0, List.of(), List.of(),
				null));
	}

	@Test
	void martialArtsUsesTheBetterAbilityAndTheDie() {
		Owner owner = monk().modifier(AbilityKey.STR, 1).modifier(AbilityKey.DEX, 4);

		PassiveEffects.AttackValues values = PassiveEffects.unarmedStrike(owner.build());

		assertThat(values.toHitBonus()).isEqualTo(7); // DEX + 4, proficiency + 3 at 5th level
		assertThat(values.damage()).isEqualTo(dice(1, Die.D6, 4));
		assertThat(values.bonusActionDamage()).isEqualTo(dice(1, Die.D6, 4));
	}

	@ParameterizedTest(name = "armor {0}, shield {1}: no Martial Arts")
	@CsvSource({ "LIGHT, false", "NONE, true" })
	void martialArtsOnlyWithoutArmorAndShield(ArmorCategory armor, boolean shield) {
		Owner owner = monk().modifier(AbilityKey.STR, 1).modifier(AbilityKey.DEX, 4).armor(armor).shield(shield);

		PassiveEffects.AttackValues values = PassiveEffects.unarmedStrike(owner.build());

		assertThat(values.damage()).isEqualTo(dice(0, null, 2));
		assertThat(values.bonusActionDamage()).isNull();
	}

	@Test
	void monkWeaponsUseTheLargerDie() {
		PassiveEffects.Weapon dagger = new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.DEX, true, 1, Die.D4,
				null, 0, Set.of(WeaponProperty.FINESSE, WeaponProperty.LIGHT), true);
		PassiveEffects.Weapon quarterstaff = new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D6,
				Die.D8, 0, Set.of(WeaponProperty.VERSATILE), true);
		PassiveEffects.Weapon notMonk = new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.DEX, true, 1, Die.D4,
				null, 0, Set.of(WeaponProperty.FINESSE), false);
		PassiveEffects.Owner owner = monk().build(); // d6

		assertThat(PassiveEffects.weaponAttack(owner, dagger).damage().die()).isEqualTo(Die.D6);
		assertThat(PassiveEffects.weaponAttack(owner, quarterstaff).damage().die()).isEqualTo(Die.D6);
		assertThat(PassiveEffects.weaponAttack(owner, notMonk).damage().die()).isEqualTo(Die.D4);
	}

	@Test
	void criticalExtraDiceWithTheMartialArtsDie() {
		Owner owner = monk().features("martial-arts", "savage-attacks");

		assertThat(PassiveEffects.unarmedStrike(owner.build()).criticalExtraDice()).isEqualTo(1);
	}

	// ---------- helpers ----------

	private static PassiveEffects.Weapon longsword(int magicBonus) {
		return new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D8, Die.D10, magicBonus,
				Set.of(WeaponProperty.VERSATILE), false);
	}

	private static PassiveEffects.Weapon greatsword() {
		return new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.STR, true, 2, Die.D6, null, 0,
				Set.of(WeaponProperty.HEAVY, WeaponProperty.TWO_HANDED), false);
	}

	private static PassiveEffects.Weapon shortsword(int magicBonus) {
		return new PassiveEffects.Weapon(AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D6, null, magicBonus,
				Set.of(WeaponProperty.FINESSE, WeaponProperty.LIGHT), false);
	}

	private static PassiveEffects.Weapon longbow() {
		return new PassiveEffects.Weapon(AttackKind.RANGED, AbilityKey.DEX, true, 1, Die.D8, null, 0,
				Set.of(WeaponProperty.AMMUNITION, WeaponProperty.HEAVY, WeaponProperty.TWO_HANDED), false);
	}

	private static Owner monk() {
		return new Owner().features("martial-arts").value(ClassLevelValue.MARTIAL_ARTS_DIE, 6).level(5);
	}

	private static SpellCastRules.Dice dice(int count, Die die, int bonus) {
		return new SpellCastRules.Dice(count, die, bonus);
	}

	/** Builder of the owner: 1st level human, no armor, conscious, every modifier 0. */
	private static final class Owner {

		private Set<String> features = Set.of();
		private int level = 1;
		private final Map<AbilityKey, Integer> modifiers = new EnumMap<>(AbilityKey.class);
		private final Map<ClassLevelValue, OptionalInt> values = new EnumMap<>(ClassLevelValue.class);
		private Set<String> effects = Set.of();
		private Set<FeatureChoice> choices = Set.of();
		private Race race = Race.HUMAN;
		private ArmorCategory armor = ArmorCategory.NONE;
		private boolean shield;
		private boolean conscious = true;

		Owner() {
			Arrays.stream(AbilityKey.values()).forEach(ability -> modifiers.put(ability, 0));
		}

		Owner features(String... keys) {
			features = Set.of(keys);
			return this;
		}

		Owner level(int newLevel) {
			level = newLevel;
			return this;
		}

		Owner modifier(AbilityKey ability, int modifier) {
			modifiers.put(ability, modifier);
			return this;
		}

		Owner value(ClassLevelValue key, int value) {
			values.put(key, OptionalInt.of(value));
			return this;
		}

		Owner effects(String... keys) {
			effects = Set.of(keys);
			return this;
		}

		Owner choices(FeatureChoice... newChoices) {
			choices = Set.of(newChoices);
			return this;
		}

		Owner race(Race newRace) {
			race = newRace;
			return this;
		}

		Owner armor(ArmorCategory newArmor) {
			armor = newArmor;
			return this;
		}

		Owner shield(boolean newShield) {
			shield = newShield;
			return this;
		}

		Owner conscious(boolean newConscious) {
			conscious = newConscious;
			return this;
		}

		PassiveEffects.Owner build() {
			return new PassiveEffects.Owner(features, level, modifiers::get, new CatalogLevelValues(values, Map.of()),
					effects, choices, race, null, armor, shield, conscious);
		}
	}
}
