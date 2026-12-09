package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DamageRequest;
import it.lorenzoscarpa.dnd.api.model.DamageResult;
import it.lorenzoscarpa.dnd.api.model.DamageType;
import it.lorenzoscarpa.dnd.api.model.FeatureUseRequest;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Resource;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.api.model.VitalStatus;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * The features inside the other combat actions, through the service and PostgreSQL: Relentless Rage
 * and Relentless Endurance with the damage, the effects that end at 0 HP, the exhaustion of Frenzy.
 * The single rules are in FeatureCombatRulesTest.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class DamageFeaturesServiceTest {

	@Autowired
	private CombatService combatService;

	@Autowired
	private CharacterService characterService;

	@Autowired
	private UserRepository userRepository;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	// ---------- Relentless Rage ----------

	@Test
	void relentlessRageKeepsTheBarbarianStandingAndRaging() {
		UUID id = create(barbarian().currentHp(10));
		combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(false), owner);

		// fire is not resisted by Rage: 15 drops to 0 HP; DC 10
		DamageResult result = combatService.takeDamage(id, fire(15).relentlessRageSave(10), owner);

		assertThat(result.getRelentlessRageUsed()).isTrue();
		assertThat(result.getHpLost()).isEqualTo(9);
		CharacterSheet sheet = result.getCharacter();
		assertThat(sheet.getCurrentHp()).isEqualTo(1);
		assertThat(sheet.getActiveEffects()).containsExactly("RAGE");
		assertThat(sheet.getResources()).contains(new Resource("RELENTLESS_RAGE", "Relentless Rage", null, 1,
				it.lorenzoscarpa.dnd.api.model.Recharge.SHORT_REST));
	}

	@Test
	void aFailedSaveEndsRageAndFrenzyExhausts() {
		UUID id = create(barbarian().currentHp(10));
		combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(true), owner);

		DamageResult result = combatService.takeDamage(id, fire(15).relentlessRageSave(9), owner);

		assertThat(result.getRelentlessRageUsed()).isFalse();
		CharacterSheet sheet = result.getCharacter();
		assertThat(sheet.getCurrentHp()).isZero();
		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.UNCONSCIOUS);
		assertThat(sheet.getActiveEffects()).isEmpty();
		assertThat(sheet.getExhaustion()).isEqualTo(1);
		assertThat(characterService.get(id, owner).getExhaustion()).isEqualTo(1);
	}

	@Test
	void relentlessRageWithoutTheFeatureChangesNothing() {
		UUID id = create(barbarian().level(10));

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.takeDamage(id, fire(5).relentlessRageSave(20), owner))
				.withMessage("The character has no relentless-rage");
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	// ---------- Relentless Endurance ----------

	@Test
	void relentlessEnduranceOncePerLongRest() {
		UUID id = create(new CharacterCreateRequest("Grosh", Race.HALF_ORC, CharacterClass.FIGHTER,
				Alignment.NEUTRAL, new AbilityScores(16, 12, 14, 10, 10, 8), 16, 30).currentHp(10));

		DamageResult first = combatService.takeDamage(id, fire(12).useRelentlessEndurance(true), owner);

		assertThat(first.getRelentlessEnduranceUsed()).isTrue();
		assertThat(first.getCharacter().getCurrentHp()).isEqualTo(1);
		assertThat(first.getCharacter().getResources()).contains(new Resource("RELENTLESS_ENDURANCE",
				"Relentless Endurance", 1, 1, it.lorenzoscarpa.dnd.api.model.Recharge.LONG_REST));

		DamageResult second = combatService.takeDamage(id, fire(3).useRelentlessEndurance(true), owner);

		assertThat(second.getRelentlessEnduranceUsed()).isFalse();
		assertThat(second.getCharacter().getCurrentHp()).isZero();
	}

	// ---------- Frenzy ----------

	@Test
	void endingFrenzyAloneLeavesRageWithoutExhaustion() {
		UUID id = create(barbarian());
		combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(true), owner);

		CharacterSheet sheet = combatService.endActiveEffect(id, "FRENZY", owner);

		assertThat(sheet.getActiveEffects()).containsExactly("RAGE");
		assertThat(sheet.getExhaustion()).isZero();
	}

	@Test
	void endingRageWithFrenzyAddsOneExhaustion() {
		UUID id = create(barbarian());
		combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(true), owner);

		CharacterSheet sheet = combatService.endActiveEffect(id, "RAGE", owner);

		assertThat(sheet.getActiveEffects()).isEmpty();
		assertThat(sheet.getExhaustion()).isEqualTo(1);
		// idempotent: Rage is no longer active
		assertThat(combatService.endActiveEffect(id, "RAGE", owner).getExhaustion()).isEqualTo(1);
	}

	@Test
	void theLongRestAddsTheExhaustionOfFrenzyBeforeReducingIt() {
		UUID id = create(barbarian());
		combatService.setExhaustion(id, 2, owner);
		combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(true), owner);

		CharacterSheet sheet = combatService.longRest(id, owner);

		assertThat(sheet.getExhaustion()).isEqualTo(2); // + 1 - 1
		assertThat(sheet.getActiveEffects()).isEmpty();
	}

	@Test
	void frenzyAtExhaustionFiveKillsInTheLongRest() {
		UUID id = create(barbarian().currentHp(10));
		combatService.setExhaustion(id, 5, owner);
		combatService.useFeature(id, new FeatureUseRequest("rage").frenzy(true), owner);

		CharacterSheet sheet = combatService.longRest(id, owner);

		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.DEAD);
		assertThat(sheet.getExhaustion()).isEqualTo(6);
		assertThat(sheet.getCurrentHp()).isEqualTo(10); // the rest is not applied
		assertThat(sheet.getActiveEffects()).isEmpty();
	}

	// ---------- effects at 0 HP and at death ----------

	@Test
	void deathByExhaustionEndsEmptyBody() {
		UUID id = create(new CharacterCreateRequest("Kai", Race.HUMAN, CharacterClass.MONK, Alignment.LAWFUL_NEUTRAL,
				new AbilityScores(12, 16, 14, 10, 16, 8), 16, 100).level(18));
		combatService.useFeature(id, new FeatureUseRequest("empty-body"), owner);

		CharacterSheet sheet = combatService.setExhaustion(id, 6, owner);

		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.DEAD);
		assertThat(sheet.getActiveEffects()).isEmpty();
	}

	// ---------- helpers ----------

	private UUID create(CharacterCreateRequest request) {
		return characterService.create(request, owner).getId();
	}

	private static DamageRequest fire(int amount) {
		return new DamageRequest(amount, DamageType.FIRE);
	}

	/** 11th level Berserker (Relentless Rage), 100 HP. */
	private static CharacterCreateRequest barbarian() {
		return new CharacterCreateRequest("Grug", Race.HUMAN, CharacterClass.BARBARIAN, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 8), 14, 100)
				.subclass(Subclass.BERSERKER)
				.level(11);
	}
}
