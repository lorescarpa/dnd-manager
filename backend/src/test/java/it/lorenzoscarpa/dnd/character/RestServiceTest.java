package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.ActionCost;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CustomFeature;
import it.lorenzoscarpa.dnd.api.model.CustomFeatureRequest;
import it.lorenzoscarpa.dnd.api.model.DamageRequest;
import it.lorenzoscarpa.dnd.api.model.DamageType;
import it.lorenzoscarpa.dnd.api.model.DeathSaves;
import it.lorenzoscarpa.dnd.api.model.LongRestRequest;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Recharge;
import it.lorenzoscarpa.dnd.api.model.ShortRestRequest;
import it.lorenzoscarpa.dnd.api.model.SlotRecovery;
import it.lorenzoscarpa.dnd.api.model.VitalStatus;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Rests and spent uses of custom features through the service and PostgreSQL. The rules are in
 * RestRulesTest and CustomFeatureEntityTest; permissions and HTTP in CombatIntegrationTest.
 * Not @Transactional, as CombatServiceTest.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RestServiceTest {

	private static final int MAX_HP = 40;

	@Autowired
	private CombatService combatService;

	@Autowired
	private CharacterService characterService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID owner;
	private UUID id;

	/** Level 5 human fighter (d10 hit dice), CON 14 (+2), with a feature for every recharge. */
	@BeforeEach
	void createFighter() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
		id = characterService.create(new CharacterCreateRequest("Mira", Race.HUMAN, CharacterClass.FIGHTER,
				Alignment.NEUTRAL, new AbilityScores(16, 12, 14, 10, 10, 8), 16, MAX_HP)
				.level(5)
				.customFeatures(List.of(
						feature("Short", 2, Recharge.SHORT_REST),
						feature("Long", 1, Recharge.LONG_REST),
						feature("Never", 3, Recharge.NONE),
						new CustomFeatureRequest("Unlimited", ActionCost.PASSIVE))), owner).getId();
	}

	// ---------- uses spent ----------

	@Test
	void usesSpentAreSavedAndIncrementTheVersion() {
		CharacterSheet sheet = combatService.setCustomFeatureUsesSpent(id, featureId("Short"), 1, owner);

		assertThat(usesSpent(sheet, "Short")).isEqualTo(1);
		assertThat(sheet.getVersion()).isEqualTo(1);
		assertThat(characterService.get(id, owner)).isEqualTo(sheet);
	}

	@Test
	void sameUsesSpentKeepTheVersion() {
		assertThat(combatService.setCustomFeatureUsesSpent(id, featureId("Short"), 0, owner).getVersion()).isZero();
	}

	@Test
	void usesAboveTheMaximumAreRejected() {
		UUID feature = featureId("Short");

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.setCustomFeatureUsesSpent(id, feature, 3, owner));
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.setCustomFeatureUsesSpent(id, featureId("Unlimited"), 0, owner));
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	@Test
	void featureOfAnotherCharacterIsNotFound() {
		UUID otherFeature = otherCharacterFeature();

		assertThatExceptionOfType(CustomFeatureNotFoundException.class)
				.isThrownBy(() -> combatService.setCustomFeatureUsesSpent(id, otherFeature, 1, owner));
		assertThatExceptionOfType(CustomFeatureNotFoundException.class)
				.isThrownBy(() -> combatService.setCustomFeatureUsesSpent(id, UUID.randomUUID(), 1, owner));
	}

	@Test
	void usesCanBeSetWhileDead() {
		combatService.setExhaustion(id, 6, owner);

		assertThat(usesSpent(combatService.setCustomFeatureUsesSpent(id, featureId("Never"), 2, owner), "Never"))
				.isEqualTo(2);
	}

	// ---------- short rest ----------

	@Test
	void shortRestSpendsHitDiceAndRechargesShortRestFeatures() {
		damage(30); // 10 HP
		spendAllUses();

		CharacterSheet sheet = combatService.shortRest(id, new ShortRestRequest(List.of(1, 8)), owner);

		assertThat(sheet.getCurrentHp()).isEqualTo(10 + 3 + 10); // each die + CON 2
		assertThat(sheet.getHitDiceSpent()).isEqualTo(2);
		assertThat(usesSpent(sheet, "Short")).isZero();
		assertThat(usesSpent(sheet, "Long")).isEqualTo(1);
		assertThat(usesSpent(sheet, "Never")).isEqualTo(3);
	}

	@Test
	void shortRestThatOnlyRechargesAFeatureIncrementsTheVersion() {
		combatService.setCustomFeatureUsesSpent(id, featureId("Short"), 2, owner);

		CharacterSheet sheet = combatService.shortRest(id, new ShortRestRequest(List.of()), owner);

		assertThat(usesSpent(sheet, "Short")).isZero();
		assertThat(sheet.getVersion()).isEqualTo(2);
	}

	@Test
	void shortRestThatChangesNothingKeepsTheVersion() {
		assertThat(combatService.shortRest(id, new ShortRestRequest(List.of()), owner).getVersion()).isZero();
	}

	@Test
	void shortRestAt0HpWakesUp() {
		damage(MAX_HP);

		CharacterSheet sheet = combatService.shortRest(id, new ShortRestRequest(List.of(4)), owner);

		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.CONSCIOUS);
		assertThat(sheet.getCurrentHp()).isEqualTo(6);
	}

	@Test
	void rollAboveTheHitDieIsRejectedOnItsIndex() {
		// 11 is valid for the contract (max 12) but not for a d10.
		ShortRestRequest request = new ShortRestRequest(List.of(10, 11));

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.shortRest(id, request, owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("hitDiceRolls[1]", "must be between 1 and 10 (hit die D10)")));
	}

	@Test
	void slotRecoveryWithoutTheFeatureIsRejected() {
		ShortRestRequest request = new ShortRestRequest(List.of()).slotRecovery(List.of(new SlotRecovery(1, 1)));

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.shortRest(id, request, owner))
				.withMessage("The character has no arcane-recovery or natural-recovery: it cannot recover spell slots");
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	@Test
	void songOfRestWithoutHitDiceAndRepeatedLevelsAreRejectedSortedByField() {
		ShortRestRequest request = new ShortRestRequest(List.of()).songOfRestRoll(4)
				.slotRecovery(List.of(new SlotRecovery(1, 1), new SlotRecovery(1, 1)));

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.shortRest(id, request, owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("slotRecovery", "has level 1 more than once"),
						new InvalidField("songOfRestRoll", "requires at least one hit die spent")));
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	@Test
	void fiendishResilienceWithoutTheFeatureIsRejected() {
		damage(5);
		int version = characterService.get(id, owner).getVersion();

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.longRest(id, new LongRestRequest().fiendishResilience(DamageType.FIRE),
						owner))
				.withMessage("The character has no fiendish-resilience");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.shortRest(id,
						new ShortRestRequest(List.of()).fiendishResilience(DamageType.FIRE), owner))
				.withMessage("The character has no fiendish-resilience");
		assertThat(characterService.get(id, owner).getVersion()).isEqualTo(version);
	}

	@Test
	void longRestWithAnEmptyBodyIsALongRest() {
		damage(5);

		CharacterSheet sheet = combatService.longRest(id, new LongRestRequest(), owner);

		assertThat(sheet.getCurrentHp()).isEqualTo(sheet.getEffectiveMaxHp());
	}

	@Test
	void notEnoughHitDiceChangesNothing() {
		jdbc.update("update characters set hit_dice_spent = 4 where id = ?", id);
		spendAllUses();
		long version = characterService.get(id, owner).getVersion();

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.shortRest(id, new ShortRestRequest(List.of(5, 5)), owner))
				.withMessage("Not enough hit dice: 2 spent, 1 available");

		CharacterSheet sheet = characterService.get(id, owner);
		assertThat(sheet.getVersion()).isEqualTo(version);
		assertThat(usesSpent(sheet, "Short")).isEqualTo(2); // rolled back with the rest
	}

	// ---------- long rest ----------

	@Test
	void longRestRestoresEverythingItShould() {
		damage(30);
		combatService.setTemporaryHp(id, 5, owner);
		combatService.setExhaustion(id, 4, owner); // HP lowered to 10, max 20
		jdbc.update("update characters set hit_dice_spent = 5 where id = ?", id);
		jdbc.update("insert into character_conditions (character_id, condition) values (?, 'POISONED')", id);
		spendAllUses();

		CharacterSheet sheet = combatService.longRest(id, owner);

		assertThat(sheet.getExhaustion()).isEqualTo(3);
		assertThat(sheet.getCurrentHp()).isEqualTo(MAX_HP); // max of exhaustion 3
		assertThat(sheet.getTemporaryHp()).isZero();
		assertThat(sheet.getHitDiceSpent()).isEqualTo(3); // 5 - 5 / 2
		assertThat(sheet.getDeathSaves()).isEqualTo(new DeathSaves(0, 0));
		assertThat(usesSpent(sheet, "Short")).isZero();
		assertThat(usesSpent(sheet, "Long")).isZero();
		assertThat(usesSpent(sheet, "Never")).isEqualTo(3);
		assertThat(sheet.getConditions()) // conditions are not ended by a rest
				.containsExactly(it.lorenzoscarpa.dnd.api.model.Condition.POISONED);
	}

	@Test
	void longRestAt0HpOrDeadIsRejected() {
		damage(MAX_HP);
		combatService.stabilize(id, owner);
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.longRest(id, owner))
				.withMessage("A long rest requires at least 1 hit point");

		combatService.heal(id, 10, owner);
		combatService.setExhaustion(id, 6, owner); // dead with 10 HP
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.longRest(id, owner))
				.withMessage("A dead character cannot rest");
	}

	// ---------- row lock ----------

	/** Each rest spends one die: with the lock every die is counted, none is spent twice. */
	@Test
	void concurrentShortRestsSpendEveryHitDie() throws Exception {
		damage(30);
		int requests = 5;
		CountDownLatch start = new CountDownLatch(1);
		ExecutorService executor = Executors.newFixedThreadPool(requests);
		try {
			List<Future<CharacterSheet>> results = new ArrayList<>();
			for (int i = 0; i < requests; i++) {
				results.add(executor.submit(() -> {
					start.await();
					return combatService.shortRest(id, new ShortRestRequest(List.of(1)), owner);
				}));
			}
			start.countDown();
			for (Future<CharacterSheet> result : results) {
				result.get();
			}
		} finally {
			executor.shutdownNow();
		}

		CharacterSheet sheet = characterService.get(id, owner);
		assertThat(sheet.getHitDiceSpent()).isEqualTo(requests);
		assertThat(sheet.getCurrentHp()).isEqualTo(10 + 3 * requests);
	}

	// ---------- helpers ----------

	private static CustomFeatureRequest feature(String name, int maxUses, Recharge recharge) {
		return new CustomFeatureRequest(name, ActionCost.BONUS_ACTION).maxUses(maxUses).recharge(recharge);
	}

	private UUID otherCharacterFeature() {
		return characterService.create(new CharacterCreateRequest("Other", Race.HUMAN, CharacterClass.FIGHTER,
				Alignment.NEUTRAL, new AbilityScores(10, 10, 10, 10, 10, 10), 10, 10)
				.customFeatures(List.of(feature("Short", 1, Recharge.SHORT_REST))), owner)
				.getCustomFeatures().get(0).getId();
	}

	private UUID featureId(String name) {
		return feature(characterService.get(id, owner), name).getId();
	}

	private static CustomFeature feature(CharacterSheet sheet, String name) {
		return sheet.getCustomFeatures().stream().filter(f -> f.getName().equals(name)).findFirst().orElseThrow();
	}

	private static int usesSpent(CharacterSheet sheet, String name) {
		return feature(sheet, name).getUsesSpent();
	}

	private void spendAllUses() {
		jdbc.update("update custom_features set uses_spent = max_uses where character_id = ? and max_uses is not null",
				id);
	}

	private void damage(int amount) {
		combatService.takeDamage(id, new DamageRequest(amount, DamageType.SLASHING), owner);
	}
}
