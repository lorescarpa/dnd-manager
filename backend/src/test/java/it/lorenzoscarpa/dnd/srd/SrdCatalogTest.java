package it.lorenzoscarpa.dnd.srd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.character.AbilityKey;
import it.lorenzoscarpa.dnd.character.AttackKind;
import it.lorenzoscarpa.dnd.character.CharacterClass;
import it.lorenzoscarpa.dnd.character.DamageType;
import it.lorenzoscarpa.dnd.character.Die;
import it.lorenzoscarpa.dnd.character.Subclass;
import it.lorenzoscarpa.dnd.character.WeaponProperty;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The catalog imported by V4__srd_data.sql, checked on samples against the SRD 5.1 tables
 * (docs/decisions.md: the dataset does not say which document it was copied from). Also the
 * mapping of the read-only entities.
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import({ TestcontainersConfiguration.class, SrdCatalog.class })
class SrdCatalogTest {

	@Autowired
	private SrdSpellRepository spellRepository;

	@Autowired
	private SrdWeaponRepository weaponRepository;

	@Autowired
	private SrdFeatureRepository featureRepository;

	@Autowired
	private SrdCatalog catalog;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private EntityManager em;

	// ---------- sizes ----------

	@ParameterizedTest(name = "{0}: {1}")
	@CsvSource({
			"srd_spells, 319",
			"srd_features, 407",
			"srd_weapons, 35", // 37 in the dataset, without net and blowgun
			"srd_class_spellcasting, 160", // 8 spellcasting classes × 20 levels
			"srd_subclass_spells, 86" }) // 85 in the dataset, plus Guardian of Faith (Life)
	void catalogSizes(String table, int rows) {
		assertThat(jdbc.queryForObject("select count(*) from " + table, Integer.class)).isEqualTo(rows);
	}

	// ---------- spells ----------

	@Test
	void fireballIsMappedWithEveryField() {
		SrdSpellEntity fireball = spellRepository.findById("fireball").orElseThrow();

		assertThat(fireball.getName()).isEqualTo("Fireball");
		assertThat(fireball.getLevel()).isEqualTo(3);
		assertThat(fireball.getSchool()).isEqualTo("Evocation");
		assertThat(fireball.getCastingTime()).isEqualTo("1 action");
		assertThat(fireball.getRange()).isEqualTo("150 feet");
		assertThat(fireball.isVerbal()).isTrue();
		assertThat(fireball.isSomatic()).isTrue();
		assertThat(fireball.isMaterial()).isTrue();
		assertThat(fireball.getMaterialDescription()).isEqualTo("A tiny ball of bat guano and sulfur.");
		assertThat(fireball.getDuration()).isEqualTo("Instantaneous");
		assertThat(fireball.isRitual()).isFalse();
		assertThat(fireball.isConcentration()).isFalse();
		assertThat(fireball.getDescription()).startsWith("A bright streak flashes");
		assertThat(fireball.getHigherLevel()).contains("1d6 for each slot level above 3rd");
		assertThat(fireball.getAttackKind()).isNull();
		assertThat(fireball.getSaveAbility()).isEqualTo(AbilityKey.DEX);
		assertThat(fireball.getClasses()).containsExactlyInAnyOrder(CharacterClass.SORCERER, CharacterClass.WIZARD);
	}

	@Test
	void spellWithoutMaterialHasNoMaterialText() {
		SrdSpellEntity fireBolt = spellRepository.findById("fire-bolt").orElseThrow();

		assertThat(fireBolt.isMaterial()).isFalse();
		assertThat(fireBolt.getMaterialDescription()).isNull();
		assertThat(fireBolt.getHigherLevel()).isNull();
		assertThat(fireBolt.getAttackKind()).isEqualTo(AttackKind.RANGED);
	}

	@Test
	void ritualAndConcentrationAreImported() {
		assertThat(spellRepository.findById("detect-magic").orElseThrow())
				.satisfies(spell -> {
					assertThat(spell.isRitual()).isTrue();
					assertThat(spell.isConcentration()).isTrue();
				});
	}

	@Test
	void subclassesAddingTheSpellAreImported() {
		assertThat(spellRepository.findById("bless").orElseThrow().getSubclasses()).contains(Subclass.LIFE);
	}

	/** SRD: Fireball 8d6 fire at 3rd level, +1d6 per slot level above. */
	@Test
	void slotDamageScalesWithTheSlotLevel() {
		assertThat(dice("fireball", "DAMAGE", 0)).containsExactly(
				"3: 8 D6 +0 FIRE", "4: 9 D6 +0 FIRE", "5: 10 D6 +0 FIRE", "6: 11 D6 +0 FIRE", "7: 12 D6 +0 FIRE",
				"8: 13 D6 +0 FIRE", "9: 14 D6 +0 FIRE");
	}

	/** SRD: cantrip damage at character levels 1, 5, 11, 17. */
	@Test
	void cantripDamageScalesWithTheCharacterLevel() {
		assertThat(dice("fire-bolt", "DAMAGE", 0))
				.containsExactly("1: 1 D10 +0 FIRE", "5: 2 D10 +0 FIRE", "11: 3 D10 +0 FIRE", "17: 4 D10 +0 FIRE");
		assertThat(jdbc.queryForList("select distinct scaling from srd_spell_dice where spell_key = 'fire-bolt'",
				String.class)).containsExactly("CHARACTER");
	}

	/** SRD: Cure Wounds 1d8 + spellcasting modifier, +1d8 per slot level above 1st. */
	@Test
	void healingAddsTheSpellcastingModifier() {
		assertThat(dice("cure-wounds", "HEALING", 0)).first().isEqualTo("1: 1 D8 +0 MOD");
		assertThat(dice("cure-wounds", "HEALING", 0)).last().isEqualTo("9: 9 D8 +0 MOD");
	}

	/** Flame Strike: 4d6 fire and 4d6 radiant; above 5th level the extra die goes to fire (decisions). */
	@Test
	void flameStrikeHasTwoDamageEntries() {
		assertThat(dice("flame-strike", "DAMAGE", 0)).startsWith("5: 4 D6 +0 FIRE", "6: 5 D6 +0 FIRE");
		assertThat(dice("flame-strike", "DAMAGE", 1)).startsWith("5: 4 D6 +0 RADIANT", "6: 4 D6 +0 RADIANT");
	}

	/** Only Prismatic Spray has no fixed type: it depends on the color rolled. */
	@Test
	void damageWithoutTypeOnlyWhenTheTypeVaries() {
		assertThat(jdbc.queryForList(
				"select distinct spell_key from srd_spell_dice where effect = 'DAMAGE' and damage_type is null",
				String.class)).containsExactly("prismatic-spray");
		assertThat(jdbc.queryForObject("select count(distinct spell_key) from srd_spell_dice where effect = 'DAMAGE'",
				Integer.class)).isEqualTo(65);
	}

	/** The dataset lists Sleep's 5d8 as damage, but they are the hit points of the creatures affected. */
	@Test
	void sleepHasNoDamage() {
		assertThat(dice("sleep", "DAMAGE", 0)).isEmpty();
	}

	// ---------- class tables ----------

	/** SRD Warlock table, level 11: 4 cantrips, 11 spells known, 3 pact slots of 5th level. */
	@Test
	void warlockLevel11() {
		assertThat(spellcasting("WARLOCK", 11)).containsExactly(4, 11, 0, 0, 0, 0, 3, 0, 0, 0, 0);
	}

	/** SRD Wizard table, level 20: no spells known (prepares), slots 4-3-3-3-3-2-2-1-1. */
	@Test
	void wizardLevel20() {
		assertThat(spellcasting("WIZARD", 20)).containsExactly(5, null, 4, 3, 3, 3, 3, 2, 2, 1, 1);
	}

	/** Half caster: the paladin has no slots at level 1 and 2 first-level slots at level 2. */
	@Test
	void paladinGetsSlotsFromLevel2() {
		assertThat(spellcasting("PALADIN", 1).subList(2, 11)).containsOnly(0);
		assertThat(spellcasting("PALADIN", 2).get(2)).isEqualTo(2);
	}

	// ---------- features ----------

	@Test
	void fightingStyleIsAChoiceOfSixOptions() {
		SrdFeatureEntity style = feature(CharacterClass.FIGHTER, "fighter-fighting-style");

		assertThat(style.getLevel()).isEqualTo(1);
		assertThat(style.getChoiceCounts()).extracting("level", "count").containsExactly(tuple(1, 1));
		assertThat(style.getOptions()).hasSize(6).first().satisfies(option -> {
			assertThat(option.getKey()).isEqualTo("fighter-fighting-style-archery");
			assertThat(option.getName()).isEqualTo("Fighting Style: Archery");
			assertThat(option.getDescription()).contains("+2 bonus to attack rolls");
		});
	}

	/** SRD Warlock table, column "Invocations Known". */
	@Test
	void invocationsKnownFollowTheWarlockTable() {
		SrdFeatureEntity invocations = feature(CharacterClass.WARLOCK, "eldritch-invocations");

		assertThat(invocations.getChoiceCounts()).extracting("level", "count").containsExactly(
				tuple(2, 2), tuple(5, 3), tuple(7, 4), tuple(9, 5), tuple(12, 6), tuple(15, 7), tuple(18, 8));
		assertThat(invocations.getOptions()).hasSize(32);
	}

	@Test
	void optionPrerequisitesAreImported() {
		Map<String, SrdFeatureEntity.Option> options = feature(CharacterClass.WARLOCK, "eldritch-invocations")
				.getOptions().stream()
				.collect(java.util.stream.Collectors.toMap(SrdFeatureEntity.Option::getKey, option -> option));

		assertThat(options.get("eldritch-invocation-agonizing-blast").getRequiredSpell()).isEqualTo("eldritch-blast");
		assertThat(options.get("eldritch-invocation-book-of-ancient-secrets").getRequiredFeature())
				.isEqualTo("pact-of-the-tome");
		assertThat(options.get("eldritch-invocation-ascendant-step").getMinLevel()).isEqualTo(9);
		assertThat(options.get("eldritch-invocation-armor-of-shadows").getMinLevel()).isNull();
	}

	@Test
	void favoredEnemyOptionsAreValues() {
		SrdFeatureEntity favoredEnemy = feature(CharacterClass.RANGER, "favored-enemy-1-type");

		assertThat(favoredEnemy.getOptions()).hasSize(14).first().satisfies(option -> {
			assertThat(option.getKey()).isEqualTo("aberrations");
			assertThat(option.getName()).isEqualTo("Aberrations");
			assertThat(option.getDescription()).isEmpty();
		});
	}

	@Test
	void listedFeaturesExcludeOptionsAndIncludeTheSubclass() {
		List<SrdFeatureEntity> fighter = featureRepository
				.findByCharacterClassAndParentKeyIsNullOrderByLevelAscNameAsc(CharacterClass.FIGHTER);

		assertThat(fighter).extracting(SrdFeatureEntity::getKey)
				.contains("second-wind", "improved-critical")
				.doesNotContain("fighter-fighting-style-archery");
		assertThat(fighter).extracting(SrdFeatureEntity::getLevel).isSorted();
		assertThat(fighter).filteredOn(feature -> feature.getKey().equals("improved-critical"))
				.singleElement().extracting(SrdFeatureEntity::getSubclass).isEqualTo(Subclass.CHAMPION);
	}

	@Test
	void expertiseIsNotAFeatureChoice() {
		assertThat(feature(CharacterClass.ROGUE, "rogue-expertise-1").getChoiceCounts()).isEmpty();
	}

	@Test
	void subclassSpellsKeepTheirPrerequisites() {
		assertThat(jdbc.queryForList("""
				select spell_key from srd_subclass_spells
				where subclass = 'LIFE' and min_level = 1 order by spell_key""", String.class))
				.containsExactly("bless", "cure-wounds");
		assertThat(jdbc.queryForList("""
				select min_level || ' ' || required_feature from srd_subclass_spells
				where subclass = 'LAND' and spell_key = 'hold-person'""", String.class))
				.contains("3 circle-of-the-land-arctic");
	}

	/** Missing in the dataset, added by the import script (docs/decisions.md). */
	@Test
	void lifeDomainHasBothSeventhLevelSpells() {
		assertThat(jdbc.queryForList("""
				select spell_key from srd_subclass_spells
				where subclass = 'LIFE' and min_level = 7 order by spell_key""", String.class))
				.containsExactly("death-ward", "guardian-of-faith");
	}

	// ---------- values for the character rules (SrdCatalog) ----------

	@Test
	void classTableRowWithThePactSlotsAtTheirLevel() {
		assertThat(catalog.spellcasting(CharacterClass.WARLOCK, 5)).contains(
				new CatalogSpellcasting(3, 6, List.of(0, 0, 2, 0, 0, 0, 0, 0, 0)));
		assertThat(catalog.spellcasting(CharacterClass.WIZARD, 3)).contains(
				new CatalogSpellcasting(3, null, List.of(4, 2, 0, 0, 0, 0, 0, 0, 0)));
		assertThat(catalog.spellcasting(CharacterClass.FIGHTER, 3)).isEmpty();
	}

	@Test
	void subclassSpellsWithTheirPrerequisites() {
		List<CatalogSubclassSpell> land = catalog.subclassSpells(Subclass.LAND);

		assertThat(land).hasSize(56); // 7 terrains × 4 spell levels × 2 spells
		assertThat(land).filteredOn(granted -> granted.spell().key().equals("hold-person"))
				.extracting(CatalogSubclassSpell::minLevel, CatalogSubclassSpell::requiredFeature)
				.contains(tuple(3, "circle-of-the-land-arctic"));
		assertThat(catalog.subclassSpells(Subclass.LIFE))
				.extracting(granted -> granted.spell().key())
				.contains("bless", "guardian-of-faith");
		assertThat(catalog.subclassSpells(Subclass.BERSERKER)).isEmpty();
	}

	@Test
	void spellsAndWeaponsByKeyIgnoreTheUnknownOnes() {
		assertThat(catalog.spells(List.of("fireball", "vorpal-bolt"))).containsOnlyKeys("fireball")
				.containsValue(new CatalogSpell("fireball", "Fireball", 3,
						java.util.Set.of(CharacterClass.SORCERER, CharacterClass.WIZARD)));
		assertThat(catalog.existingWeapons(List.of("dagger", "vorpal-sword"))).containsExactly("dagger");
		assertThat(catalog.spells(List.of())).isEmpty();
		assertThat(catalog.existingWeapons(List.of())).isEmpty();
	}

	@Test
	void spellDetailsHaveTheFlagsAndEveryDiceRow() {
		CatalogSpellDetails flameStrike = catalog.spellDetails("flame-strike").orElseThrow();

		assertThat(flameStrike.spell().level()).isEqualTo(5);
		assertThat(flameStrike.ritual()).isFalse();
		assertThat(flameStrike.concentration()).isFalse();
		assertThat(flameStrike.attackKind()).isNull();
		assertThat(flameStrike.saveAbility()).isEqualTo(AbilityKey.DEX);
		assertThat(flameStrike.dice()).contains(
				new CatalogSpellDice(CatalogSpellDice.Effect.DAMAGE, 0, DamageType.FIRE,
						CatalogSpellDice.Scaling.SLOT, 5, 4, Die.D6, 0, false),
				new CatalogSpellDice(CatalogSpellDice.Effect.DAMAGE, 1, DamageType.RADIANT,
						CatalogSpellDice.Scaling.SLOT, 5, 4, Die.D6, 0, false));
		assertThat(flameStrike.dice()).hasSize(jdbc.queryForObject(
				"select count(*) from srd_spell_dice where spell_key = 'flame-strike'", Integer.class));

		CatalogSpellDetails cureWounds = catalog.spellDetails("cure-wounds").orElseThrow();
		assertThat(cureWounds.dice()).contains(new CatalogSpellDice(CatalogSpellDice.Effect.HEALING, 0, null,
				CatalogSpellDice.Scaling.SLOT, 1, 1, Die.D8, 0, true));

		CatalogSpellDetails detectMagic = catalog.spellDetails("detect-magic").orElseThrow();
		assertThat(detectMagic.ritual()).isTrue();
		assertThat(detectMagic.concentration()).isTrue();
		assertThat(detectMagic.dice()).isEmpty();

		assertThat(catalog.spellDetails("fire-bolt").orElseThrow().attackKind()).isEqualTo(AttackKind.RANGED);
		assertThat(catalog.spellDetails("vorpal-bolt")).isEmpty();
	}

	@Test
	void featuresOfTheClassWithOptionsAndCounts() {
		Map<String, CatalogFeature> warlock = catalog.features(CharacterClass.WARLOCK);

		assertThat(warlock.get("eldritch-invocations").choiceCounts()).first()
				.isEqualTo(new CatalogFeature.ChoiceCount(2, 2));
		assertThat(warlock.get("eldritch-invocations").options().get("eldritch-invocation-thirsting-blade"))
				.isEqualTo(new CatalogFeature.Option("eldritch-invocation-thirsting-blade", 5, "pact-of-the-blade", null));
		assertThat(warlock).containsKey("pact-of-the-blade"); // options are features too
		assertThat(warlock.values()).extracting(CatalogFeature::characterClass).containsOnly(CharacterClass.WARLOCK);
	}

	// ---------- weapons ----------

	@Test
	void weaponsAreMappedForAttacks() {
		Map<String, SrdWeaponEntity> weapons = weaponRepository.findAllByOrderByNameAsc().stream()
				.collect(java.util.stream.Collectors.toMap(SrdWeaponEntity::getKey, weapon -> weapon));

		assertThat(weapons.get("longsword")).satisfies(sword -> {
			assertThat(sword.getCategory()).isEqualTo(SrdWeaponEntity.Category.MARTIAL);
			assertThat(sword.getKind()).isEqualTo(AttackKind.MELEE);
			assertThat(sword.getDamageDiceCount()).isEqualTo(1);
			assertThat(sword.getDamageDie()).isEqualTo(Die.D8);
			assertThat(sword.getVersatileDie()).isEqualTo(Die.D10);
			assertThat(sword.getDamageType()).isEqualTo(DamageType.SLASHING);
			assertThat(sword.getProperties()).containsExactly(WeaponProperty.VERSATILE);
			assertThat(sword.getNormalRange()).isNull(); // melee: no range
		});
		assertThat(weapons.get("dagger")).satisfies(dagger -> {
			assertThat(dagger.getProperties()).containsExactlyInAnyOrder(
					WeaponProperty.FINESSE, WeaponProperty.LIGHT, WeaponProperty.THROWN);
			assertThat(dagger.getNormalRange()).isEqualTo(20); // thrown range
			assertThat(dagger.getLongRange()).isEqualTo(60);
		});
		assertThat(weapons.get("longbow")).satisfies(bow -> {
			assertThat(bow.getKind()).isEqualTo(AttackKind.RANGED);
			assertThat(bow.getNormalRange()).isEqualTo(150);
			assertThat(bow.getLongRange()).isEqualTo(600);
		});
		assertThat(weapons).doesNotContainKeys("net", "blowgun");
		assertThat(weapons.get("quarterstaff").getProperties()).containsExactly(WeaponProperty.VERSATILE); // no "monk"
	}

	// ---------- queries ----------

	/** The spell list loads classes and subclasses of all spells with one query each (SUBSELECT). */
	@Test
	void listingAllSpellsTakesThreeQueries() {
		Statistics statistics = em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
		em.clear();
		statistics.clear();

		List<SrdSpellEntity> spells = spellRepository.findAllByOrderByLevelAscNameAsc();
		spells.forEach(spell -> {
			spell.getClasses().size();
			spell.getSubclasses().size();
		});

		assertThat(spells).hasSize(319);
		assertThat(statistics.getPrepareStatementCount()).isEqualTo(3);
	}

	// ---------- helpers ----------

	/** "level: count die +bonus TYPE" (MOD instead of the type when the modifier is added). */
	private List<String> dice(String spell, String effect, int position) {
		return jdbc.queryForList("""
				select level || ': ' || dice_count || ' ' || coalesce(die, '-') || ' +' || bonus || ' '
				       || case when adds_modifier then 'MOD' else coalesce(damage_type, '') end
				from srd_spell_dice where spell_key = ? and effect = ? and position = ? order by level
				""", String.class, spell, effect, position);
	}

	/** cantrips, spells known, slots of levels 1–9. */
	private List<Integer> spellcasting(String characterClass, int level) {
		return jdbc.queryForObject("""
				select * from srd_class_spellcasting where character_class = ? and level = ?
				""", (rs, row) -> {
			List<Integer> values = new java.util.ArrayList<>();
			values.add((Integer) rs.getObject("cantrips_known"));
			values.add((Integer) rs.getObject("spells_known"));
			for (int slot = 1; slot <= 9; slot++) {
				values.add(rs.getInt("slots_level_" + slot));
			}
			return values;
		}, characterClass, level);
	}

	private SrdFeatureEntity feature(CharacterClass characterClass, String key) {
		return featureRepository.findByCharacterClassAndParentKeyIsNullOrderByLevelAscNameAsc(characterClass).stream()
				.filter(feature -> feature.getKey().equals(key))
				.findFirst()
				.orElseThrow();
	}
}
