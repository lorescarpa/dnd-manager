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
import it.lorenzoscarpa.dnd.api.model.DeathSaves;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Subrace;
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
 * Combat actions through the service and PostgreSQL: what is saved, the version, the row lock.
 * The single rules are in CombatRulesTest; permissions and HTTP in CombatIntegrationTest.
 *
 * <p>Not @Transactional: every call is a real transaction (needed for the concurrency test), and
 * every test uses a new user.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CombatServiceTest {

	private static final int MAX_HP = 20;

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

	@BeforeEach
	void createDwarf() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
		id = characterService.create(new CharacterCreateRequest("Thorin", Race.DWARF, CharacterClass.FIGHTER,
				Alignment.LAWFUL_GOOD, new AbilityScores(16, 12, 14, 10, 10, 8), 16, MAX_HP)
				.subrace(Subrace.HILL_DWARF), owner).getId();
	}

	// ---------- damage ----------

	@Test
	void damageIsSavedAndIncrementsTheVersion() {
		DamageResult result = combatService.takeDamage(id, damage(5, "SLASHING"), owner);

		assertThat(result.getCharacter().getCurrentHp()).isEqualTo(15);
		assertThat(result.getCharacter().getVersion()).isEqualTo(1);
		assertThat(result.getHpLost()).isEqualTo(5);
		assertThat(result.getConcentrationCheckDc()).isNull(); // no concentration yet
		assertThat(result.getRelentlessEnduranceUsed()).isFalse();
		assertThat(characterService.get(id, owner)).isEqualTo(result.getCharacter());
	}

	@Test
	void racialResistanceIsAppliedFromTheSavedRace() {
		DamageResult result = combatService.takeDamage(id, damage(9, "POISON"), owner);

		assertThat(result.getDamageAfterDefenses()).isEqualTo(4); // Dwarven Resilience
		assertThat(result.getCharacter().getCurrentHp()).isEqualTo(16);
	}

	@Test
	void temporaryHpAreSpentBeforeHp() {
		combatService.setTemporaryHp(id, 4, owner);

		DamageResult result = combatService.takeDamage(id, damage(6, "FIRE"), owner);

		assertThat(result.getTemporaryHpLost()).isEqualTo(4);
		assertThat(result.getCharacter().getTemporaryHp()).isZero();
		assertThat(result.getCharacter().getCurrentHp()).isEqualTo(18);
	}

	@Test
	void relentlessEnduranceIsRejectedAndNothingChanges() {
		DamageRequest request = damage(5, "SLASHING").useRelentlessEndurance(true);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.takeDamage(id, request, owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(new InvalidField("useRelentlessEndurance",
						"automated features are not available yet: must be false")));
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	@Test
	void relentlessRageSaveIsRejectedSortedByFieldAndNothingChanges() {
		DamageRequest request = damage(5, "SLASHING").relentlessRageSave(15).useRelentlessEndurance(true);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.takeDamage(id, request, owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("relentlessRageSave", "is not available yet: it comes with the automated features; must be absent"),
						new InvalidField("useRelentlessEndurance", "automated features are not available yet: must be false")));
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	@Test
	void damageResultReportsRelentlessRageAsUnused() {
		assertThat(combatService.takeDamage(id, damage(5, "SLASHING"), owner).getRelentlessRageUsed()).isFalse();
	}

	// ---------- 0 HP and death saves ----------

	@Test
	void fromDroppingTo0HpToStableAndBack() {
		CharacterSheet sheet = combatService.takeDamage(id, damage(25, "SLASHING"), owner).getCharacter();
		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.UNCONSCIOUS);
		assertThat(sheet.getEffectiveSpeed()).isZero();

		sheet = combatService.rollDeathSave(id, 5, owner);
		assertThat(sheet.getDeathSaves()).isEqualTo(new DeathSaves(0, 1));

		sheet = combatService.takeDamage(id, damage(1, "SLASHING").critical(true), owner).getCharacter();
		assertThat(sheet.getDeathSaves()).isEqualTo(new DeathSaves(0, 3));
		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.DEAD);
	}

	@Test
	void stabilizeThenHeal() {
		combatService.takeDamage(id, damage(MAX_HP, "SLASHING"), owner);

		CharacterSheet stable = combatService.stabilize(id, owner);
		assertThat(stable.getVitalStatus()).isEqualTo(VitalStatus.STABLE);
		assertThat(stable.getCurrentHp()).isZero();

		CharacterSheet healed = combatService.heal(id, 3, owner);
		assertThat(healed.getVitalStatus()).isEqualTo(VitalStatus.CONSCIOUS);
		assertThat(healed.getCurrentHp()).isEqualTo(3);
		assertThat(healed.getDeathSaves()).isEqualTo(new DeathSaves(0, 0));
		assertThat(healed.getVersion()).isEqualTo(3);
	}

	@Test
	void natural20BringsBackTo1Hp() {
		combatService.takeDamage(id, damage(MAX_HP, "SLASHING"), owner);

		CharacterSheet sheet = combatService.rollDeathSave(id, 20, owner);

		assertThat(sheet.getCurrentHp()).isEqualTo(1);
		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.CONSCIOUS);
	}

	@Test
	void ruleViolationChangesNothing() {
		combatService.takeDamage(id, damage(40, "SLASHING"), owner); // massive damage
		long version = characterService.get(id, owner).getVersion();

		assertThatExceptionOfType(RuleViolationException.class).isThrownBy(() -> combatService.heal(id, 5, owner));
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.rollDeathSave(id, 10, owner));

		CharacterSheet sheet = characterService.get(id, owner);
		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.DEAD);
		assertThat(sheet.getVersion()).isEqualTo(version);
	}

	@Test
	void reviveBringsBackTo1Hp() {
		combatService.takeDamage(id, damage(40, "SLASHING"), owner);

		CharacterSheet sheet = combatService.revive(id, owner);

		assertThat(sheet.getVitalStatus()).isEqualTo(VitalStatus.CONSCIOUS);
		assertThat(sheet.getCurrentHp()).isEqualTo(1);
		assertThat(sheet.getDeathSaves()).isEqualTo(new DeathSaves(0, 0));
	}

	// ---------- exhaustion ----------

	@Test
	void exhaustion4HalvesTheMaxAndLowersHp() {
		CharacterSheet sheet = combatService.setExhaustion(id, 4, owner);

		assertThat(sheet.getExhaustion()).isEqualTo(4);
		assertThat(sheet.getEffectiveMaxHp()).isEqualTo(10);
		assertThat(sheet.getCurrentHp()).isEqualTo(10);
		assertThat(sheet.getMaxHp()).isEqualTo(MAX_HP); // the saved max does not change

		sheet = combatService.setExhaustion(id, 1, owner);
		assertThat(sheet.getCurrentHp()).isEqualTo(10); // HP are not given back
	}

	@Test
	void exhaustion6KillsAndMustBeLoweredBeforeReviving() {
		assertThat(combatService.setExhaustion(id, 6, owner).getVitalStatus()).isEqualTo(VitalStatus.DEAD);

		assertThatExceptionOfType(RuleViolationException.class).isThrownBy(() -> combatService.revive(id, owner));

		CharacterSheet lowered = combatService.setExhaustion(id, 5, owner); // allowed while dead
		assertThat(lowered.getVitalStatus()).isEqualTo(VitalStatus.DEAD);
		assertThat(combatService.revive(id, owner).getVitalStatus()).isEqualTo(VitalStatus.CONSCIOUS);
	}

	// ---------- conditions, concentration, version ----------

	@Test
	void conditionsAreIdempotentAndChangeTheVersionOnlyWhenTheyChange() {
		CharacterSheet sheet = combatService.addCondition(id, Condition.RESTRAINED, owner);
		assertThat(sheet.getConditions()).containsExactly(it.lorenzoscarpa.dnd.api.model.Condition.RESTRAINED);
		assertThat(sheet.getEffectiveSpeed()).isZero();
		assertThat(sheet.getVersion()).isEqualTo(1);

		assertThat(combatService.addCondition(id, Condition.RESTRAINED, owner).getVersion()).isEqualTo(1);

		sheet = combatService.removeCondition(id, Condition.RESTRAINED, owner);
		assertThat(sheet.getConditions()).isEmpty();
		assertThat(sheet.getVersion()).isEqualTo(2);

		assertThat(combatService.removeCondition(id, Condition.RESTRAINED, owner).getVersion()).isEqualTo(2);
	}

	@Test
	void actionsThatChangeNothingKeepTheVersion() {
		assertThat(combatService.endConcentration(id, owner).getVersion()).isZero();
		assertThat(combatService.heal(id, 5, owner).getVersion()).isZero(); // already at max HP
		assertThat(combatService.setTemporaryHp(id, 0, owner).getVersion()).isZero();
		assertThat(combatService.setExhaustion(id, 0, owner).getVersion()).isZero();
	}

	@Test
	void conditionsAreKeptByTheOtherActions() {
		jdbc.update("insert into character_conditions (character_id, condition) values (?, 'PRONE')", id);

		CharacterSheet sheet = combatService.takeDamage(id, damage(3, "FIRE"), owner).getCharacter();

		assertThat(sheet.getConditions()).containsExactly(it.lorenzoscarpa.dnd.api.model.Condition.PRONE);
	}

	// ---------- row lock ----------

	/**
	 * Without the lock both transactions would read the same HP: one damage would be lost, or
	 * the second UPDATE would fail on @Version. With it they run one after the other.
	 */
	@Test
	void concurrentDamagesAreAllApplied() throws Exception {
		int requests = 8;
		CountDownLatch start = new CountDownLatch(1);
		ExecutorService executor = Executors.newFixedThreadPool(requests);
		try {
			List<Future<DamageResult>> results = new ArrayList<>();
			for (int i = 0; i < requests; i++) {
				results.add(executor.submit(() -> {
					start.await();
					return combatService.takeDamage(id, damage(2, "SLASHING"), owner);
				}));
			}
			start.countDown();
			for (Future<DamageResult> result : results) {
				result.get(); // rethrows a failure of the thread
			}
		} finally {
			executor.shutdownNow();
		}

		CharacterSheet sheet = characterService.get(id, owner);
		assertThat(sheet.getCurrentHp()).isEqualTo(MAX_HP - 2 * requests);
		assertThat(sheet.getVersion()).isEqualTo(requests);
	}

	// ---------- helpers ----------

	private static DamageRequest damage(int amount, String type) {
		return new DamageRequest(amount, it.lorenzoscarpa.dnd.api.model.DamageType.valueOf(type));
	}
}
