package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.Condition;
import it.lorenzoscarpa.dnd.api.model.DamageType;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.Die;
import it.lorenzoscarpa.dnd.api.model.FeatureEffect;
import it.lorenzoscarpa.dnd.api.model.FeatureUseRequest;
import it.lorenzoscarpa.dnd.api.model.FeatureUseResult;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Resource;
import it.lorenzoscarpa.dnd.api.model.SpellDamage;
import it.lorenzoscarpa.dnd.api.model.SpellSlotLevel;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * {@code useFeature} through the service and PostgreSQL: what is saved, the version, the errors.
 * The rules of each feature are tested in FeatureUseRulesTest; permissions and HTTP come with the
 * permission tests.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class FeatureUseServiceTest {

	@Autowired
	private CombatService combatService;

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

	// ---------- barbarian ----------

	@Test
	void rageIsSavedWithFrenzyAndEndsTheConcentration() {
		UUID id = create(barbarian());
		jdbc.update("update characters set concentration_spell = 'bless' where id = ?", id);

		FeatureUseResult result = combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(true), owner);

		CharacterSheet sheet = result.getCharacter();
		assertThat(sheet.getActiveEffects()).containsExactly("FRENZY", "RAGE");
		assertThat(sheet.getResources()).contains(new Resource("RAGE", "Rage", 3, 1,
				it.lorenzoscarpa.dnd.api.model.Recharge.LONG_REST));
		assertThat(sheet.getConcentration()).isNull();
		assertThat(sheet.getVersion()).isEqualTo(1);
		assertThat(result.getEffect()).isEqualTo(new FeatureEffect(null, null, null, null));
		CharacterSheet saved = characterService.get(id, owner);
		assertThat(saved.getActiveEffects()).isEqualTo(sheet.getActiveEffects());
		assertThat(saved.getResources()).isEqualTo(sheet.getResources());
	}

	@Test
	void rageAlreadyActiveChangesNothing() {
		UUID id = create(barbarian());
		combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(false), owner);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(false), owner))
				.withMessage("RAGE is already active");
		assertThat(characterService.get(id, owner).getVersion()).isEqualTo(1);
	}

	@Test
	void fieldErrorsAreSortedByField() {
		UUID id = create(barbarian());

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.useFeature(id, new FeatureUseRequest("rage").self(true).amount(3), owner))
				.satisfies(exception -> assertThat(exception.getErrors()).containsExactly(
						new InvalidField("amount", "is not used by rage: must be absent"),
						new InvalidField("frenzy", "is required by rage"),
						new InvalidField("self", "is not used by rage: must be absent")));
	}

	// ---------- fighter ----------

	@Test
	void secondWindHealsAndSpendsTheUse() {
		UUID id = create(fighter().currentHp(10));

		FeatureUseResult result = combatService.useFeature(id, new FeatureUseRequest("second-wind").roll(6), owner);

		assertThat(result.getEffect().getHpHealed()).isEqualTo(9); // 6 + 3rd level
		assertThat(result.getCharacter().getCurrentHp()).isEqualTo(19);
		assertThat(result.getCharacter().getResources()).contains(new Resource("SECOND_WIND", "Second Wind", 1, 1,
				it.lorenzoscarpa.dnd.api.model.Recharge.SHORT_REST));
	}

	@Test
	void aFeatureTheCharacterDoesNotHaveIsNotFound() {
		UUID id = create(fighter());

		assertThatExceptionOfType(FeatureNotFoundException.class)
				.isThrownBy(() -> combatService.useFeature(id, new FeatureUseRequest("rage"), owner))
				.withMessage("The character has no feature rage");
		// a feature of a higher level
		assertThatExceptionOfType(FeatureNotFoundException.class)
				.isThrownBy(() -> combatService.useFeature(id, new FeatureUseRequest("indomitable-1-use"), owner));
	}

	@Test
	void anUnconsciousFighterCannotUseSecondWind() {
		UUID id = create(fighter());
		jdbc.update("update characters set current_hp = 0 where id = ?", id);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.useFeature(id, new FeatureUseRequest("second-wind").roll(6), owner))
				.withMessage("An unconscious character cannot use second-wind");
	}

	@Test
	void aDeadCharacterCannotUseFeatures() {
		UUID id = create(fighter());
		jdbc.update("update characters set current_hp = 0, dead = true where id = ?", id);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.useFeature(id, new FeatureUseRequest("action-surge-1-use"), owner))
				.withMessage("A dead character cannot use features");
	}

	// ---------- monk ----------

	@Test
	void stillnessOfMindEndsTheConditions() {
		UUID id = create(monk());
		combatService.addCondition(id, it.lorenzoscarpa.dnd.character.Condition.FRIGHTENED, owner);
		combatService.addCondition(id, it.lorenzoscarpa.dnd.character.Condition.PRONE, owner);

		CharacterSheet sheet = combatService.useFeature(id, new FeatureUseRequest("stillness-of-mind"), owner)
				.getCharacter();

		assertThat(sheet.getConditions()).containsExactly(Condition.PRONE);
	}

	@Test
	void stunningStrikeSpendsKiAndShowsTheDc() {
		UUID id = create(monk());

		FeatureUseResult result = combatService.useFeature(id, new FeatureUseRequest("stunning-strike"), owner);

		// 8 + proficiency 3 + WIS 3
		assertThat(result.getEffect()).isEqualTo(new FeatureEffect(null,
				it.lorenzoscarpa.dnd.api.model.AbilityKey.CON, 14, null));
		assertThat(result.getCharacter().getResources())
				.filteredOn(resource -> resource.getKey().equals("KI"))
				.singleElement()
				.satisfies(ki -> assertThat(ki.getUsed()).isEqualTo(1));
	}

	// ---------- paladin ----------

	@Test
	void divineSmiteSpendsTheSlotAndReturnsTheDice() {
		UUID id = create(paladin());

		FeatureUseResult result = combatService.useFeature(id,
				new FeatureUseRequest("divine-smite").slotLevel(2).undeadOrFiend(true), owner);

		assertThat(result.getEffect().getDamage()).isEqualTo(new SpellDamage()
				.roll(new DiceRoll().count(4).die(Die.D8).bonus(0))
				.damageType(DamageType.RADIANT));
		assertThat(result.getCharacter().getSpellSlots()).contains(new SpellSlotLevel(2, 2, 1));
	}

	@Test
	void layOnHandsOnItself() {
		UUID id = create(paladin().currentHp(20));

		FeatureUseResult result = combatService.useFeature(id,
				new FeatureUseRequest("lay-on-hands").amount(10).self(true), owner);

		assertThat(result.getCharacter().getCurrentHp()).isEqualTo(30);
		assertThat(result.getCharacter().getResources())
				.filteredOn(resource -> resource.getKey().equals("LAY_ON_HANDS"))
				.singleElement()
				.satisfies(pool -> assertThat(pool.getUsed()).isEqualTo(10));
	}

	// ---------- sorcerer and warlock ----------

	@Test
	void aCreatedSlotIsSavedAmongTheExtraSlots() {
		UUID id = create(sorcerer());

		CharacterSheet sheet = combatService.useFeature(id,
				new FeatureUseRequest("flexible-casting-creating-spell-slots").slotLevel(2), owner).getCharacter();

		// 5th level: 3 slots of 2nd level, + 1 created for 3 points
		assertThat(sheet.getSpellSlots()).contains(new SpellSlotLevel(2, 4, 0));
		assertThat(sorceryPointsSpent(sheet)).isEqualTo(3);
	}

	@Test
	void aConvertedSlotGivesBackThePoints() {
		UUID id = create(sorcerer());
		combatService.useFeature(id, new FeatureUseRequest("flexible-casting-creating-spell-slots").slotLevel(3),
				owner); // 5 points

		CharacterSheet sheet = combatService.useFeature(id,
				new FeatureUseRequest("flexible-casting-converting-spell-slot").slotLevel(2), owner).getCharacter();

		assertThat(sorceryPointsSpent(sheet)).isEqualTo(3);
		assertThat(sheet.getSpellSlots()).contains(new SpellSlotLevel(2, 3, 1));
	}

	@Test
	void eldritchMasterRecoversThePactSlots() {
		UUID id = create(new CharacterCreateRequest("Vex", Race.HUMAN, CharacterClass.WARLOCK, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 20), 12, 120).level(20));
		jdbc.update("update characters set pact_slots_used = 4 where id = ?", id);

		CharacterSheet sheet = combatService.useFeature(id, new FeatureUseRequest("eldritch-master"), owner)
				.getCharacter();

		assertThat(sheet.getPactMagic().getUsed()).isZero();
	}

	// ---------- races ----------

	@Test
	void breathWeaponReturnsTheDamageOfTheAncestry() {
		UUID id = create(new CharacterCreateRequest("Rhok", Race.DRAGONBORN, CharacterClass.FIGHTER, Alignment.NEUTRAL,
				new AbilityScores(16, 10, 14, 8, 10, 12), 16, 12)
				.draconicAncestry(it.lorenzoscarpa.dnd.api.model.DraconicAncestry.RED));

		FeatureUseResult result = combatService.useFeature(id, new FeatureUseRequest("breath-weapon"), owner);

		// 1st level, red ancestry: 2d6 fire, DEX save (the DC is tested in FeatureUseRulesTest)
		assertThat(result.getEffect().getDamage()).isEqualTo(new SpellDamage()
				.roll(new DiceRoll().count(2).die(Die.D6).bonus(0))
				.damageType(DamageType.FIRE));
		assertThat(result.getEffect().getSaveAbility()).isEqualTo(it.lorenzoscarpa.dnd.api.model.AbilityKey.DEX);
		assertThat(result.getCharacter().getResources()).contains(new Resource("BREATH_WEAPON", "Breath Weapon", 1, 1,
				it.lorenzoscarpa.dnd.api.model.Recharge.SHORT_REST));
	}

	// ---------- helpers ----------

	private UUID create(CharacterCreateRequest request) {
		return characterService.create(request, owner).getId();
	}

	/** 5th level, CHA 16: 5 sorcery points. */
	private static CharacterCreateRequest sorcerer() {
		return new CharacterCreateRequest("Zia", Race.HUMAN, CharacterClass.SORCERER, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 16), 12, 32)
				.subclass(Subclass.DRACONIC)
				.level(5);
	}

	private static int sorceryPointsSpent(CharacterSheet sheet) {
		return sheet.getResources().stream()
				.filter(resource -> resource.getKey().equals("SORCERY_POINTS"))
				.findFirst()
				.orElseThrow()
				.getUsed();
	}

	private static CharacterCreateRequest barbarian() {
		return new CharacterCreateRequest("Grug", Race.HUMAN, CharacterClass.BARBARIAN, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 8), 14, 40)
				.subclass(Subclass.BERSERKER)
				.level(3);
	}

	private static CharacterCreateRequest fighter() {
		return new CharacterCreateRequest("Mira", Race.HUMAN, CharacterClass.FIGHTER, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 8), 16, 30)
				.level(3);
	}

	/** WIS 16 (+ 3), 7th level (Stillness of Mind). */
	private static CharacterCreateRequest monk() {
		return new CharacterCreateRequest("Kai", Race.HUMAN, CharacterClass.MONK, Alignment.LAWFUL_NEUTRAL,
				new AbilityScores(12, 16, 14, 10, 16, 8), 16, 45)
				.level(7);
	}

	/** 5th level: Lay on Hands 25 points, 4 + 2 spell slots. */
	private static CharacterCreateRequest paladin() {
		return new CharacterCreateRequest("Aria", Race.HUMAN, CharacterClass.PALADIN, Alignment.LAWFUL_GOOD,
				new AbilityScores(16, 10, 14, 10, 12, 16), 18, 44)
				.level(5);
	}
}
