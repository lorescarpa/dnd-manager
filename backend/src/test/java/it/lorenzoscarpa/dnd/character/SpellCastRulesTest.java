package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.character.SpellCastRules.Cast;
import it.lorenzoscarpa.dnd.character.SpellCastRules.Caster;
import it.lorenzoscarpa.dnd.character.SpellCastRules.Damage;
import it.lorenzoscarpa.dnd.character.SpellCastRules.Dice;
import it.lorenzoscarpa.dnd.character.SpellCastRules.Effect;
import it.lorenzoscarpa.dnd.character.SpellSlotRules.PactSlots;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.CatalogSpellDetails;
import it.lorenzoscarpa.dnd.srd.CatalogSpellDice;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Casting a spell (docs/domain.md, "Incantesimi") on spells written by hand; the real catalog is
 * used in SpellCastServiceTest. A level 5 wizard unless the test says otherwise.
 */
class SpellCastRulesTest {

	private static final List<Integer> WIZARD_5_SLOTS = List.of(4, 3, 2, 0, 0, 0, 0, 0, 0);

	private static final CatalogSpellDetails FIRE_BOLT = details("fire-bolt", 0, false, false, AttackKind.RANGED,
			null, damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.CHARACTER, 1, 1, Die.D10),
			damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.CHARACTER, 5, 2, Die.D10),
			damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.CHARACTER, 11, 3, Die.D10),
			damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.CHARACTER, 17, 4, Die.D10));
	private static final CatalogSpellDetails MAGIC_MISSILE = details("magic-missile", 1, false, false, null, null);
	private static final CatalogSpellDetails DETECT_MAGIC = details("detect-magic", 1, true, true, null, null);
	private static final CatalogSpellDetails HOLD_PERSON = details("hold-person", 2, false, true, null,
			AbilityKey.WIS);
	private static final CatalogSpellDetails FIREBALL = details("fireball", 3, false, false, null, AbilityKey.DEX,
			damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.SLOT, 3, 8, Die.D6),
			damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.SLOT, 4, 9, Die.D6),
			damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.SLOT, 5, 10, Die.D6));
	private static final CatalogSpellDetails WALL_OF_FIRE = details("wall-of-fire", 4, false, true, null,
			AbilityKey.DEX);
	private static final CatalogSpellDetails HEX = details("hex", 1, false, true, null, null);
	private static final CatalogSpellDetails CIRCLE_OF_DEATH = details("circle-of-death", 6, false, false, null,
			AbilityKey.CON);

	// ---------- the request ----------

	@Test
	void slotLevelIsRequiredWithSlotAndAbsentOtherwise() {
		assertThat(SpellCastRules.checkRequest(CastMethod.SLOT, null))
				.containsExactly(new InvalidField("slotLevel", "is required with SLOT"));
		assertThat(SpellCastRules.checkRequest(CastMethod.CANTRIP, 1))
				.containsExactly(new InvalidField("slotLevel", "must be absent with CANTRIP"));
		assertThat(SpellCastRules.checkRequest(CastMethod.SLOT, 3)).isEmpty();
		assertThat(SpellCastRules.checkRequest(CastMethod.RITUAL, null)).isEmpty();
	}

	@Test
	void mysticArcanumHasNoSlotLevel() {
		assertThat(SpellCastRules.checkRequest(CastMethod.MYSTIC_ARCANUM, 6)).containsExactly(
				new InvalidField("slotLevel", "must be absent with MYSTIC_ARCANUM"));
		assertThat(SpellCastRules.checkRequest(CastMethod.MYSTIC_ARCANUM, null)).isEmpty();
	}

	@Test
	void featureOnlyWithTheFeatureMethod() {
		assertThat(SpellCastRules.checkRequest(CastMethod.FEATURE, null)).containsExactly(
				new InvalidField("feature", "is required with FEATURE"));
		assertThat(SpellCastRules.checkRequest(CastMethod.FEATURE, null, "infernal-legacy")).isEmpty();
		assertThat(SpellCastRules.checkRequest(CastMethod.CANTRIP, null, "infernal-legacy")).containsExactly(
				new InvalidField("feature", "must be absent with CANTRIP"));
	}

	// ---------- who can cast ----------

	@Test
	void aDeadCharacterCannotCast() {
		Caster dead = new CasterBuilder().state(new VitalState(0, 0, 0, 3, true)).spell("fire-bolt", false).build();

		expectViolation(dead, FIRE_BOLT, CastMethod.CANTRIP, null, "A dead character cannot cast spells");
	}

	@Test
	void anUnconsciousCharacterCannotCast() {
		Caster at0Hp = new CasterBuilder().state(new VitalState(0, 0, 3, 0, false)).spell("fire-bolt", false).build();
		Caster asleep = new CasterBuilder().conditions(EnumSet.of(Condition.UNCONSCIOUS)).spell("fire-bolt", false)
				.build();

		expectViolation(at0Hp, FIRE_BOLT, CastMethod.CANTRIP, null, "An unconscious character cannot cast spells");
		expectViolation(asleep, FIRE_BOLT, CastMethod.CANTRIP, null, "An unconscious character cannot cast spells");
	}

	/** Decision of this step: only death and unconsciousness stop casting (api.yaml). */
	@ParameterizedTest
	@EnumSource(names = { "INCAPACITATED", "PARALYZED", "PETRIFIED", "STUNNED", "PRONE" })
	void otherConditionsDoNotStopCasting(Condition condition) {
		Caster caster = new CasterBuilder().conditions(EnumSet.of(condition)).spell("fire-bolt", false).build();

		assertThat(SpellCastRules.cast(caster, FIRE_BOLT, CastMethod.CANTRIP, null).castLevel()).isEqualTo(5);
	}

	@Test
	void theSpellMustBeAmongThoseOfTheCharacter() {
		expectViolation(new CasterBuilder().build(), FIRE_BOLT, CastMethod.CANTRIP, null,
				"fire-bolt is not among the spells of the character");
	}

	// ---------- cantrips ----------

	@Test
	void aCantripIsCastAtTheCharacterLevelAndSpendsNothing() {
		Caster caster = new CasterBuilder().spell("fire-bolt", false).build();

		assertThat(SpellCastRules.cast(caster, FIRE_BOLT, CastMethod.CANTRIP, null))
				.isEqualTo(new Cast(5, SpellSlotRules.none(), 0));
	}

	@Test
	void cantripsOnlyWithCantripAndCantripOnlyForCantrips() {
		Caster caster = new CasterBuilder().spell("fire-bolt", false).spell("magic-missile", true).build();

		expectViolation(caster, FIRE_BOLT, CastMethod.SLOT, 1, "fire-bolt is a cantrip: cast it with CANTRIP");
		expectViolation(caster, MAGIC_MISSILE, CastMethod.CANTRIP, null,
				"magic-missile is a level 1 spell: CANTRIP is only for cantrips");
	}

	// ---------- slots ----------

	@Test
	void aSlotIsSpentAtTheChosenLevelEvenAboveTheSpellLevel() {
		Caster caster = new CasterBuilder().spell("magic-missile", true).used(1, 0, 0, 0, 0, 0, 0, 0, 0).build();

		assertThat(SpellCastRules.cast(caster, MAGIC_MISSILE, CastMethod.SLOT, 1))
				.isEqualTo(new Cast(1, List.of(2, 0, 0, 0, 0, 0, 0, 0, 0), 0));
		assertThat(SpellCastRules.cast(caster, MAGIC_MISSILE, CastMethod.SLOT, 3))
				.isEqualTo(new Cast(3, List.of(1, 0, 1, 0, 0, 0, 0, 0, 0), 0));
	}

	@Test
	void theSlotCannotBeBelowTheSpellLevel() {
		Caster caster = new CasterBuilder().spell("fireball", true).build();

		expectViolation(caster, FIREBALL, CastMethod.SLOT, 2,
				"fireball is a level 3 spell: it needs a slot of level 3 or higher");
	}

	@Test
	void theCharacterMustHaveAFreeSlotOfThatLevel() {
		Caster caster = new CasterBuilder().spell("magic-missile", true).used(0, 3, 0, 0, 0, 0, 0, 0, 0).build();

		expectViolation(caster, MAGIC_MISSILE, CastMethod.SLOT, 4, "The character has no level 4 spell slots");
		expectViolation(caster, MAGIC_MISSILE, CastMethod.SLOT, 2, "No level 2 spell slots left: 3 of 3 used");
	}

	@Test
	void aPreparingClassCastsOnlyPreparedSpells() {
		Caster caster = new CasterBuilder().spell("magic-missile", false).build();

		expectViolation(caster, MAGIC_MISSILE, CastMethod.SLOT, 1, "magic-missile is not prepared");
	}

	@Test
	void aClassThatKnowsItsSpellsDoesNotPrepareThem() {
		Caster sorcerer = new CasterBuilder().characterClass(CharacterClass.SORCERER).spell("magic-missile", false)
				.build();

		assertThat(SpellCastRules.cast(sorcerer, MAGIC_MISSILE, CastMethod.SLOT, 1).castLevel()).isEqualTo(1);
	}

	@Test
	void theWarlockHasNoSpellSlotsOnlyPactSlots() {
		expectViolation(warlock5(0), HEX, CastMethod.SLOT, 1, "The character has no level 1 spell slots");
	}

	// ---------- pact slots ----------

	@Test
	void aPactSlotCastsAtThePactLevel() {
		assertThat(SpellCastRules.cast(warlock5(1), HEX, CastMethod.PACT_SLOT, null))
				.isEqualTo(new Cast(3, SpellSlotRules.none(), 2));
	}

	@Test
	void pactSlotsHaveALevelAndALimit() {
		Caster warlock = new CasterBuilder(warlock5(0)).spell("wall-of-fire", false).build();

		expectViolation(warlock, WALL_OF_FIRE, CastMethod.PACT_SLOT, null,
				"wall-of-fire is a level 4 spell, above the pact slot level 3");
		expectViolation(warlock5(2), HEX, CastMethod.PACT_SLOT, null, "No pact slots left: 2 of 2 used");
	}

	@Test
	void onlyTheWarlockHasPactSlots() {
		Caster caster = new CasterBuilder().spell("magic-missile", true).build();

		expectViolation(caster, MAGIC_MISSILE, CastMethod.PACT_SLOT, null, "The character has no pact slots");
	}

	// ---------- rituals ----------

	@Test
	void onlyRitualSpellsCanBeCastAsRituals() {
		Caster caster = new CasterBuilder().spell("magic-missile", true).build();

		expectViolation(caster, MAGIC_MISSILE, CastMethod.RITUAL, null, "magic-missile is not a ritual");
	}

	@Test
	void theWizardCastsRitualsFromTheSpellbookWithoutPreparingThem() {
		Caster caster = new CasterBuilder().spell("detect-magic", false).used(4, 3, 2, 0, 0, 0, 0, 0, 0).build();

		assertThat(SpellCastRules.cast(caster, DETECT_MAGIC, CastMethod.RITUAL, null))
				.isEqualTo(new Cast(1, List.of(4, 3, 2, 0, 0, 0, 0, 0, 0), 0)); // no slot needed
	}

	@ParameterizedTest
	@CsvSource({ "CLERIC, false, false", "CLERIC, true, true", "DRUID, false, false", "DRUID, true, true",
			"BARD, false, true" })
	void clericAndDruidCastPreparedRitualsTheBardKnownOnes(CharacterClass characterClass, boolean prepared,
			boolean allowed) {
		Caster caster = new CasterBuilder().characterClass(characterClass).spell("detect-magic", prepared).build();

		if (allowed) {
			assertThat(SpellCastRules.cast(caster, DETECT_MAGIC, CastMethod.RITUAL, null).castLevel()).isEqualTo(1);
		} else {
			expectViolation(caster, DETECT_MAGIC, CastMethod.RITUAL, null, "detect-magic is not prepared");
		}
	}

	@Test
	void theWarlockCastsRitualsOnlyWithBookOfAncientSecrets() {
		Caster without = new CasterBuilder(warlock5(0)).spell("detect-magic", false).build();
		Caster with = new CasterBuilder(warlock5(0)).spell("detect-magic", false)
				.option(SpellCastRules.BOOK_OF_ANCIENT_SECRETS).build();

		expectViolation(without, DETECT_MAGIC, CastMethod.RITUAL, null,
				"WARLOCK can cast rituals only with the invocation Book of Ancient Secrets");
		assertThat(SpellCastRules.cast(with, DETECT_MAGIC, CastMethod.RITUAL, null))
				.isEqualTo(new Cast(1, SpellSlotRules.none(), 0));
	}

	@ParameterizedTest
	@EnumSource(names = { "SORCERER", "PALADIN", "RANGER" })
	void theOtherClassesCannotCastRituals(CharacterClass characterClass) {
		Caster caster = new CasterBuilder().characterClass(characterClass).spell("detect-magic", false).build();

		expectViolation(caster, DETECT_MAGIC, CastMethod.RITUAL, null,
				characterClass + " cannot cast spells as rituals");
	}

	// ---------- effect ----------

	@ParameterizedTest
	@CsvSource({ "1, 1", "4, 1", "5, 2", "10, 2", "11, 3", "17, 4", "20, 4" })
	void cantripDiceGrowWithTheCharacterLevel(int characterLevel, int dice) {
		Effect effect = SpellCastRules.effect(FIRE_BOLT, characterLevel, characterLevel, 3, 6, 14);

		assertThat(effect.damage()).containsExactly(new Damage(new Dice(dice, Die.D10, 0), DamageType.FIRE));
	}

	@Test
	void anAttackSpellHasTheAttackBonusAndNoSave() {
		Effect effect = SpellCastRules.effect(FIRE_BOLT, 5, 5, 3, 6, 14);

		assertThat(effect.castLevel()).isEqualTo(5);
		assertThat(effect.attack()).isEqualTo(AttackKind.RANGED);
		assertThat(effect.attackBonus()).isEqualTo(6);
		assertThat(effect.saveAbility()).isNull();
		assertThat(effect.saveDc()).isNull();
		assertThat(effect.healing()).isNull();
	}

	@ParameterizedTest
	@CsvSource({ "3, 8", "4, 9", "5, 10" })
	void slotDiceGrowWithTheCastLevel(int castLevel, int dice) {
		Effect effect = SpellCastRules.effect(FIREBALL, castLevel, 9, 3, 7, 15);

		assertThat(effect).isEqualTo(new Effect(castLevel, null, null, AbilityKey.DEX, 15,
				List.of(new Damage(new Dice(dice, Die.D6, 0), DamageType.FIRE)), null));
	}

	@Test
	void healingAddsTheSpellcastingModifierWhenTheSpellSaysSo() {
		CatalogSpellDetails cureWounds = details("cure-wounds", 1, false, false, null, null,
				healing(1, 1, Die.D8, 0, true), healing(2, 2, Die.D8, 0, true), healing(3, 3, Die.D8, 0, true));
		CatalogSpellDetails falseLife = details("false-life", 1, false, false, null, null,
				healing(1, 1, Die.D4, 4, false), healing(2, 1, Die.D4, 9, false));

		assertThat(SpellCastRules.effect(cureWounds, 2, 5, 3, 6, 14).healing()).isEqualTo(new Dice(2, Die.D8, 3));
		assertThat(SpellCastRules.effect(falseLife, 2, 5, 3, 6, 14).healing()).isEqualTo(new Dice(1, Die.D4, 9));
		assertThat(SpellCastRules.effect(falseLife, 2, 5, 3, 6, 14).damage()).isEmpty();
	}

	/** Flame Strike: one entry per damage type, in the order of the SRD data. */
	@Test
	void eachDamageTypeIsAnEntryInPositionOrder() {
		CatalogSpellDetails flameStrike = details("flame-strike", 5, false, false, null, AbilityKey.DEX,
				damage(1, DamageType.RADIANT, CatalogSpellDice.Scaling.SLOT, 5, 4, Die.D6),
				damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.SLOT, 6, 5, Die.D6),
				damage(0, DamageType.FIRE, CatalogSpellDice.Scaling.SLOT, 5, 4, Die.D6));

		assertThat(SpellCastRules.effect(flameStrike, 6, 9, 3, 7, 15).damage()).containsExactly(
				new Damage(new Dice(5, Die.D6, 0), DamageType.FIRE),
				new Damage(new Dice(4, Die.D6, 0), DamageType.RADIANT)); // no row above 5
	}

	@Test
	void damageWhoseTypeTheCasterChoosesHasNoType() {
		CatalogSpellDetails chromaticOrb = details("chromatic-orb", 1, false, false, AttackKind.RANGED, null,
				damage(0, null, CatalogSpellDice.Scaling.SLOT, 1, 3, Die.D8));

		assertThat(SpellCastRules.effect(chromaticOrb, 1, 5, 3, 6, 14).damage())
				.containsExactly(new Damage(new Dice(3, Die.D8, 0), null));
	}

	@Test
	void aSpellWithoutDiceHasNoDamageAndNoHealing() {
		Effect effect = SpellCastRules.effect(HOLD_PERSON, 2, 5, 3, 6, 14);

		assertThat(effect).isEqualTo(new Effect(2, null, null, AbilityKey.WIS, 14, List.of(), null));
	}

	// ---------- Mystic Arcanum and Book of Ancient Secrets ----------

	@Test
	void mysticArcanumCastsAtTheSpellLevelWithoutSlots() {
		Caster warlock = new CasterBuilder(warlock5(0)).spell("circle-of-death", false).build();

		SpellCastRules.Cast cast = SpellCastRules.cast(warlock, CIRCLE_OF_DEATH, CastMethod.MYSTIC_ARCANUM, null);

		assertThat(cast.castLevel()).isEqualTo(6);
		assertThat(cast.slotsUsed()).isEqualTo(SpellSlotRules.none());
		assertThat(cast.pactSlotsUsed()).isZero();
		expectViolation(warlock, HEX, CastMethod.MYSTIC_ARCANUM, null,
				"hex is a level 1 spell: MYSTIC_ARCANUM is only for spells of level 6 to 9");
	}

	@Test
	void aWarlockCastsItsSpellsOfSixthLevelOnlyWithMysticArcanum() {
		Caster warlock = new CasterBuilder(warlock5(0)).spell("circle-of-death", false).build();

		expectViolation(warlock, CIRCLE_OF_DEATH, CastMethod.PACT_SLOT, null,
				"circle-of-death is a level 6 spell: a warlock casts it with MYSTIC_ARCANUM");
		expectViolation(warlock, CIRCLE_OF_DEATH, CastMethod.SLOT, 6,
				"circle-of-death is a level 6 spell: a warlock casts it with MYSTIC_ARCANUM");
	}

	@Test
	void theRitualsOfTheBookOnlyAsRituals() {
		// detect magic is not a warlock spell (no classes in these details)
		Caster warlock = new CasterBuilder(warlock5(0)).spell("detect-magic", false)
				.option(SpellCastRules.BOOK_OF_ANCIENT_SECRETS).build();

		expectViolation(warlock, DETECT_MAGIC, CastMethod.PACT_SLOT, null,
				"detect-magic is a Book of Ancient Secrets ritual: cast it with RITUAL");
		assertThat(SpellCastRules.cast(warlock, DETECT_MAGIC, CastMethod.RITUAL, null).castLevel()).isEqualTo(1);
	}

	// ---------- helpers ----------

	private static void expectViolation(Caster caster, CatalogSpellDetails spell, CastMethod method,
			Integer slotLevel, String message) {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> SpellCastRules.cast(caster, spell, method, slotLevel))
				.withMessage(message);
	}

	/** Level 5 warlock knowing hex: 2 pact slots of level 3. */
	private static Caster warlock5(int pactSlotsUsed) {
		return new CasterBuilder()
				.characterClass(CharacterClass.WARLOCK)
				.maxSlots(SpellSlotRules.none())
				.pactSlots(new PactSlots(3, 2), pactSlotsUsed)
				.spell("hex", false)
				.build();
	}

	private static CatalogSpellDetails details(String key, int level, boolean ritual, boolean concentration,
			AttackKind attackKind, AbilityKey saveAbility, CatalogSpellDice... dice) {
		return new CatalogSpellDetails(new CatalogSpell(key, key, level, Set.of()), null, ritual, concentration,
				attackKind, saveAbility, List.of(dice));
	}

	private static CatalogSpellDice damage(int position, DamageType type, CatalogSpellDice.Scaling scaling,
			int level, int count, Die die) {
		return new CatalogSpellDice(CatalogSpellDice.Effect.DAMAGE, position, type, scaling, level, count, die, 0,
				false);
	}

	private static CatalogSpellDice healing(int level, int count, Die die, int bonus, boolean addsModifier) {
		return new CatalogSpellDice(CatalogSpellDice.Effect.HEALING, 0, null, CatalogSpellDice.Scaling.SLOT, level,
				count, die, bonus, addsModifier);
	}

	/** A conscious level 5 wizard with the slots of the SRD table, none used, unless changed. */
	private static final class CasterBuilder {

		private CharacterClass characterClass = CharacterClass.WIZARD;
		private VitalState state = new VitalState(20, 0, 0, 0, false);
		private Set<Condition> conditions = Set.of();
		private final Map<String, Boolean> spells = new HashMap<>();
		private final Set<String> options = new HashSet<>();
		private List<Integer> maxSlots = WIZARD_5_SLOTS;
		private List<Integer> used = SpellSlotRules.none();
		private Optional<PactSlots> pactSlots = Optional.empty();
		private int pactSlotsUsed;

		CasterBuilder() {
		}

		CasterBuilder(Caster caster) {
			characterClass = caster.characterClass();
			state = caster.state();
			conditions = caster.conditions();
			spells.putAll(caster.spells());
			options.addAll(caster.chosenOptions());
			maxSlots = caster.maxSlots();
			used = caster.slotsUsed();
			pactSlots = caster.pactSlots();
			pactSlotsUsed = caster.pactSlotsUsed();
		}

		CasterBuilder characterClass(CharacterClass value) {
			characterClass = value;
			return this;
		}

		CasterBuilder state(VitalState value) {
			state = value;
			return this;
		}

		CasterBuilder conditions(Set<Condition> value) {
			conditions = value;
			return this;
		}

		CasterBuilder spell(String key, boolean prepared) {
			spells.put(key, prepared);
			return this;
		}

		CasterBuilder option(String key) {
			options.add(key);
			return this;
		}

		CasterBuilder maxSlots(List<Integer> value) {
			maxSlots = value;
			return this;
		}

		CasterBuilder used(Integer... value) {
			used = List.of(value);
			return this;
		}

		CasterBuilder pactSlots(PactSlots value, int usedValue) {
			pactSlots = Optional.of(value);
			pactSlotsUsed = usedValue;
			return this;
		}

		Caster build() {
			return new Caster(characterClass, 5, state, conditions, Map.copyOf(spells), Set.copyOf(options), maxSlots,
					used, pactSlots, pactSlotsUsed);
		}
	}
}
