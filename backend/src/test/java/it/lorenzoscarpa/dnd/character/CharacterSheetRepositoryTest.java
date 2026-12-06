package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Mapping of the tables added by V2__combat_sheet.sql, against PostgreSQL. The database
 * constraints are tested too: they are the last guard if a bug lets invalid data through.
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(TestcontainersConfiguration.class)
class CharacterSheetRepositoryTest {

	@Autowired
	private CharacterRepository characterRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private EntityManager em;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = userRepository.saveAndFlush(new UserEntity("owner@example.com", "hash", "User")).getId();
	}

	// ---------- mapping ----------

	@Test
	void savesAndReloadsTheNewFields() {
		CharacterEntity character = rogue();
		character.setRace(Race.DWARF);
		character.setSubrace(Subrace.HILL_DWARF);
		character.setSubclass(Subclass.CUSTOM);
		character.setCustomSubclassName("Swashbuckler");
		character.replaceSkillProficiencies(Set.of(SkillKey.STEALTH, SkillKey.ACROBATICS));
		character.replaceSkillExpertise(Set.of(SkillKey.STEALTH));
		character.setArmorWorn(ArmorCategory.LIGHT);
		character.setShieldEquipped(true);
		character.setHitDiceSpent(2);
		character.setExhaustion(1);
		character.setDeathSaveSuccesses(1);
		character.setDeathSaveFailures(2);
		character.replaceAttacks(List.of(rapier(), shortbow()));
		character.replaceCustomFeatures(List.of(
				new CustomFeatureEntity("Panache", "Swashbuckler", 9, ActionCost.ACTION, 3, Recharge.LONG_REST,
						"Charm or taunt")));
		UUID id = characterRepository.saveAndFlush(character).getId();
		em.clear();

		CharacterEntity loaded = characterRepository.findById(id).orElseThrow();

		assertThat(loaded.getSubrace()).isEqualTo(Subrace.HILL_DWARF);
		assertThat(loaded.getDraconicAncestry()).isNull();
		assertThat(loaded.getSubclass()).isEqualTo(Subclass.CUSTOM);
		assertThat(loaded.getCustomSubclassName()).isEqualTo("Swashbuckler");
		assertThat(loaded.getSkillExpertise()).containsExactly(SkillKey.STEALTH);
		assertThat(loaded.getArmorWorn()).isEqualTo(ArmorCategory.LIGHT);
		assertThat(loaded.isShieldEquipped()).isTrue();
		assertThat(loaded.getHitDiceSpent()).isEqualTo(2);
		assertThat(loaded.getExhaustion()).isEqualTo(1);
		assertThat(loaded.getDeathSaveSuccesses()).isEqualTo(1);
		assertThat(loaded.getDeathSaveFailures()).isEqualTo(2);
		assertThat(loaded.isDead()).isFalse();
		assertThat(loaded.getConditions()).isEmpty();
		assertThat(loaded.getAttacks()).extracting(AttackEntity::getName).containsExactly("Rapier", "Shortbow");
		assertThat(loaded.getAttacks().getFirst()).satisfies(rapier -> {
			assertThat(rapier.getKind()).isEqualTo(AttackKind.MELEE);
			assertThat(rapier.getAbility()).isEqualTo(AbilityKey.DEX);
			assertThat(rapier.isProficient()).isTrue();
			assertThat(rapier.getDamageDiceCount()).isEqualTo(1);
			assertThat(rapier.getDamageDie()).isEqualTo(Die.D8);
			assertThat(rapier.getVersatileDie()).isNull();
			assertThat(rapier.getDamageType()).isEqualTo(DamageType.PIERCING);
			assertThat(rapier.getMagicBonus()).isEqualTo(1);
			assertThat(rapier.getProperties()).containsExactly(WeaponProperty.FINESSE);
			assertThat(rapier.getNotes()).isEqualTo("Family heirloom");
		});
		assertThat(loaded.getAttacks().get(1)).satisfies(bow -> {
			assertThat(bow.getNormalRange()).isEqualTo(80);
			assertThat(bow.getLongRange()).isEqualTo(320);
			assertThat(bow.getProperties()).containsExactly(WeaponProperty.AMMUNITION, WeaponProperty.TWO_HANDED);
		});
		assertThat(loaded.getCustomFeatures()).singleElement().satisfies(feature -> {
			assertThat(feature.getName()).isEqualTo("Panache");
			assertThat(feature.getSource()).isEqualTo("Swashbuckler");
			assertThat(feature.getMinLevel()).isEqualTo(9);
			assertThat(feature.getActionCost()).isEqualTo(ActionCost.ACTION);
			assertThat(feature.getMaxUses()).isEqualTo(3);
			assertThat(feature.getRecharge()).isEqualTo(Recharge.LONG_REST);
			assertThat(feature.getUsesSpent()).isZero();
			assertThat(feature.getDescription()).isEqualTo("Charm or taunt");
		});
	}

	@Test
	void conditionsAreReadFromTheirTable() {
		UUID id = characterRepository.saveAndFlush(rogue()).getId();
		jdbc.update("insert into character_conditions (character_id, condition) values (?, 'PRONE'), (?, 'BLINDED')",
				id, id);
		em.clear();

		assertThat(characterRepository.findById(id).orElseThrow().getConditions())
				.containsExactlyInAnyOrder(Condition.PRONE, Condition.BLINDED);
	}

	/** The position column keeps the order sent, also after reloading. */
	@Test
	void attacksAndCustomFeaturesKeepTheOrderSent() {
		CharacterEntity character = rogue();
		character.replaceAttacks(List.of(shortbow(), rapier()));
		character.replaceCustomFeatures(List.of(feature("Zeta"), feature("Alpha")));
		UUID id = characterRepository.saveAndFlush(character).getId();
		em.clear();

		CharacterEntity loaded = characterRepository.findById(id).orElseThrow();

		assertThat(loaded.getAttacks()).extracting(AttackEntity::getName).containsExactly("Shortbow", "Rapier");
		assertThat(loaded.getCustomFeatures()).extracting(CustomFeatureEntity::getName)
				.containsExactly("Zeta", "Alpha");
	}

	@Test
	void replacingAttacksDeletesTheRemovedOnesAndTheirProperties() {
		CharacterEntity character = rogue();
		character.replaceAttacks(List.of(rapier(), shortbow()));
		characterRepository.saveAndFlush(character);

		character.replaceAttacks(List.of(rapier()));
		characterRepository.saveAndFlush(character);

		assertThat(jdbc.queryForList("select name from attacks", String.class)).containsExactly("Rapier");
		assertThat(jdbc.queryForList("select property from attack_properties", String.class))
				.containsExactly("FINESSE");
	}

	/** Edited in place: same row, same id, spent uses kept. */
	@Test
	void replacingCustomFeaturesKeepsTheOnesSentAgain() {
		CharacterEntity character = rogue();
		CustomFeatureEntity kept = feature("Kept");
		character.replaceCustomFeatures(List.of(kept, feature("Removed")));
		characterRepository.saveAndFlush(character);
		UUID keptId = kept.getId();
		jdbc.update("update custom_features set uses_spent = 1 where id = ?", keptId);
		em.clear();

		CharacterEntity loaded = characterRepository.findById(character.getId()).orElseThrow();
		CustomFeatureEntity again = loaded.findCustomFeature(keptId).orElseThrow();
		again.edit("Renamed", null, 1, ActionCost.ACTION, 2, Recharge.SHORT_REST, null);
		loaded.replaceCustomFeatures(List.of(again));
		characterRepository.saveAndFlush(loaded);

		assertThat(jdbc.queryForList("select id from custom_features", UUID.class)).containsExactly(keptId);
		assertThat(jdbc.queryForObject("select uses_spent from custom_features", Integer.class)).isEqualTo(1);
		assertThat(jdbc.queryForObject("select name from custom_features", String.class)).isEqualTo("Renamed");
	}

	/** @Fetch(SUBSELECT): one query for the attacks and one for all their properties. */
	@Test
	void attackPropertiesOfAllAttacksAreLoadedWithOneQuery() {
		CharacterEntity character = rogue();
		character.replaceAttacks(List.of(rapier(), shortbow(), rapier(), shortbow(), rapier()));
		UUID id = characterRepository.saveAndFlush(character).getId();
		em.clear();
		CharacterEntity loaded = characterRepository.findById(id).orElseThrow();
		Statistics statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
		statistics.clear();

		loaded.getAttacks().forEach(attack -> attack.getProperties().size());

		assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
	}

	@Test
	void deletingCharacterDeletesTheNewChildRows() {
		CharacterEntity character = rogue();
		character.replaceSkillProficiencies(Set.of(SkillKey.STEALTH));
		character.replaceSkillExpertise(Set.of(SkillKey.STEALTH));
		character.replaceAttacks(List.of(rapier()));
		character.replaceCustomFeatures(List.of(feature("Panache")));
		characterRepository.saveAndFlush(character);
		jdbc.update("insert into character_conditions (character_id, condition) values (?, 'PRONE')",
				character.getId());

		characterRepository.delete(character);
		characterRepository.flush();

		for (String table : List.of("characters", "character_skill_expertise", "character_conditions", "attacks",
				"attack_properties", "custom_features")) {
			assertThat(jdbc.queryForObject("select count(*) from " + table, Integer.class)).as(table).isZero();
		}
	}

	// ---------- database constraints ----------

	@Test
	void databaseRejectsASubraceOfAnotherRace() {
		CharacterEntity character = rogue(); // human
		character.setSubrace(Subrace.HILL_DWARF);

		assertThatExceptionOfType(DataIntegrityViolationException.class)
				.isThrownBy(() -> characterRepository.saveAndFlush(character));
	}

	/** A NULL subrace must not slip through the check (a CHECK that evaluates to NULL passes). */
	@Test
	void databaseRejectsAMissingSubrace() {
		CharacterEntity character = rogue();
		character.setRace(Race.DWARF);

		assertThatExceptionOfType(DataIntegrityViolationException.class)
				.isThrownBy(() -> characterRepository.saveAndFlush(character));
	}

	@Test
	void databaseRejectsACustomSubclassWithoutName() {
		CharacterEntity character = rogue();
		character.setSubclass(Subclass.CUSTOM);

		assertThatExceptionOfType(DataIntegrityViolationException.class)
				.isThrownBy(() -> characterRepository.saveAndFlush(character));
	}

	@Test
	void databaseRejectsMoreSpentHitDiceThanTheLevel() {
		CharacterEntity character = rogue(); // level 3
		character.setHitDiceSpent(4);

		assertThatExceptionOfType(DataIntegrityViolationException.class)
				.isThrownBy(() -> characterRepository.saveAndFlush(character));
	}

	@Test
	void databaseRejectsRechargeWithoutMaxUses() {
		CharacterEntity character = rogue();
		character.replaceCustomFeatures(List.of(
				new CustomFeatureEntity("Broken", null, 1, ActionCost.ACTION, null, Recharge.LONG_REST, null)));

		assertThatExceptionOfType(DataIntegrityViolationException.class)
				.isThrownBy(() -> characterRepository.saveAndFlush(character));
	}

	// ---------- helpers ----------

	/** Level 3 human rogue, valid as it is. */
	private CharacterEntity rogue() {
		CharacterEntity character = new CharacterEntity(owner);
		character.setName("Vex");
		character.setRace(Race.HUMAN);
		character.setCharacterClass(CharacterClass.ROGUE);
		character.setLevel(3);
		character.setAlignment(Alignment.CHAOTIC_NEUTRAL);
		character.setAbilityScores(new AbilityScores(10, 16, 12, 12, 10, 14));
		character.setArmorClass(14);
		character.setSpeed(30);
		character.setMaxHp(20);
		character.setCurrentHp(20);
		return character;
	}

	private static AttackEntity rapier() {
		return AttackEntity.builder().name("Rapier").kind(AttackKind.MELEE).ability(AbilityKey.DEX).proficient(true)
				.damageDiceCount(1).damageDie(Die.D8).damageType(DamageType.PIERCING).magicBonus(1)
				.properties(Set.of(WeaponProperty.FINESSE)).notes("Family heirloom").build();
	}

	private static AttackEntity shortbow() {
		return AttackEntity.builder().name("Shortbow").kind(AttackKind.RANGED).ability(AbilityKey.DEX)
				.proficient(true).damageDiceCount(1).damageDie(Die.D6).damageType(DamageType.PIERCING)
				.properties(Set.of(WeaponProperty.AMMUNITION, WeaponProperty.TWO_HANDED))
				.normalRange(80).longRange(320).build();
	}

	private static CustomFeatureEntity feature(String name) {
		return new CustomFeatureEntity(name, null, 1, ActionCost.BONUS_ACTION, 2, Recharge.SHORT_REST, null);
	}
}
