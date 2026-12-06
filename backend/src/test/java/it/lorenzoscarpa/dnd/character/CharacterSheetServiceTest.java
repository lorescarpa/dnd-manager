package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityKey;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.ActionCost;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.ArmorCategory;
import it.lorenzoscarpa.dnd.api.model.Attack;
import it.lorenzoscarpa.dnd.api.model.AttackKind;
import it.lorenzoscarpa.dnd.api.model.AttackOption;
import it.lorenzoscarpa.dnd.api.model.AttackRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterSpellRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.CustomFeature;
import it.lorenzoscarpa.dnd.api.model.CustomFeatureRequest;
import it.lorenzoscarpa.dnd.api.model.DamageType;
import it.lorenzoscarpa.dnd.api.model.DeathSaves;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.Die;
import it.lorenzoscarpa.dnd.api.model.DraconicAncestry;
import it.lorenzoscarpa.dnd.api.model.FeatureChoice;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Recharge;
import it.lorenzoscarpa.dnd.api.model.SkillKey;
import it.lorenzoscarpa.dnd.api.model.Spellcasting;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.api.model.Subrace;
import it.lorenzoscarpa.dnd.api.model.VitalStatus;
import it.lorenzoscarpa.dnd.api.model.WeaponProperty;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The fields added for the combat sheet, through the service and PostgreSQL: what is saved, what
 * the update keeps, and that the mapper feeds the formulas with the right inputs (the formulas
 * themselves are in CharacterRulesCombatTest, the rules in CharacterValidatorTest).
 *
 * <p>Not @Transactional, like CharacterServiceTest: every call is a real transaction, and every
 * test uses a new user. The combat state is set with SQL: its endpoints do not exist yet.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CharacterSheetServiceTest {

	@Autowired
	private CharacterService characterService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	// ---------- create and read ----------

	@Test
	void newFieldsAreSavedAndReturned() {
		CharacterSheet sheet = characterService.create(champion(), owner);

		assertThat(sheet.getRace()).isEqualTo(Race.DRAGONBORN);
		assertThat(sheet.getSubrace()).isNull();
		assertThat(sheet.getDraconicAncestry()).isEqualTo(DraconicAncestry.RED);
		assertThat(sheet.getSubclass()).isEqualTo(Subclass.CHAMPION);
		assertThat(sheet.getCustomSubclassName()).isNull();
		assertThat(sheet.getArmorWorn()).isEqualTo(ArmorCategory.HEAVY);
		assertThat(sheet.getShieldEquipped()).isTrue();
		assertThat(sheet.getAttacks()).extracting(Attack::getName).containsExactly("Longsword", "Longbow");
		assertThat(sheet.getAttacks().get(0).getProperties())
				.containsExactly(WeaponProperty.VERSATILE); // only the property sent
		assertThat(sheet.getAttacks().get(1)).satisfies(bow -> {
			assertThat(bow.getNormalRange()).isEqualTo(150);
			assertThat(bow.getLongRange()).isEqualTo(600);
			assertThat(bow.getMagicBonus()).isEqualTo(1);
			assertThat(bow.getNotes()).isEqualTo("Elven make");
		});
		assertThat(sheet.getCustomFeatures()).singleElement().satisfies(feature -> {
			assertThat(feature.getName()).isEqualTo("Battle Cry");
			assertThat(feature.getMinLevel()).isEqualTo(1); // default
			assertThat(feature.getMaxUses()).isEqualTo(2);
			assertThat(feature.getRecharge()).isEqualTo(Recharge.SHORT_REST);
			assertThat(feature.getUsesSpent()).isZero();
		});
		assertThat(characterService.get(sheet.getId(), owner)).isEqualTo(sheet);
	}

	@Test
	void newCharacterStartsAtRest() {
		CharacterSheet sheet = characterService.create(champion(), owner);

		assertThat(sheet.getHitDiceSpent()).isZero();
		assertThat(sheet.getExhaustion()).isZero();
		assertThat(sheet.getDeathSaves()).isEqualTo(new DeathSaves(0, 0));
		assertThat(sheet.getConditions()).isEmpty();
		assertThat(sheet.getConcentration()).isNull();
		assertThat(sheet.getSpellSlots()).isEmpty();
		assertThat(sheet.getPactMagic()).isNull();
		assertThat(sheet.getResources()).isEmpty();
		assertThat(sheet.getActiveEffects()).isEmpty();
		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.CONSCIOUS);
	}

	@Test
	void createDefaultsForTheNewOptionalFields() {
		CharacterSheet sheet = characterService.create(dwarf(), owner);

		assertThat(sheet.getArmorWorn()).isEqualTo(ArmorCategory.NONE);
		assertThat(sheet.getShieldEquipped()).isFalse();
		assertThat(sheet.getSkillExpertise()).isEmpty();
		assertThat(sheet.getFeatureChoices()).isEmpty();
		assertThat(sheet.getAttacks()).isEmpty();
		assertThat(sheet.getSpells()).isEmpty();
		assertThat(sheet.getCustomFeatures()).isEmpty();
	}

	/**
	 * Level 7 champion, STR 16 DEX 14 CON 12 INT 10 WIS 8 CHA 6 (modifiers 3 2 1 0 −1 −2),
	 * proficiency 3. Remarkable Athlete adds ⌈3 / 2⌉ = 2 to STR, DEX and CON checks without
	 * proficiency, initiative included.
	 */
	@Test
	void sheetComputesTheCombatValuesOfAChampion() {
		CharacterSheet sheet = characterService.create(champion(), owner);

		assertThat(sheet.getSkills())
				.containsEntry("ATHLETICS", 6) // proficient: 3 + 3
				.containsEntry("ACROBATICS", 4) // untrained DEX: 2 + 2
				.containsEntry("ARCANA", 0) // INT: no bonus
				.containsEntry("PERCEPTION", -1); // WIS: no bonus
		assertThat(sheet.getInitiative()).isEqualTo(4);
		assertThat(sheet.getPassivePerception()).isEqualTo(9);
		assertThat(sheet.getHitDie()).isEqualTo(Die.D10);
		assertThat(sheet.getEffectiveMaxHp()).isEqualTo(60);
		assertThat(sheet.getEffectiveSpeed()).isEqualTo(30);
		assertThat(sheet.getSpellcasting()).isNull();
		assertThat(sheet.getDefenses().getResistances()).containsExactly(DamageType.FIRE); // red ancestry
		assertThat(sheet.getDefenses().getImmunities()).isEmpty();
		assertThat(sheet.getDefenses().getVulnerabilities()).isEmpty();

		List<AttackOption> options = sheet.getAttackOptions();
		assertThat(options).extracting(AttackOption::getName)
				.containsExactly("Longsword", "Longbow", "Unarmed Strike");
		assertThat(options.get(0)).satisfies(sword -> {
			assertThat(sword.getAttackId()).isEqualTo(sheet.getAttacks().get(0).getId());
			assertThat(sword.getToHitBonus()).isEqualTo(6); // STR 3 + proficiency 3
			assertThat(sword.getDamage()).isEqualTo(new DiceRoll(1, Die.D8, 3));
			assertThat(sword.getVersatileDamage()).isEqualTo(new DiceRoll(1, Die.D10, 3));
			assertThat(sword.getCriticalRange()).isEqualTo(19); // Improved Critical
		});
		assertThat(options.get(1)).satisfies(bow -> {
			assertThat(bow.getKind()).isEqualTo(AttackKind.RANGED);
			assertThat(bow.getToHitBonus()).isEqualTo(6); // DEX 2 + proficiency 3 + magic 1
			assertThat(bow.getDamage()).isEqualTo(new DiceRoll(1, Die.D8, 3)); // DEX 2 + magic 1
			assertThat(bow.getVersatileDamage()).isNull();
			assertThat(bow.getNormalRange()).isEqualTo(150);
			assertThat(bow.getLongRange()).isEqualTo(600);
		});
		assertThat(options.get(2)).satisfies(unarmed -> {
			assertThat(unarmed.getAttackId()).isNull();
			assertThat(unarmed.getToHitBonus()).isEqualTo(6);
			assertThat(unarmed.getDamage()).isEqualTo(new DiceRoll(0, null, 4)); // 1 + STR 3
			assertThat(unarmed.getDamageType()).isEqualTo(DamageType.BLUDGEONING);
			assertThat(unarmed.getCriticalRange()).isEqualTo(19);
		});
	}

	/**
	 * Level 3 bard, CHA 16 INT 12: proficiency 2, Jack of All Trades ⌊2 / 2⌋ = 1 on every check
	 * without proficiency, expertise doubles the proficiency bonus.
	 */
	@Test
	void sheetComputesExpertiseJackOfAllTradesAndSpellcasting() {
		CharacterCreateRequest bard = new CharacterCreateRequest("Lia", Race.HALF_ELF, CharacterClass.BARD,
				Alignment.CHAOTIC_GOOD, new AbilityScores(8, 14, 12, 12, 10, 16), 13, 20)
				.level(3)
				.skillProficiencies(Set.of(SkillKey.PERFORMANCE, SkillKey.PERSUASION))
				.skillExpertise(Set.of(SkillKey.PERFORMANCE));

		CharacterSheet sheet = characterService.create(bard, owner);

		assertThat(sheet.getSkillExpertise()).containsExactly(SkillKey.PERFORMANCE);
		assertThat(sheet.getSkills())
				.containsEntry("PERFORMANCE", 7) // CHA 3 + 2 × 2
				.containsEntry("PERSUASION", 5) // CHA 3 + 2
				.containsEntry("ARCANA", 2) // INT 1 + 1
				.containsEntry("ATHLETICS", 0); // STR −1 + 1
		assertThat(sheet.getInitiative()).isEqualTo(3); // DEX 2 + 1
		assertThat(sheet.getSpellcasting()).isEqualTo(new Spellcasting(
				it.lorenzoscarpa.dnd.api.model.AbilityKey.CHA, 13, 5)); // 8 + 2 + 3, 2 + 3
		assertThat(sheet.getHitDie()).isEqualTo(Die.D8);
	}

	@Test
	void readersSeeTheExhaustionInTheComputedValues() {
		CharacterSheet created = characterService.create(champion(), owner);
		jdbc.update("update characters set exhaustion = 4, current_hp = 20 where id = ?", created.getId());

		CharacterSheet sheet = characterService.get(created.getId(), owner);

		assertThat(sheet.getExhaustion()).isEqualTo(4);
		assertThat(sheet.getEffectiveMaxHp()).isEqualTo(30); // 60 halved
		assertThat(sheet.getEffectiveSpeed()).isEqualTo(15); // 30 halved
	}

	// ---------- update ----------

	@Test
	void updateReplacesAttacksInTheOrderSent() {
		CharacterSheet created = characterService.create(champion(), owner);

		CharacterSheet updated = characterService.update(created.getId(), championUpdate(created)
				.attacks(List.of(attack("Dagger"), attack("Axe"), attack("Club"))), owner);

		assertThat(updated.getAttacks()).extracting(Attack::getName).containsExactly("Dagger", "Axe", "Club");
		assertThat(characterService.get(created.getId(), owner).getAttacks()).isEqualTo(updated.getAttacks());
		assertThat(jdbc.queryForObject("select count(*) from attacks where character_id = ?", Integer.class,
				created.getId())).isEqualTo(3);
	}

	@Test
	void customFeatureSentBackWithItsIdKeepsItsSpentUses() {
		CharacterSheet created = characterService.create(champion(), owner);
		UUID featureId = created.getCustomFeatures().getFirst().getId();
		jdbc.update("update custom_features set uses_spent = 2 where id = ?", featureId);

		CharacterSheet renamed = characterService.update(created.getId(), championUpdate(created)
				.customFeatures(List.of(battleCry(featureId).name("War Cry"))), owner);
		assertThat(renamed.getCustomFeatures()).singleElement().satisfies(feature -> {
			assertThat(feature.getId()).isEqualTo(featureId);
			assertThat(feature.getName()).isEqualTo("War Cry");
			assertThat(feature.getUsesSpent()).isEqualTo(2);
		});

		CharacterSheet lowered = characterService.update(created.getId(), championUpdate(renamed)
				.customFeatures(List.of(battleCry(featureId).maxUses(1))), owner);
		assertThat(lowered.getCustomFeatures().getFirst().getUsesSpent()).isEqualTo(1); // lowered to the maximum

		CharacterSheet unlimited = characterService.update(created.getId(), championUpdate(lowered)
				.customFeatures(List.of(battleCry(featureId).maxUses(null).recharge(null))), owner);
		assertThat(unlimited.getCustomFeatures().getFirst().getUsesSpent()).isZero();
	}

	@Test
	void customFeatureWithoutIdIsNewAndTheOmittedOnesAreDeleted() {
		CharacterSheet created = characterService.create(champion(), owner);
		UUID oldId = created.getCustomFeatures().getFirst().getId();
		jdbc.update("update custom_features set uses_spent = 2 where id = ?", oldId);

		CharacterSheet updated = characterService.update(created.getId(), championUpdate(created)
				.customFeatures(List.of(battleCry(null), battleCry(null).name("Second"))), owner);

		assertThat(updated.getCustomFeatures()).extracting(CustomFeature::getName)
				.containsExactly("Battle Cry", "Second");
		assertThat(updated.getCustomFeatures()).extracting(CustomFeature::getId).doesNotContain(oldId);
		assertThat(updated.getCustomFeatures()).extracting(CustomFeature::getUsesSpent).containsOnly(0);
		assertThat(jdbc.queryForObject("select count(*) from custom_features where id = ?", Integer.class, oldId))
				.isZero();
	}

	@Test
	void customFeatureIdOfAnotherCharacterIsRejected() {
		CharacterSheet mine = characterService.create(champion(), owner);
		UUID othersFeature = characterService.create(champion(), owner).getCustomFeatures().getFirst().getId();

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.update(mine.getId(), championUpdate(mine)
						.customFeatures(List.of(battleCry(othersFeature))), owner))
				.satisfies(e -> assertThat(e.getErrors()).extracting(InvalidField::field)
						.containsExactly("customFeatures[0].id"));

		assertThat(characterService.get(mine.getId(), owner)).isEqualTo(mine);
	}

	@Test
	void customFeatureIdIsRejectedOnCreate() {
		assertThatExceptionOfType(InvalidCharacterException.class).isThrownBy(() -> characterService.create(
				champion().customFeatures(List.of(battleCry(UUID.randomUUID()))), owner));
	}

	@Test
	void loweringTheLevelLowersTheSpentHitDice() {
		CharacterSheet created = characterService.create(champion(), owner);
		jdbc.update("update characters set hit_dice_spent = 6 where id = ?", created.getId());

		CharacterSheet updated = characterService.update(created.getId(),
				championUpdate(created).level(3), owner);

		assertThat(updated.getHitDiceSpent()).isEqualTo(3);
	}

	@Test
	void updateDoesNotChangeTheCombatState() {
		CharacterSheet created = characterService.create(champion(), owner);
		jdbc.update("""
				update characters set hit_dice_spent = 2, exhaustion = 1, death_save_failures = 1
				where id = ?""", created.getId());
		jdbc.update("insert into character_conditions (character_id, condition) values (?, 'PRONE')",
				created.getId());

		CharacterSheet updated = characterService.update(created.getId(), championUpdate(created), owner);

		assertThat(updated.getHitDiceSpent()).isEqualTo(2);
		assertThat(updated.getExhaustion()).isEqualTo(1);
		assertThat(updated.getDeathSaves()).isEqualTo(new DeathSaves(0, 1));
		assertThat(updated.getConditions()).containsExactly(it.lorenzoscarpa.dnd.api.model.Condition.PRONE);
	}

	@Test
	void withExhaustionFourTheUpdateCannotSetMoreThanHalfOfMaxHp() {
		CharacterSheet created = characterService.create(champion(), owner);
		jdbc.update("update characters set exhaustion = 4, current_hp = 30 where id = ?", created.getId());

		assertThatExceptionOfType(InvalidCharacterException.class).isThrownBy(() -> characterService.update(
				created.getId(), championUpdate(created).version(0).currentHp(31), owner));
		assertThat(characterService.update(created.getId(), championUpdate(created).currentHp(30), owner)
				.getCurrentHp()).isEqualTo(30);
	}

	// ---------- rules ----------

	@Test
	void invalidCharacterIsRejectedWithEveryRuleAndNothingIsSaved() {
		CharacterCreateRequest request = dwarf()
				.subrace(null)
				.draconicAncestry(DraconicAncestry.RED)
				.subclass(Subclass.CHAMPION); // level 1

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(request, owner))
				.satisfies(e -> assertThat(e.getErrors()).extracting(InvalidField::field)
						.containsExactly("draconicAncestry", "subclass", "subrace"));

		assertThat(characterService.listOwnedBy(owner)).isEmpty();
	}

	@Test
	void spellsAndFeatureChoicesAreRejectedUntilTheSrdCatalogIsImported() {
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> characterService.create(dwarf()
						.spells(List.of(new CharacterSpellRequest("fire-bolt")))
						.featureChoices(Set.of(new FeatureChoice("fighting-style", "fighting-style-defense"))), owner))
				.satisfies(e -> assertThat(e.getErrors()).extracting(InvalidField::field)
						.containsExactly("featureChoices", "spells"));
	}

	@Test
	void anUpdateThatInvalidatesTheSubclassIsRejected() {
		CharacterSheet created = characterService.create(champion(), owner);

		assertThatExceptionOfType(InvalidCharacterException.class).isThrownBy(() ->
				characterService.update(created.getId(), championUpdate(created).level(2), owner));
		assertThatExceptionOfType(InvalidCharacterException.class).isThrownBy(() ->
				characterService.update(created.getId(), championUpdate(created)
						.characterClass(CharacterClass.WIZARD), owner));

		assertThat(characterService.get(created.getId(), owner)).isEqualTo(created);
	}

	// ---------- helpers ----------

	/** Only the required fields, plus the dwarf subrace. */
	private static CharacterCreateRequest dwarf() {
		return new CharacterCreateRequest("Thorin", Race.DWARF, CharacterClass.FIGHTER, Alignment.LAWFUL_GOOD,
				new AbilityScores(16, 14, 12, 10, 8, 6), 16, 12)
				.subrace(Subrace.HILL_DWARF);
	}

	/** Level 7 dragonborn champion with two attacks and one custom feature. */
	private static CharacterCreateRequest champion() {
		return new CharacterCreateRequest("Kriv", Race.DRAGONBORN, CharacterClass.FIGHTER, Alignment.LAWFUL_NEUTRAL,
				new AbilityScores(16, 14, 12, 10, 8, 6), 18, 60)
				.draconicAncestry(DraconicAncestry.RED)
				.subclass(Subclass.CHAMPION)
				.level(7)
				.skillProficiencies(Set.of(SkillKey.ATHLETICS))
				.savingThrowProficiencies(Set.of(AbilityKey.STR, AbilityKey.CON))
				.armorWorn(ArmorCategory.HEAVY)
				.shieldEquipped(true)
				.attacks(List.of(
						attack("Longsword").versatileDie(Die.D10).properties(Set.of(WeaponProperty.VERSATILE)),
						new AttackRequest("Longbow", AttackKind.RANGED, AbilityKey.DEX, true, 1, Die.D8,
								DamageType.PIERCING)
								.magicBonus(1)
								.properties(Set.of(WeaponProperty.AMMUNITION, WeaponProperty.HEAVY,
										WeaponProperty.TWO_HANDED))
								.normalRange(150)
								.longRange(600)
								.notes("Elven make")))
				.customFeatures(List.of(battleCry(null)));
	}

	/** The same character as {@link #champion()}, as an update from the given sheet. */
	private static CharacterUpdateRequest championUpdate(CharacterSheet sheet) {
		CharacterCreateRequest create = champion();
		return new CharacterUpdateRequest()
				.name(create.getName())
				.race(create.getRace())
				.draconicAncestry(create.getDraconicAncestry())
				.characterClass(create.getCharacterClass())
				.subclass(create.getSubclass())
				.level(create.getLevel())
				.alignment(create.getAlignment())
				.abilityScores(create.getAbilityScores())
				.savingThrowProficiencies(create.getSavingThrowProficiencies())
				.skillProficiencies(create.getSkillProficiencies())
				.armorClass(create.getArmorClass())
				.armorWorn(create.getArmorWorn())
				.shieldEquipped(create.getShieldEquipped())
				.speed(30)
				.maxHp(create.getMaxHp())
				.currentHp(create.getMaxHp())
				.temporaryHp(0)
				.attacks(create.getAttacks())
				.customFeatures(sheet.getCustomFeatures().stream()
						.map(feature -> battleCry(feature.getId()).name(feature.getName()))
						.toList())
				.version(sheet.getVersion());
	}

	private static AttackRequest attack(String name) {
		return new AttackRequest(name, AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D8, DamageType.SLASHING);
	}

	private static CustomFeatureRequest battleCry(UUID id) {
		return new CustomFeatureRequest("Battle Cry", ActionCost.BONUS_ACTION)
				.id(id)
				.maxUses(2)
				.recharge(Recharge.SHORT_REST);
	}
}
