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
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;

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

	// ---------- not yet ----------

	@Test
	void theFeaturesOfTheCastersComeLater() {
		UUID id = create(new CharacterCreateRequest("Lyra", Race.HUMAN, CharacterClass.BARD, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 12, 10, 10, 16), 12, 10));

		assertThatExceptionOfType(ResponseStatusException.class)
				.isThrownBy(() -> combatService.useFeature(id, new FeatureUseRequest("bardic-inspiration-d6"), owner))
				.satisfies(exception -> assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_IMPLEMENTED));
	}

	// ---------- helpers ----------

	private UUID create(CharacterCreateRequest request) {
		return characterService.create(request, owner).getId();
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
