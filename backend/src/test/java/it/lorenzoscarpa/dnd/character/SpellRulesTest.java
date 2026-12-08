package it.lorenzoscarpa.dnd.character;

import static it.lorenzoscarpa.dnd.character.CharacterClass.BARD;
import static it.lorenzoscarpa.dnd.character.CharacterClass.CLERIC;
import static it.lorenzoscarpa.dnd.character.CharacterClass.FIGHTER;
import static it.lorenzoscarpa.dnd.character.CharacterClass.PALADIN;
import static it.lorenzoscarpa.dnd.character.CharacterClass.SORCERER;
import static it.lorenzoscarpa.dnd.character.CharacterClass.WARLOCK;
import static it.lorenzoscarpa.dnd.character.CharacterClass.WIZARD;
import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.CatalogSpellcasting;
import it.lorenzoscarpa.dnd.srd.CatalogSubclassSpell;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Rule "Incantesimi del personaggio" of docs/domain.md and the spells always prepared, on a small
 * catalog written by hand (the real one is checked in CharacterSrdServiceTest). Rows of the class
 * tables copied from the SRD.
 */
class SpellRulesTest {

	// SRD class tables: cantrips known, spells known, slots of levels 1–9
	private static final CatalogSpellcasting WIZARD_1 = table(3, null, 2);
	private static final CatalogSpellcasting WIZARD_5 = table(4, null, 4, 3, 2);
	private static final CatalogSpellcasting SORCERER_1 = table(4, 2, 2);
	private static final CatalogSpellcasting WARLOCK_5 = table(3, 6, 0, 0, 2);
	private static final CatalogSpellcasting PALADIN_1 = table(null, null);
	private static final CatalogSpellcasting PALADIN_2 = table(null, null, 2);
	private static final CatalogSpellcasting BARD_10 = table(4, 14, 4, 3, 3, 3, 2);
	private static final CatalogSpellcasting BARD_6 = table(3, 9, 4, 3, 3);

	private static final CatalogSpell FIRE_BOLT = spell("fire-bolt", 0, WIZARD, SORCERER);
	private static final CatalogSpell LIGHT = spell("light", 0, WIZARD, SORCERER, BARD, CLERIC);
	private static final CatalogSpell MAGE_HAND = spell("mage-hand", 0, WIZARD, SORCERER, BARD, WARLOCK);
	private static final CatalogSpell PRESTIDIGITATION = spell("prestidigitation", 0, WIZARD, SORCERER, WARLOCK);
	private static final CatalogSpell RAY_OF_FROST = spell("ray-of-frost", 0, WIZARD, SORCERER);
	private static final CatalogSpell SHIELD = spell("shield", 1, WIZARD, SORCERER);
	private static final CatalogSpell MAGIC_MISSILE = spell("magic-missile", 1, WIZARD, SORCERER);
	private static final CatalogSpell SLEEP = spell("sleep", 1, WIZARD, SORCERER, BARD);
	private static final CatalogSpell BLESS = spell("bless", 1, CLERIC, PALADIN);
	private static final CatalogSpell CURE_WOUNDS = spell("cure-wounds", 1, CLERIC, PALADIN, BARD);
	private static final CatalogSpell BURNING_HANDS = spell("burning-hands", 1, WIZARD, SORCERER);
	private static final CatalogSpell FIREBALL = spell("fireball", 3, WIZARD, SORCERER);
	private static final CatalogSpell HEX = spell("hex", 1, WARLOCK);
	private static final CatalogSpell SPIRITUAL_WEAPON = spell("spiritual-weapon", 2, CLERIC);
	private static final CatalogSpell HOLD_PERSON = spell("hold-person", 2, BARD, CLERIC, WIZARD);
	private static final CatalogSpell WISH = spell("wish", 9, WIZARD, SORCERER);

	private static final Map<String, CatalogSpell> CATALOG = Stream.of(FIRE_BOLT, LIGHT, MAGE_HAND, PRESTIDIGITATION, RAY_OF_FROST,
			SHIELD, MAGIC_MISSILE, SLEEP, BLESS, CURE_WOUNDS, BURNING_HANDS, FIREBALL, HEX, SPIRITUAL_WEAPON,
			HOLD_PERSON, WISH)
			.collect(Collectors.toMap(CatalogSpell::key, Function.identity()));

	/** Fiend expanded list: burning hands from level 1, fireball from level 5. */
	private static final List<CatalogSubclassSpell> FIEND = List.of(
			new CatalogSubclassSpell(BURNING_HANDS, 1, null),
			new CatalogSubclassSpell(FIREBALL, 5, null));

	/** Life domain: bless and cure wounds from level 1, spiritual weapon from level 3. */
	private static final List<CatalogSubclassSpell> LIFE = List.of(
			new CatalogSubclassSpell(BLESS, 1, null),
			new CatalogSubclassSpell(CURE_WOUNDS, 1, null),
			new CatalogSubclassSpell(SPIRITUAL_WEAPON, 3, null));

	/** Land: hold person for two terrains, spiritual weapon for one (made up, to test the terrain). */
	private static final List<CatalogSubclassSpell> LAND = List.of(
			new CatalogSubclassSpell(HOLD_PERSON, 3, "circle-of-the-land-arctic"),
			new CatalogSubclassSpell(HOLD_PERSON, 3, "circle-of-the-land-mountain"),
			new CatalogSubclassSpell(SPIRITUAL_WEAPON, 3, "circle-of-the-land-forest"));

	// ---------- class tables ----------

	@ParameterizedTest
	@EnumSource(CharacterClass.class)
	void classesThatPrepareTheirSpells(CharacterClass characterClass) {
		assertThat(SpellRules.preparesSpells(characterClass))
				.isEqualTo(Set.of(CLERIC, CharacterClass.DRUID, PALADIN, WIZARD).contains(characterClass));
	}

	@Test
	void maxSpellLevelIsTheHighestLevelWithSlots() {
		assertThat(SpellRules.maxSpellLevel(WIZARD_1)).isEqualTo(1);
		assertThat(SpellRules.maxSpellLevel(WIZARD_5)).isEqualTo(3);
		assertThat(SpellRules.maxSpellLevel(WARLOCK_5)).isEqualTo(3); // the pact slots
		assertThat(SpellRules.maxSpellLevel(PALADIN_1)).isZero();
	}

	@ParameterizedTest(name = "{0} level {1}, modifier {2}: {3}")
	@CsvSource({
			"CLERIC, 1, 3, 4",
			"WIZARD, 5, 4, 9",
			"WIZARD, 1, -1, 1", // 0, at least 1
			"WIZARD, 1, -3, 1",
			"PALADIN, 5, 3, 5", // half level, rounded down
			"PALADIN, 2, 0, 1",
			"PALADIN, 3, -1, 1" })
	void maxPrepared(CharacterClass characterClass, int level, int modifier, int expected) {
		assertThat(SpellRules.maxPrepared(characterClass, level, modifier)).isEqualTo(expected);
	}

	@ParameterizedTest(name = "{0} {1} level {2}: {3}")
	@CsvSource({
			"BARD, , 9, 0",
			"BARD, , 10, 2",
			"BARD, , 13, 2",
			"BARD, , 14, 4",
			"BARD, , 18, 6",
			"BARD, LORE, 5, 0",
			"BARD, LORE, 6, 2",
			"BARD, LORE, 10, 4",
			"BARD, LORE, 20, 8",
			"WIZARD, EVOCATION, 20, 0" })
	void magicalSecrets(CharacterClass characterClass, Subclass subclass, int level, int expected) {
		assertThat(SpellRules.magicalSecrets(characterClass, subclass, level)).isEqualTo(expected);
	}

	@Test
	void additionalMagicalSecretsDoNotCountAgainstTheKnownSpells() {
		assertThat(SpellRules.maxKnown(BARD_6, null, 6)).isEqualTo(9);
		assertThat(SpellRules.maxKnown(BARD_6, Subclass.LORE, 6)).isEqualTo(11);
		assertThat(SpellRules.maxKnown(table(3, 8, 4, 3, 2), Subclass.LORE, 5)).isEqualTo(8);
		assertThat(SpellRules.maxKnown(WIZARD_5, null, 5)).isNull();
	}

	// ---------- always prepared ----------

	@Test
	void domainSpellsFromTheirLevel() {
		assertThat(SpellRules.alwaysPrepared(Subclass.LIFE, 2, LIFE, Set.of())).containsExactly(BLESS, CURE_WOUNDS);
		assertThat(SpellRules.alwaysPrepared(Subclass.LIFE, 3, LIFE, Set.of()))
				.containsExactly(BLESS, CURE_WOUNDS, SPIRITUAL_WEAPON);
	}

	@Test
	void circleSpellsOnlyForTheChosenTerrainAndOnce() {
		assertThat(SpellRules.alwaysPrepared(Subclass.LAND, 3, LAND, Set.of())).isEmpty();
		assertThat(SpellRules.alwaysPrepared(Subclass.LAND, 3, LAND, Set.of("circle-of-the-land-arctic")))
				.containsExactly(HOLD_PERSON);
		assertThat(SpellRules.alwaysPrepared(Subclass.LAND, 3, LAND,
				Set.of("circle-of-the-land-arctic", "circle-of-the-land-mountain"))).containsExactly(HOLD_PERSON);
		assertThat(SpellRules.alwaysPrepared(Subclass.LAND, 2, LAND, Set.of("circle-of-the-land-arctic"))).isEmpty();
	}

	@Test
	void anExpandedListIsNotAlwaysPrepared() {
		assertThat(SpellRules.alwaysPrepared(Subclass.FIEND, 20, FIEND, Set.of())).isEmpty();
		assertThat(SpellRules.alwaysPrepared(null, 20, List.of(), Set.of())).isEmpty();
	}

	// ---------- prepared ----------

	@Test
	void preparedIsKeptOnlyForLevelledSpellsOfPreparingClasses() {
		List<CharacterSpell> sent = List.of(
				new CharacterSpell("shield", true),
				new CharacterSpell("magic-missile", false),
				new CharacterSpell("fire-bolt", true),
				new CharacterSpell("unknown-spell", true));

		assertThat(SpellRules.normalize(sent, WIZARD, CATALOG)).containsExactly(
				new CharacterSpell("shield", true),
				new CharacterSpell("magic-missile", false),
				new CharacterSpell("fire-bolt", false),
				new CharacterSpell("unknown-spell", false));
		assertThat(SpellRules.normalize(sent, SORCERER, CATALOG)).extracting(CharacterSpell::prepared)
				.containsOnly(false);
	}

	// ---------- check: who has spells ----------

	@Test
	void noSpellsIsAlwaysValid() {
		assertThat(SpellRules.check(List.of(), FIGHTER, null, 1, 0, Optional.empty(), CATALOG, List.of(), Set.of()))
				.isEmpty();
	}

	@Test
	void classWithoutSpellsAtThisLevel() {
		assertThat(SpellRules.check(spells("light"), FIGHTER, null, 5, 0, Optional.empty(), CATALOG, List.of(),
				Set.of())).containsExactly(new InvalidField("spells", "FIGHTER has no spells at level 5"));
		assertThat(check(PALADIN, 1, PALADIN_1, spells("bless"))).containsExactly(
				new InvalidField("spells", "PALADIN has no spells at level 1"));
		assertThat(check(PALADIN, 2, PALADIN_2, spells("bless"))).isEmpty();
	}

	// ---------- check: each spell ----------

	@Test
	void repeatedAndUnknownSpells() {
		assertThat(check(WIZARD, 1, WIZARD_1, spells("shield", "vorpal-bolt", "shield"))).containsExactly(
				new InvalidField("spells[1].spell", "is not an SRD spell"),
				new InvalidField("spells[2].spell", "is repeated"));
	}

	@Test
	void cantripsOnlyForClassesThatHaveThem() {
		assertThat(check(PALADIN, 2, PALADIN_2, spells("light"))).containsExactly(
				new InvalidField("spells[0].spell", "PALADIN has no cantrips"),
				new InvalidField("spells[0].spell", "is not in the PALADIN spell list"));
	}

	@Test
	void spellLevelUpToTheHighestSlot() {
		assertThat(check(WIZARD, 5, WIZARD_5, spells("fireball"))).isEmpty();
		assertThat(check(WIZARD, 5, WIZARD_5, spells("wish"))).containsExactly(
				new InvalidField("spells[0].spell", "is above the highest spell level available at level 5: 3"));
		assertThat(check(WIZARD, 1, WIZARD_1, spells("fireball"))).containsExactly(
				new InvalidField("spells[0].spell", "is above the highest spell level available at level 1: 1"));
	}

	@Test
	void spellsOfAnotherListAreRejected() {
		assertThat(check(WIZARD, 1, WIZARD_1, spells("shield", "bless"))).containsExactly(
				new InvalidField("spells[1].spell", "is not in the WIZARD spell list"));
	}

	@Test
	void fiendExpandedListIsAccepted() {
		assertThat(SpellRules.check(spells("burning-hands", "fireball", "hex"), WARLOCK, Subclass.FIEND, 5, 3,
				Optional.of(WARLOCK_5), CATALOG, FIEND, Set.of())).isEmpty();
		assertThat(SpellRules.check(spells("burning-hands"), WARLOCK, null, 5, 3, Optional.of(WARLOCK_5), CATALOG,
				List.of(), Set.of())).containsExactly(
						new InvalidField("spells[0].spell", "is not in the WARLOCK spell list"));
	}

	@Test
	void alwaysPreparedSpellsAreNotSent() {
		assertThat(SpellRules.check(spells("bless", "spiritual-weapon"), CLERIC, Subclass.LIFE, 3, 3,
				Optional.of(table(3, null, 4, 2)), CATALOG, LIFE, Set.of("bless", "cure-wounds", "spiritual-weapon")))
				.containsExactly(
						new InvalidField("spells[0].spell", "is always prepared by the subclass"),
						new InvalidField("spells[1].spell", "is always prepared by the subclass"));
	}

	@Test
	void magicalSecretsAllowSomeSpellsFromOtherLists() {
		// Bard 10: 2 spells from other lists (shield, fireball); bless is the third.
		assertThat(check(BARD, 10, BARD_10, spells("sleep", "shield", "fireball"))).isEmpty();
		assertThat(check(BARD, 10, BARD_10, spells("sleep", "shield", "fireball", "bless"))).containsExactly(
				new InvalidField("spells[3].spell",
						"is not in the BARD spell list and Magical Secrets allow 2 spells from other lists"));
		assertThat(check(BARD, 9, table(3, 12, 4, 3, 3, 3, 1), spells("shield"))).containsExactly(
				new InvalidField("spells[0].spell", "is not in the BARD spell list"));
	}

	// ---------- check: limits ----------

	@Test
	void cantripsUpToTheTable() {
		assertThat(check(WIZARD, 1, WIZARD_1, spells("fire-bolt", "light", "mage-hand"))).isEmpty();
		assertThat(check(WIZARD, 1, WIZARD_1, spells("fire-bolt", "light", "mage-hand", "prestidigitation")))
				.containsExactly(new InvalidField("spells", "allows at most 3 cantrips at level 1"));
	}

	@Test
	void knownSpellsUpToTheTable() {
		assertThat(check(SORCERER, 1, SORCERER_1, spells("shield", "magic-missile", "fire-bolt"))).isEmpty();
		assertThat(check(SORCERER, 1, SORCERER_1, spells("shield", "magic-missile", "sleep"))).containsExactly(
				new InvalidField("spells", "allows at most 2 known spells at level 1"));
	}

	/** Wizard level 1, INT +1: any number of spells in the spellbook, 2 prepared. */
	@Test
	void preparedSpellsUpToTheLimitAndTheSpellbookWithout() {
		List<CharacterSpell> spellbook = new ArrayList<>(List.of(
				new CharacterSpell("shield", true),
				new CharacterSpell("magic-missile", true),
				new CharacterSpell("sleep", false),
				new CharacterSpell("burning-hands", false)));
		assertThat(SpellRules.check(spellbook, WIZARD, null, 1, 1, Optional.of(WIZARD_1), CATALOG, List.of(),
				Set.of())).isEmpty();

		spellbook.set(2, new CharacterSpell("sleep", true));
		assertThat(SpellRules.check(spellbook, WIZARD, null, 1, 1, Optional.of(WIZARD_1), CATALOG, List.of(),
				Set.of())).containsExactly(new InvalidField("spells", "allows at most 2 prepared spells at level 1"));
	}

	@Test
	void everyErrorIsReported() {
		assertThat(check(SORCERER, 1, SORCERER_1,
				spells("fire-bolt", "light", "mage-hand", "prestidigitation", "ray-of-frost", "bless", "shield",
						"fireball")))
				.containsExactly(
						new InvalidField("spells[5].spell", "is not in the SORCERER spell list"),
						new InvalidField("spells[7].spell",
								"is above the highest spell level available at level 1: 1"),
						new InvalidField("spells", "allows at most 4 cantrips at level 1"),
						new InvalidField("spells", "allows at most 2 known spells at level 1"));
	}

	// ---------- helpers ----------

	/** Not prepared: the tests about prepared spells build the list themselves. */
	private static List<CharacterSpell> spells(String... keys) {
		return Stream.of(keys).map(key -> new CharacterSpell(key, false)).toList();
	}

	/** Without subclass and with modifier +3. */
	private static List<InvalidField> check(CharacterClass characterClass, int level, CatalogSpellcasting table,
			List<CharacterSpell> spells) {
		return SpellRules.check(spells, characterClass, null, level, 3, Optional.of(table), CATALOG, List.of(),
				Set.of());
	}

	private static CatalogSpellcasting table(Integer cantrips, Integer known, int... slots) {
		List<Integer> nine = IntStream.range(0, 9).map(i -> i < slots.length ? slots[i] : 0).boxed().toList();
		return new CatalogSpellcasting(cantrips, known, nine);
	}

	private static CatalogSpell spell(String key, int level, CharacterClass... classes) {
		return new CatalogSpell(key, key, level, Set.of(classes));
	}
}
