package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityKey;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.AbilityValues;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.AttackKind;
import it.lorenzoscarpa.dnd.api.model.AttackOption;
import it.lorenzoscarpa.dnd.api.model.AttackRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DamageRequest;
import it.lorenzoscarpa.dnd.api.model.DamageType;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.Die;
import it.lorenzoscarpa.dnd.api.model.ExtraDamage;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.api.model.WeaponProperty;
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
 * The passive effects of the features in the sheet and in the damage taken, for sample characters
 * with the SRD data of PostgreSQL. The single rules are tested in PassiveEffectsTest; the active
 * effects are added with SQL, because the actions that start them (useFeature) come later.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PassiveEffectsServiceTest {

	@Autowired
	private CharacterService characterService;

	@Autowired
	private CombatService combatService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	// ---------- Open Hand monk, 14th level ----------

	@Test
	void monk() {
		CharacterSheet sheet = characterService.create(monkRequest(), owner);

		assertThat(sheet.getAttacksPerAction()).isEqualTo(2);
		assertThat(sheet.getEffectiveSpeed()).isEqualTo(55); // 30 + 25 Unarmored Movement
		// Diamond Soul: proficient in every save (+ 5 at 14th level)
		assertThat(sheet.getSavingThrows()).isEqualTo(new AbilityValues(6, 9, 7, 5, 8, 4));
		assertThat(sheet.getDefenses().getImmunities()).containsExactly(DamageType.POISON); // Purity of Body
		AttackOption unarmed = unarmedStrike(sheet);
		assertThat(unarmed.getToHitBonus()).isEqualTo(9); // DEX + 4, proficiency + 5
		assertThat(unarmed.getDamage()).isEqualTo(dice(1, Die.D8, 4));
		assertThat(unarmed.getBonusActionDamage()).isEqualTo(dice(1, Die.D8, 4));
		assertThat(attack(sheet, "Quarterstaff").getDamage()).isEqualTo(dice(1, Die.D8, 4)); // monk weapon
	}

	@Test
	void aMonkWithArmorLosesMartialArtsAndUnarmoredMovement() {
		CharacterSheet sheet = characterService.create(monkRequest().armorWorn(
				it.lorenzoscarpa.dnd.api.model.ArmorCategory.LIGHT), owner);

		assertThat(sheet.getEffectiveSpeed()).isEqualTo(30);
		assertThat(unarmedStrike(sheet).getDamage()).isEqualTo(dice(0, null, 2)); // 1 + STR 1
		assertThat(attack(sheet, "Quarterstaff").getDamage()).isEqualTo(dice(1, Die.D6, 4));
	}

	@Test
	void purityOfBodyIgnoresPoisonDamage() {
		UUID id = characterService.create(monkRequest(), owner).getId();

		assertThat(combatService.takeDamage(id, new DamageRequest(12, DamageType.POISON), owner).getDamageAfterDefenses())
				.isZero();
	}

	// ---------- Berserker barbarian, 11th level ----------

	@Test
	void barbarianWithoutRage() {
		CharacterSheet sheet = characterService.create(barbarianRequest(), owner);

		assertThat(sheet.getAttacksPerAction()).isEqualTo(2);
		assertThat(sheet.getEffectiveSpeed()).isEqualTo(40); // Fast Movement
		assertThat(sheet.getDefenses().getResistances()).isEmpty();
		AttackOption greataxe = attack(sheet, "Greataxe");
		assertThat(greataxe.getDamage()).isEqualTo(dice(1, Die.D12, 3));
		assertThat(greataxe.getCriticalExtraDice()).isEqualTo(1); // Brutal Critical
		assertThat(greataxe.getBonusActionDamage()).isNull();
	}

	@Test
	void ragingWithFrenzy() {
		UUID id = characterService.create(barbarianRequest(), owner).getId();
		addEffects(id, "RAGE", "FRENZY");

		CharacterSheet sheet = characterService.get(id, owner);

		assertThat(sheet.getDefenses().getResistances())
				.containsExactly(DamageType.BLUDGEONING, DamageType.PIERCING, DamageType.SLASHING);
		AttackOption greataxe = attack(sheet, "Greataxe");
		assertThat(greataxe.getDamage()).isEqualTo(dice(1, Die.D12, 6)); // + 3 at 11th level
		assertThat(greataxe.getBonusActionDamage()).isEqualTo(dice(1, Die.D12, 6));
		assertThat(unarmedStrike(sheet).getDamage()).isEqualTo(dice(0, null, 7));
	}

	@Test
	void rageHalvesThePhysicalDamageTaken() {
		UUID id = characterService.create(barbarianRequest(), owner).getId();
		addEffects(id, "RAGE");

		assertThat(combatService.takeDamage(id, new DamageRequest(11, DamageType.BLUDGEONING), owner)
				.getDamageAfterDefenses()).isEqualTo(5);
		assertThat(combatService.takeDamage(id, new DamageRequest(11, DamageType.FIRE), owner)
				.getDamageAfterDefenses()).isEqualTo(11);
	}

	// ---------- Devotion paladin, 11th level ----------

	@Test
	void paladin() {
		UUID id = characterService.create(paladinRequest(), owner).getId();
		addEffects(id, "SACRED_WEAPON");

		CharacterSheet sheet = characterService.get(id, owner);

		assertThat(sheet.getAttacksPerAction()).isEqualTo(2);
		// Aura of Protection: CHA + 3 to every save; WIS and CHA proficient (+ 4)
		assertThat(sheet.getSavingThrows()).isEqualTo(new AbilityValues(6, 3, 5, 3, 8, 10));
		AttackOption longsword = attack(sheet, "Longsword");
		assertThat(longsword.getToHitBonus()).isEqualTo(10); // STR 3 + 4 + Sacred Weapon 3
		assertThat(longsword.getDamage()).isEqualTo(dice(1, Die.D8, 5)); // Dueling
		assertThat(longsword.getExtraDamage()).containsExactly(new ExtraDamage("improved-divine-smite",
				dice(1, Die.D8, 0), DamageType.RADIANT));
		assertThat(longsword.getOncePerTurnDamage()).isEmpty();
	}

	@Test
	void theAuraNeedsAConsciousPaladin() {
		UUID id = characterService.create(paladinRequest(), owner).getId();
		jdbc.update("update characters set current_hp = 0 where id = ?", id);

		assertThat(characterService.get(id, owner).getSavingThrows().getSTR()).isEqualTo(3);
	}

	// ---------- rogue, 5th level ----------

	@Test
	void sneakAttackOnFinesseWeapons() {
		CharacterSheet sheet = characterService.create(new CharacterCreateRequest("Lia", Race.HUMAN,
				CharacterClass.ROGUE, Alignment.NEUTRAL, new AbilityScores(10, 16, 12, 12, 10, 10), 15, 30)
				.level(5)
				.attacks(List.of(
						new AttackRequest("Rapier", AttackKind.MELEE, AbilityKey.DEX, true, 1, Die.D8,
								DamageType.PIERCING).properties(Set.of(WeaponProperty.FINESSE)),
						new AttackRequest("Club", AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D4,
								DamageType.BLUDGEONING).properties(Set.of(WeaponProperty.LIGHT)))), owner);

		assertThat(attack(sheet, "Rapier").getOncePerTurnDamage())
				.containsExactly(new ExtraDamage("sneak-attack", dice(3, Die.D6, 0), null));
		assertThat(attack(sheet, "Club").getOncePerTurnDamage()).isEmpty();
		assertThat(attack(sheet, "Club").getBonusActionDamage()).isEqualTo(dice(1, Die.D4, 0));
		assertThat(sheet.getAttacksPerAction()).isEqualTo(1);
	}

	// ---------- helpers ----------

	/** STR 12, DEX 18, CON 14, INT 10, WIS 16, CHA 8. */
	private static CharacterCreateRequest monkRequest() {
		return new CharacterCreateRequest("Kai", Race.HUMAN, CharacterClass.MONK, Alignment.LAWFUL_NEUTRAL,
				new AbilityScores(12, 18, 14, 10, 16, 8), 16, 90)
				.subclass(Subclass.OPEN_HAND)
				.level(14)
				.attacks(List.of(new AttackRequest("Quarterstaff", AttackKind.MELEE, AbilityKey.DEX, true, 1, Die.D6,
						DamageType.BLUDGEONING).versatileDie(Die.D8).properties(Set.of(WeaponProperty.VERSATILE))
						.srdWeapon("quarterstaff")));
	}

	/** STR 16, CON 16; 11th level. */
	private static CharacterCreateRequest barbarianRequest() {
		return new CharacterCreateRequest("Grug", Race.HUMAN, CharacterClass.BARBARIAN, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 16, 10, 10, 8), 14, 120)
				.subclass(Subclass.BERSERKER)
				.level(11)
				.attacks(List.of(new AttackRequest("Greataxe", AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D12,
						DamageType.SLASHING).properties(Set.of(WeaponProperty.HEAVY, WeaponProperty.TWO_HANDED))));
	}

	/** STR 16, DEX 10, CON 14, INT 10, WIS 12, CHA 16; Dueling; 11th level. */
	private static CharacterCreateRequest paladinRequest() {
		return new CharacterCreateRequest("Aria", Race.HUMAN, CharacterClass.PALADIN, Alignment.LAWFUL_GOOD,
				new AbilityScores(16, 10, 14, 10, 12, 16), 18, 100)
				.subclass(Subclass.DEVOTION)
				.level(11)
				.armorWorn(it.lorenzoscarpa.dnd.api.model.ArmorCategory.HEAVY)
				.savingThrowProficiencies(Set.of(AbilityKey.WIS, AbilityKey.CHA))
				.featureChoices(Set.of(new it.lorenzoscarpa.dnd.api.model.FeatureChoice("paladin-fighting-style",
						"fighting-style-dueling")))
				.attacks(List.of(new AttackRequest("Longsword", AttackKind.MELEE, AbilityKey.STR, true, 1, Die.D8,
						DamageType.SLASHING).versatileDie(Die.D10).properties(Set.of(WeaponProperty.VERSATILE))));
	}

	private void addEffects(UUID id, String... effects) {
		for (String effect : effects) {
			jdbc.update("insert into character_active_effects (character_id, effect_key) values (?, ?)", id, effect);
		}
	}

	private static AttackOption attack(CharacterSheet sheet, String name) {
		return sheet.getAttackOptions().stream().filter(option -> option.getName().equals(name)).findFirst()
				.orElseThrow();
	}

	private static AttackOption unarmedStrike(CharacterSheet sheet) {
		return sheet.getAttackOptions().stream().filter(option -> option.getAttackId() == null).findFirst()
				.orElseThrow();
	}

	private static DiceRoll dice(int count, Die die, int bonus) {
		return new DiceRoll().count(count).die(die).bonus(bonus);
	}
}
