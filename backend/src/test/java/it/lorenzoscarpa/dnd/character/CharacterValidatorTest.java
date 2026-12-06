package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Rules across fields of the sheet (docs/domain.md, "Regole"). Pure: no Spring, no database. */
class CharacterValidatorTest {

	@Test
	void validCharacterHasNoErrors() {
		assertThat(CharacterValidator.validate(human())).isEmpty();
	}

	// ---------- subrace and draconic ancestry ----------

	@ParameterizedTest(name = "{0} → {1}")
	@CsvSource({ "DWARF, HILL_DWARF", "ELF, HIGH_ELF", "HALFLING, LIGHTFOOT_HALFLING", "GNOME, ROCK_GNOME" })
	void racesWithASubraceRequireIt(Race race, Subrace subrace) {
		CharacterEntity character = human();
		character.setRace(race);
		assertThat(fields(character)).containsExactly("subrace");

		character.setSubrace(subrace);
		assertThat(fields(character)).isEmpty();
	}

	@Test
	void subraceMustBeTheOneOfTheRace() {
		CharacterEntity character = human();
		character.setRace(Race.DWARF);
		character.setSubrace(Subrace.HIGH_ELF);

		assertThat(CharacterValidator.validate(character))
				.containsExactly(new InvalidField("subrace", "must be HILL_DWARF for DWARF"));
	}

	@ParameterizedTest
	@EnumSource(value = Race.class, names = { "DRAGONBORN", "HALF_ELF", "HALF_ORC", "HUMAN", "TIEFLING" })
	void racesWithoutSubracesRejectIt(Race race) {
		CharacterEntity character = human();
		character.setRace(race);
		character.setDraconicAncestry(race == Race.DRAGONBORN ? DraconicAncestry.RED : null);
		character.setSubrace(Subrace.HILL_DWARF);

		assertThat(fields(character)).containsExactly("subrace");
	}

	@Test
	void dragonbornRequireAnAncestryAndOthersRejectIt() {
		CharacterEntity character = human();
		character.setRace(Race.DRAGONBORN);
		assertThat(CharacterValidator.validate(character))
				.containsExactly(new InvalidField("draconicAncestry", "is required for DRAGONBORN"));

		character.setDraconicAncestry(DraconicAncestry.GOLD);
		assertThat(fields(character)).isEmpty();

		character.setRace(Race.HUMAN);
		assertThat(fields(character)).containsExactly("draconicAncestry");
	}

	// ---------- subclass ----------

	@ParameterizedTest(name = "{0}: {1} from level {2}")
	@CsvSource({
			"CLERIC, LIFE, 1", "SORCERER, DRACONIC, 1", "WARLOCK, FIEND, 1",
			"DRUID, LAND, 2", "WIZARD, EVOCATION, 2",
			"BARBARIAN, BERSERKER, 3", "BARD, LORE, 3", "FIGHTER, CHAMPION, 3", "MONK, OPEN_HAND, 3",
			"PALADIN, DEVOTION, 3", "RANGER, HUNTER, 3", "ROGUE, THIEF, 3"
	})
	void subclassIsAvailableFromTheLevelOfTheClass(CharacterClass characterClass, Subclass subclass, int level) {
		CharacterEntity character = human();
		character.setCharacterClass(characterClass);
		character.setSubclass(subclass);

		character.setLevel(level);
		assertThat(fields(character)).isEmpty();

		if (level > 1) {
			character.setLevel(level - 1);
			assertThat(CharacterValidator.validate(character)).containsExactly(new InvalidField("subclass",
					"is available from level " + level + " for " + characterClass));
		}
	}

	@Test
	void subclassMustBelongToTheClass() {
		CharacterEntity character = human();
		character.setLevel(5);
		character.setSubclass(Subclass.EVOCATION);

		assertThat(CharacterValidator.validate(character))
				.containsExactly(new InvalidField("subclass", "is not a subclass of FIGHTER"));
	}

	@ParameterizedTest
	@EnumSource(CharacterClass.class)
	void customSubclassIsValidForEveryClassWithAName(CharacterClass characterClass) {
		CharacterEntity character = human();
		character.setCharacterClass(characterClass);
		character.setLevel(3);
		character.setSubclass(Subclass.CUSTOM);
		assertThat(fields(character)).containsExactly("customSubclassName");

		character.setCustomSubclassName("Eldritch Knight");
		assertThat(fields(character)).isEmpty();
	}

	@Test
	void customSubclassNameIsRejectedWithoutCustom() {
		CharacterEntity character = human();
		character.setCustomSubclassName("Eldritch Knight");
		assertThat(fields(character)).containsExactly("customSubclassName");

		character.setLevel(3);
		character.setSubclass(Subclass.CHAMPION);
		assertThat(fields(character)).containsExactly("customSubclassName");
	}

	// ---------- expertise ----------

	@Test
	void expertiseMustBeASubsetOfProficiencies() {
		CharacterEntity character = rogue(1);
		character.replaceSkillProficiencies(Set.of(SkillKey.STEALTH));
		character.replaceSkillExpertise(Set.of(SkillKey.STEALTH, SkillKey.ACROBATICS));

		assertThat(CharacterValidator.validate(character))
				.containsExactly(new InvalidField("skillExpertise", "must be a subset of skillProficiencies"));
	}

	@Test
	void expertiseCountDependsOnClassAndLevel() {
		CharacterEntity character = rogue(5);
		character.replaceSkillProficiencies(Set.of(
				SkillKey.STEALTH, SkillKey.ACROBATICS, SkillKey.PERCEPTION, SkillKey.SLEIGHT_OF_HAND));
		character.replaceSkillExpertise(Set.of(SkillKey.STEALTH, SkillKey.ACROBATICS, SkillKey.PERCEPTION));
		assertThat(CharacterValidator.validate(character)).containsExactly(
				new InvalidField("skillExpertise", "allows at most 2 skills for ROGUE at level 5"));

		character.setLevel(6);
		assertThat(fields(character)).isEmpty();

		character.setCharacterClass(CharacterClass.FIGHTER); // no expertise at all
		assertThat(fields(character)).containsExactly("skillExpertise");
	}

	// ---------- hit points ----------

	@Test
	void currentHpCannotExceedMaxHp() {
		CharacterEntity character = human();
		character.setCurrentHp(13);

		assertThat(CharacterValidator.validate(character))
				.containsExactly(new InvalidField("currentHp", "must be less than or equal to maxHp"));
	}

	@Test
	void withExhaustionFourCurrentHpCannotExceedHalfOfMaxHp() {
		CharacterEntity character = human(); // maxHp 12
		character.setExhaustion(4);
		character.setCurrentHp(6);
		assertThat(fields(character)).isEmpty();

		character.setCurrentHp(7);
		assertThat(CharacterValidator.validate(character)).containsExactly(new InvalidField("currentHp",
				"must be less than or equal to maxHp halved (exhaustion 4 or more): 6"));
	}

	// ---------- attacks ----------

	@Test
	void versatileDieRequiresTheVersatileProperty() {
		CharacterEntity character = human();
		character.replaceAttacks(List.of(
				longsword().properties(Set.of(WeaponProperty.VERSATILE)).build(),
				longsword().properties(Set.of()).build()));

		assertThat(fields(character)).containsExactly("attacks[1].versatileDie");
	}

	@Test
	void longRangeRequiresANotSmallerNormalRange() {
		CharacterEntity character = human();
		character.replaceAttacks(List.of(
				bow().normalRange(80).longRange(320).build(),
				bow().normalRange(80).longRange(80).build(),
				bow().normalRange(null).longRange(320).build(),
				bow().normalRange(80).longRange(60).build(),
				bow().normalRange(80).longRange(null).build()));

		assertThat(fields(character)).containsExactly("attacks[2].longRange", "attacks[3].longRange");
	}

	@Test
	void srdWeaponIsRejectedUntilTheCatalogIsImported() {
		CharacterEntity character = human();
		character.replaceAttacks(List.of(
				longsword().properties(Set.of(WeaponProperty.VERSATILE)).srdWeapon("longsword").build()));

		assertThat(fields(character)).containsExactly("attacks[0].srdWeapon");
	}

	// ---------- custom features ----------

	@Test
	void rechargeIsRequiredWithMaxUsesAndRejectedWithout() {
		CharacterEntity character = human();
		character.replaceCustomFeatures(List.of(
				feature(3, Recharge.LONG_REST),
				feature(3, null),
				feature(null, Recharge.SHORT_REST),
				feature(null, null)));

		assertThat(CharacterValidator.validate(character)).containsExactly(
				new InvalidField("customFeatures[1].recharge", "is required with maxUses"),
				new InvalidField("customFeatures[2].recharge", "must be absent without maxUses"));
	}

	@Test
	void errorsOfDifferentRulesAreAllReportedSortedByField() {
		CharacterEntity character = human();
		character.setRace(Race.DWARF);
		character.setCurrentHp(99);
		character.setCustomSubclassName("Nope");

		assertThat(fields(character)).containsExactly("currentHp", "customSubclassName", "subrace");
	}

	// ---------- references in the request ----------

	@Test
	void listsThatNeedTheSrdCatalogMustBeEmpty() {
		assertThat(CharacterValidator.checkRequestReferences(true, true, List.of(), Set.of()))
				.extracting(InvalidField::field)
				.containsExactly("featureChoices", "spells");
		assertThat(CharacterValidator.checkRequestReferences(false, false, List.of(), Set.of())).isEmpty();
	}

	@Test
	void customFeatureIdsMustBeOfTheCharacterAndNotRepeated() {
		UUID mine = UUID.randomUUID();
		UUID other = UUID.randomUUID();
		List<UUID> sent = new java.util.ArrayList<>();
		sent.add(mine);
		sent.add(null); // new feature
		sent.add(other);
		sent.add(mine);

		assertThat(CharacterValidator.checkRequestReferences(false, false, sent, Set.of(mine))).containsExactly(
				new InvalidField("customFeatures[2].id", "is not a custom feature of this character"),
				new InvalidField("customFeatures[3].id", "is repeated"));
	}

	// ---------- helpers ----------

	private static List<String> fields(CharacterEntity character) {
		return CharacterValidator.validate(character).stream().map(InvalidField::field).toList();
	}

	/** Level 1 human fighter with 12/12 HP: valid as it is. */
	private static CharacterEntity human() {
		CharacterEntity character = new CharacterEntity(UUID.randomUUID());
		character.setName("Hero");
		character.setRace(Race.HUMAN);
		character.setCharacterClass(CharacterClass.FIGHTER);
		character.setLevel(1);
		character.setAlignment(Alignment.NEUTRAL);
		character.setAbilityScores(new AbilityScores(10, 10, 10, 10, 10, 10));
		character.setArmorClass(10);
		character.setSpeed(30);
		character.setMaxHp(12);
		character.setCurrentHp(12);
		return character;
	}

	private static CharacterEntity rogue(int level) {
		CharacterEntity character = human();
		character.setCharacterClass(CharacterClass.ROGUE);
		character.setLevel(level);
		return character;
	}

	private static AttackEntity.AttackEntityBuilder longsword() {
		return AttackEntity.builder().name("Longsword").kind(AttackKind.MELEE).ability(AbilityKey.STR)
				.proficient(true).damageDiceCount(1).damageDie(Die.D8).versatileDie(Die.D10)
				.damageType(DamageType.SLASHING);
	}

	private static AttackEntity.AttackEntityBuilder bow() {
		return AttackEntity.builder().name("Longbow").kind(AttackKind.RANGED).ability(AbilityKey.DEX)
				.proficient(true).damageDiceCount(1).damageDie(Die.D8).damageType(DamageType.PIERCING);
	}

	private static CustomFeatureEntity feature(Integer maxUses, Recharge recharge) {
		return new CustomFeatureEntity("Feature", null, 1, ActionCost.ACTION, maxUses, recharge, null);
	}
}
