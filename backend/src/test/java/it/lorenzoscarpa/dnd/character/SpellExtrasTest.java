package it.lorenzoscarpa.dnd.character;

import static it.lorenzoscarpa.dnd.character.CharacterClass.DRUID;
import static it.lorenzoscarpa.dnd.character.CharacterClass.WARLOCK;
import static it.lorenzoscarpa.dnd.character.CharacterClass.WIZARD;
import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.CatalogSpellcasting;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * The spells beyond the class limits (docs/domain.md, "Incantesimi del personaggio"): Circle of the
 * Land, Pact of the Tome, Book of Ancient Secrets, Mystic Arcanum. On a small catalog written by
 * hand, as SpellRulesTest.
 */
class SpellExtrasTest {

	// SRD class tables: cantrips known, spells known, slots of levels 1–9 (pact slots for the warlock)
	private static final CatalogSpellcasting DRUID_2 = table(2, null, 3);
	private static final CatalogSpellcasting WARLOCK_3 = table(2, 4, 0, 2);
	private static final CatalogSpellcasting WARLOCK_11 = table(4, 11, 0, 0, 0, 0, 3);

	private static final Map<String, CatalogSpell> CATALOG = Stream.of(
			spell("druidcraft", 0, DRUID), spell("guidance", 0, DRUID), spell("produce-flame", 0, DRUID),
			spell("eldritch-blast", 0, WARLOCK), spell("mage-hand", 0, WARLOCK, WIZARD),
			spell("fire-bolt", 0, WIZARD), spell("light", 0, WIZARD), spell("ray-of-frost", 0, WIZARD),
			spell("shocking-grasp", 0, WIZARD),
			spell("hex", 1, WARLOCK), spell("detect-magic", 1, WIZARD), spell("find-familiar", 1, WIZARD),
			spell("contact-other-plane", 5, WIZARD, WARLOCK), spell("rarys-telepathic-bond", 5, WIZARD),
			spell("circle-of-death", 6, WARLOCK, WIZARD), spell("eyebite", 6, WARLOCK, WIZARD),
			spell("finger-of-death", 7, WARLOCK, WIZARD))
			.collect(Collectors.toMap(CatalogSpell::key, Function.identity()));

	private static final Set<String> RITUALS = Set.of("detect-magic", "find-familiar", "contact-other-plane",
			"rarys-telepathic-bond");

	// ---------- extras ----------

	@Test
	void extrasFromTheChoicesAndTheClassTable() {
		CatalogLevelValues arcanum = values(Map.of(ClassLevelValue.MYSTIC_ARCANUM_LEVEL_6, 1,
				ClassLevelValue.MYSTIC_ARCANUM_LEVEL_7, 0));

		assertThat(SpellRules.extras(Subclass.LAND, 2, Set.of(), none(), RITUALS))
				.isEqualTo(new SpellRules.Extras(1, 0, Set.of(), Set.of()));
		assertThat(SpellRules.extras(Subclass.LAND, 1, Set.of(), none(), RITUALS)).isEqualTo(SpellRules.Extras.NONE);
		assertThat(SpellRules.extras(null, 11, Set.of("pact-of-the-tome",
				"eldritch-invocation-book-of-ancient-secrets"), arcanum, RITUALS))
				.isEqualTo(new SpellRules.Extras(3, 3, RITUALS, Set.of(6)));
	}

	@ParameterizedTest
	@CsvSource({ "1, 1", "3, 2", "10, 5", "11, 6" })
	void bookRitualsUpToHalfTheLevel(int level, int expected) {
		assertThat(SpellRules.bookRitualMaxLevel(level)).isEqualTo(expected);
	}

	// ---------- Circle of the Land ----------

	@Test
	void theDruidOfTheLandHasOneMoreCantrip() {
		List<CharacterSpell> three = spells("druidcraft", "guidance", "produce-flame");
		SpellRules.Extras land = SpellRules.extras(Subclass.LAND, 2, Set.of(), none(), Set.of());

		assertThat(check(DRUID, Subclass.LAND, 2, DRUID_2, three, land)).isEmpty();
		assertThat(check(DRUID, Subclass.LAND, 2, DRUID_2, three, SpellRules.Extras.NONE))
				.containsExactly(new InvalidField("spells", "allows at most 2 cantrips at level 2"));
	}

	// ---------- Pact of the Tome ----------

	@Test
	void theTomeGivesThreeCantripsOfAnyList() {
		SpellRules.Extras tome = SpellRules.extras(null, 3, Set.of("pact-of-the-tome"), none(), Set.of());

		assertThat(check(WARLOCK, null, 3, WARLOCK_3,
				spells("eldritch-blast", "mage-hand", "fire-bolt", "light", "ray-of-frost"), tome)).isEmpty();
		assertThat(check(WARLOCK, null, 3, WARLOCK_3,
				spells("eldritch-blast", "fire-bolt", "light", "ray-of-frost", "shocking-grasp"), tome))
				.containsExactly(new InvalidField("spells[4].spell", "is not in the WARLOCK spell list"));
	}

	// ---------- Book of Ancient Secrets ----------

	@Test
	void bookRitualsOfAnyListBeyondTheLimits() {
		SpellRules.Extras book = SpellRules.extras(null, 3,
				Set.of("pact-of-the-tome", "eldritch-invocation-book-of-ancient-secrets"), none(), RITUALS);

		// 4 known spells at 3rd level: the rituals do not count
		assertThat(check(WARLOCK, null, 3, WARLOCK_3,
				spells("eldritch-blast", "hex", "detect-magic", "find-familiar"), book)).isEmpty();
		assertThat(check(WARLOCK, null, 3, WARLOCK_3, spells("rarys-telepathic-bond"), book))
				.containsExactly(new InvalidField("spells[0].spell", "is a Book of Ancient Secrets ritual above level 2"));
		// without the invocation they are spells of another list
		assertThat(check(WARLOCK, null, 3, WARLOCK_3, spells("detect-magic"), SpellRules.Extras.NONE))
				.containsExactly(new InvalidField("spells[0].spell", "is not in the WARLOCK spell list"));
	}

	@Test
	void aRitualOfTheWarlockListIsAKnownSpell() {
		SpellRules.Extras book = SpellRules.extras(null, 3,
				Set.of("pact-of-the-tome", "eldritch-invocation-book-of-ancient-secrets"), none(), RITUALS);

		// contact other plane is a warlock spell: above the pact slot level, not a book ritual
		assertThat(check(WARLOCK, null, 3, WARLOCK_3, spells("contact-other-plane"), book)).containsExactly(
				new InvalidField("spells[0].spell", "is above the highest spell level available at level 3: 2"));
	}

	// ---------- Mystic Arcanum ----------

	@Test
	void oneMysticArcanumSpellForEachLevelReached() {
		SpellRules.Extras arcanum = new SpellRules.Extras(0, 0, Set.of(), Set.of(6));

		assertThat(check(WARLOCK, null, 11, WARLOCK_11, spells("eldritch-blast", "circle-of-death"), arcanum))
				.isEmpty();
		assertThat(check(WARLOCK, null, 11, WARLOCK_11, spells("circle-of-death", "eyebite", "finger-of-death"),
				arcanum)).containsExactly(
						new InvalidField("spells[1].spell", "is a second Mystic Arcanum spell of level 6"),
						new InvalidField("spells[2].spell", "is above the highest spell level available at level 11: 5"));
	}

	@Test
	void mysticArcanumSpellsDoNotCountAmongTheKnown() {
		SpellRules.Extras arcanum = new SpellRules.Extras(0, 0, Set.of(), Set.of(6));
		// 4 known spells allowed by this made-up table
		CatalogSpellcasting fourKnown = table(4, 1, 0, 0, 0, 0, 3);

		assertThat(check(WARLOCK, null, 11, fourKnown, spells("hex", "circle-of-death"), arcanum)).isEmpty();
	}

	// ---------- helpers ----------

	private static List<InvalidField> check(CharacterClass characterClass, Subclass subclass, int level,
			CatalogSpellcasting table, List<CharacterSpell> spells, SpellRules.Extras extras) {
		return SpellRules.check(spells, characterClass, subclass, level, 3, Optional.of(table), CATALOG, List.of(),
				Set.of(), extras);
	}

	private static List<CharacterSpell> spells(String... keys) {
		return Stream.of(keys).map(key -> new CharacterSpell(key, false)).toList();
	}

	private static CatalogLevelValues none() {
		return new CatalogLevelValues(Map.of(), Map.of());
	}

	private static CatalogLevelValues values(Map<ClassLevelValue, Integer> values) {
		return new CatalogLevelValues(values.entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, entry -> OptionalInt.of(entry.getValue()))), Map.of());
	}

	private static CatalogSpellcasting table(Integer cantrips, Integer known, int... slots) {
		List<Integer> nine = IntStream.range(0, 9).map(i -> i < slots.length ? slots[i] : 0).boxed().toList();
		return new CatalogSpellcasting(cantrips, known, nine);
	}

	private static CatalogSpell spell(String key, int level, CharacterClass... classes) {
		return new CatalogSpell(key, key, level, Set.of(classes));
	}
}
