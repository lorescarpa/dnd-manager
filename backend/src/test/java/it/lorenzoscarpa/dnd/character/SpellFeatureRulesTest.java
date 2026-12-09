package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.CatalogSpellDetails;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SpellFeatureRulesTest {

	/** INT + 4, CHA + 5, the others 0. */
	private static final Map<AbilityKey, Integer> MODIFIERS = Map.of(AbilityKey.INT, 4, AbilityKey.CHA, 5);

	// ---------- blocks ----------

	@Test
	void noSpellsWithRage() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.checkCanCast(Set.of(), Set.of("RAGE", "FRENZY")))
				.withMessage("A raging character cannot cast spells");
	}

	@Test
	void noSpellsInWildShapeWithoutBeastSpells() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.checkCanCast(Set.of(), Set.of("WILD_SHAPE")))
				.withMessage("A character in Wild Shape cannot cast spells without beast-spells");
		assertThatNoException()
				.isThrownBy(() -> SpellFeatureRules.checkCanCast(Set.of("beast-spells"), Set.of("WILD_SHAPE")));
		assertThatNoException().isThrownBy(() -> SpellFeatureRules.checkCanCast(Set.of(), Set.of("SACRED_WEAPON")));
	}

	// ---------- healing ----------

	@Test
	void discipleOfLifeAddsTwoPlusTheCastLevel() {
		SpellCastRules.Effect effect = apply(healing(2, 3), details("cure-wounds", 1, null),
				Set.of("disciple-of-life"));

		assertThat(effect.healing()).isEqualTo(new SpellCastRules.Dice(2, Die.D8, 3 + 2 + 2));
	}

	@Test
	void discipleOfLifeNotWithCantrips() {
		SpellCastRules.Effect effect = apply(healing(1, 0), details("spare-the-dying", 0, null),
				Set.of("disciple-of-life"));

		assertThat(effect.healing()).isEqualTo(new SpellCastRules.Dice(1, Die.D8, 0));
	}

	@Test
	void supremeHealingMaximizesTheDiceBeforeDiscipleOfLife() {
		SpellCastRules.Effect effect = apply(healing(2, 3), details("cure-wounds", 1, null),
				Set.of("supreme-healing", "disciple-of-life"));

		// 2 × 8 + 3, then + 2 + 2
		assertThat(effect.healing()).isEqualTo(new SpellCastRules.Dice(0, null, 23));
	}

	// ---------- damage ----------

	@Test
	void empoweredEvocationOnTheFirstEntryOfEvocationSpells() {
		SpellCastRules.Effect flameStrike = effect(damage(4, DamageType.FIRE), damage(4, DamageType.RADIANT));

		SpellCastRules.Effect evocation = apply(flameStrike, details("flame-strike", 5, "Evocation"),
				Set.of("empowered-evocation"));
		SpellCastRules.Effect necromancy = apply(flameStrike, details("flame-strike", 5, "Necromancy"),
				Set.of("empowered-evocation"));

		assertThat(evocation.damage()).containsExactly(damage(4, DamageType.FIRE, 4), damage(4, DamageType.RADIANT));
		assertThat(necromancy.damage()).isEqualTo(flameStrike.damage());
	}

	@Test
	void elementalAffinityOnTheFirstEntryOfTheAncestorType() {
		SpellCastRules.Effect flameStrike = effect(damage(4, DamageType.RADIANT), damage(4, DamageType.FIRE),
				damage(1, DamageType.FIRE));

		SpellCastRules.Effect red = SpellFeatureRules.apply(flameStrike, details("flame-strike", 5, "Evocation"),
				new SpellFeatureRules.Caster(Set.of("elemental-affinity"), this::modifier, Optional.of(DamageType.FIRE)));
		SpellCastRules.Effect withoutAncestor = apply(flameStrike, details("flame-strike", 5, "Evocation"),
				Set.of("elemental-affinity"));

		assertThat(red.damage()).containsExactly(damage(4, DamageType.RADIANT), damage(4, DamageType.FIRE, 5),
				damage(1, DamageType.FIRE));
		assertThat(withoutAncestor.damage()).isEqualTo(flameStrike.damage());
	}

	@Test
	void agonizingBlastOnEveryBeamOfEldritchBlast() {
		SpellCastRules.Effect beams = effect(damage(1, DamageType.FORCE));

		assertThat(apply(beams, details("eldritch-blast", 0, "Evocation"), Set.of("eldritch-invocation-agonizing-blast"))
				.damage()).containsExactly(new SpellCastRules.Damage(new SpellCastRules.Dice(1, Die.D10, 5),
						DamageType.FORCE));
		assertThat(apply(beams, details("fire-bolt", 0, "Evocation"), Set.of("eldritch-invocation-agonizing-blast"))
				.damage()).isEqualTo(beams.damage());
	}

	@Test
	void withoutFeaturesTheEffectDoesNotChange() {
		SpellCastRules.Effect effect = effect(damage(8, DamageType.FIRE));

		assertThat(apply(effect, details("fireball", 3, "Evocation"), Set.of())).isEqualTo(effect);
	}

	@Test
	void maximumOfAFixedValueIsTheValue() {
		assertThat(SpellFeatureRules.maximum(new SpellCastRules.Dice(0, null, 7)))
				.isEqualTo(new SpellCastRules.Dice(0, null, 7));
		assertThat(SpellFeatureRules.maximum(new SpellCastRules.Dice(3, Die.D6, 1)))
				.isEqualTo(new SpellCastRules.Dice(0, null, 19));
	}

	// ---------- metamagic ----------

	private static final List<ResourceDefinition> POINTS = List.of(
			new ResourceDefinition("SORCERY_POINTS", "Sorcery Points", 5, Recharge.LONG_REST));
	private static final Set<String> CHOSEN = Set.of("metamagic-quickened-spell", "metamagic-twinned-spell",
			"metamagic-empowered-spell");

	@Test
	void metamagicSpendsTheSorceryPoints() {
		assertThat(SpellFeatureRules.metamagic(Set.of(), CHOSEN, 1, 1, POINTS, Map.of())).isEmpty();
		assertThat(SpellFeatureRules.metamagic(Set.of("metamagic-quickened-spell"), CHOSEN, 1, 1, POINTS,
				Map.of("SORCERY_POINTS", 1))).isEqualTo(Map.of("SORCERY_POINTS", 3));
		// Empowered joins another option
		assertThat(SpellFeatureRules.metamagic(Set.of("metamagic-quickened-spell", "metamagic-empowered-spell"),
				CHOSEN, 1, 1, POINTS, Map.of())).isEqualTo(Map.of("SORCERY_POINTS", 3));
	}

	@Test
	void twinnedCostsTheCastLevelAndOneForCantrips() {
		assertThat(SpellFeatureRules.metamagic(Set.of("metamagic-twinned-spell"), CHOSEN, 2, 3, POINTS, Map.of()))
				.isEqualTo(Map.of("SORCERY_POINTS", 3));
		assertThat(SpellFeatureRules.metamagic(Set.of("metamagic-twinned-spell"), CHOSEN, 0, 5, POINTS, Map.of()))
				.isEqualTo(Map.of("SORCERY_POINTS", 1));
	}

	@Test
	void metamagicRules() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.metamagic(Set.of("metamagic-careful-spell"), CHOSEN, 1, 1, POINTS,
						Map.of()))
				.withMessage("The character has not chosen metamagic-careful-spell");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.metamagic(Set.of("metamagic-twinned-spell",
						"metamagic-quickened-spell"), CHOSEN, 1, 1, POINTS, Map.of()))
				.withMessage("Only one metamagic option per spell, besides metamagic-empowered-spell: "
						+ "metamagic-quickened-spell, metamagic-twinned-spell");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.metamagic(Set.of("metamagic-twinned-spell"), CHOSEN, 3, 4, POINTS,
						Map.of("SORCERY_POINTS", 2)))
				.withMessage("Metamagic needs 4 sorcery points: 3 left");
	}

	// ---------- Overchannel ----------

	private static final Set<String> OVERCHANNEL = Set.of("overchannel");

	@Test
	void overchannelHurtsFromTheSecondUse() {
		SpellCastRules.Effect fireball = new SpellCastRules.Effect(4, null, null, AbilityKey.DEX, 15,
				List.of(damage(8, DamageType.FIRE)), null);
		CatalogSpellDetails details = details("fireball", 3, "Evocation");

		assertThat(SpellFeatureRules.overchannel(OVERCHANNEL, details, fireball, Map.of()))
				.isEqualTo(new SpellFeatureRules.Overchannel(1, null));
		// cast at 4th level: 2d12 per level, then 3d12
		assertThat(SpellFeatureRules.overchannel(OVERCHANNEL, details, fireball, Map.of("OVERCHANNEL", 1)))
				.isEqualTo(new SpellFeatureRules.Overchannel(2, new SpellCastRules.Damage(
						new SpellCastRules.Dice(8, Die.D12, 0), DamageType.NECROTIC)));
		assertThat(SpellFeatureRules.overchannel(OVERCHANNEL, details, fireball, Map.of("OVERCHANNEL", 2)).selfDamage())
				.isEqualTo(new SpellCastRules.Damage(new SpellCastRules.Dice(12, Die.D12, 0), DamageType.NECROTIC));
	}

	@Test
	void overchannelRules() {
		SpellCastRules.Effect damage = effect(damage(8, DamageType.FIRE));

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.overchannel(Set.of(), details("fireball", 3, null), damage, Map.of()))
				.withMessage("The character has no overchannel");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.overchannel(OVERCHANNEL, details("fire-bolt", 0, null), damage,
						Map.of()))
				.withMessage("overchannel works with spells of level 1 to 5: fire-bolt is level 0");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.overchannel(OVERCHANNEL, details("chain-lightning", 6, null), damage,
						Map.of()))
				.withMessage("overchannel works with spells of level 1 to 5: chain-lightning is level 6");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellFeatureRules.overchannel(OVERCHANNEL, details("shield", 1, null), healing(0, 0),
						Map.of()))
				.withMessage("overchannel needs a spell that deals damage: shield");
	}

	@Test
	void overchannelMaximizesTheDiceBeforeTheBonuses() {
		SpellCastRules.Effect fireball = effect(damage(8, DamageType.FIRE));

		SpellCastRules.Effect effect = SpellFeatureRules.apply(fireball, details("fireball", 3, "Evocation"),
				new SpellFeatureRules.Caster(Set.of("empowered-evocation"), this::modifier, Optional.empty()), true);

		// 8 × 6 + INT 4
		assertThat(effect.damage()).containsExactly(
				new SpellCastRules.Damage(new SpellCastRules.Dice(0, null, 52), DamageType.FIRE));
	}

	// ---------- helpers ----------

	private int modifier(AbilityKey ability) {
		return MODIFIERS.getOrDefault(ability, 0);
	}

	private SpellCastRules.Effect apply(SpellCastRules.Effect effect, CatalogSpellDetails details, Set<String> features) {
		return SpellFeatureRules.apply(effect, details,
				new SpellFeatureRules.Caster(features, this::modifier, Optional.empty()));
	}

	private static CatalogSpellDetails details(String key, int level, String school) {
		return new CatalogSpellDetails(new CatalogSpell(key, key, level, Set.of()), school, false, false, null, null,
				List.of());
	}

	/** Cast at 2nd level: count d8 + bonus. */
	private static SpellCastRules.Effect healing(int count, int bonus) {
		return new SpellCastRules.Effect(2, null, null, null, null, List.of(), new SpellCastRules.Dice(count, Die.D8, bonus));
	}

	private static SpellCastRules.Effect effect(SpellCastRules.Damage... damage) {
		return new SpellCastRules.Effect(5, null, null, AbilityKey.DEX, 15, List.of(damage), null);
	}

	private static SpellCastRules.Damage damage(int count, DamageType type) {
		return damage(count, type, 0);
	}

	private static SpellCastRules.Damage damage(int count, DamageType type, int bonus) {
		Die die = type == DamageType.FORCE ? Die.D10 : Die.D6;
		return new SpellCastRules.Damage(new SpellCastRules.Dice(count, die, bonus), type);
	}
}
