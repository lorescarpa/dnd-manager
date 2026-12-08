package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.FeatureChoice;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Recharge;
import it.lorenzoscarpa.dnd.api.model.Resource;
import it.lorenzoscarpa.dnd.api.model.ShortRestRequest;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Resources and active effects of the automated features through the service and PostgreSQL. Which
 * resources a character has is tested in ResourceRulesTest; permissions and HTTP in
 * CombatIntegrationTest. Not @Transactional, as CombatServiceTest.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ResourceServiceTest {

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

	/** Level 9 dragonborn fighter: Second Wind, Action Surge (1), Indomitable (1), Breath Weapon. */
	@BeforeEach
	void createFighter() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
		id = characterService.create(fighter(9), owner).getId();
	}

	// ---------- sheet ----------

	@Test
	void sheetListsTheResourcesWithTheirUses() {
		CharacterSheet sheet = combatService.setResourceUsesSpent(id, "ACTION_SURGE", 1, owner);

		assertThat(sheet.getResources()).containsExactly(
				new Resource("SECOND_WIND", "Second Wind", 1, 0, Recharge.SHORT_REST),
				new Resource("ACTION_SURGE", "Action Surge", 1, 1, Recharge.SHORT_REST),
				new Resource("INDOMITABLE", "Indomitable", 1, 0, Recharge.LONG_REST),
				new Resource("BREATH_WEAPON", "Breath Weapon", 1, 0, Recharge.SHORT_REST));
		assertThat(characterService.get(id, owner).getResources()).isEqualTo(sheet.getResources());
	}

	@Test
	void activeEffectsAreSorted() {
		addEffect("RAGE");
		addEffect("FIENDISH_RESILIENCE_FIRE");

		assertThat(characterService.get(id, owner).getActiveEffects()).containsExactly("FIENDISH_RESILIENCE_FIRE", "RAGE");
	}

	// ---------- uses spent ----------

	@Test
	void usesSpentAreSavedAndIncrementTheVersion() {
		CharacterSheet sheet = combatService.setResourceUsesSpent(id, "SECOND_WIND", 1, owner);

		assertThat(sheet.getVersion()).isEqualTo(1);
		assertThat(usesInTheDatabase()).isEqualTo(Map.of("SECOND_WIND", 1));
	}

	@Test
	void sameUsesSpentKeepTheVersion() {
		combatService.setResourceUsesSpent(id, "SECOND_WIND", 1, owner);

		assertThat(combatService.setResourceUsesSpent(id, "SECOND_WIND", 1, owner).getVersion()).isEqualTo(1);
		assertThat(combatService.setResourceUsesSpent(id, "INDOMITABLE", 0, owner).getVersion()).isEqualTo(1);
	}

	/** Above 127, two equal Integer values are different objects (no Integer cache). */
	@Test
	void sameLargeUsesSpentKeepTheVersion() {
		UUID barbarian = characterService.create(new CharacterCreateRequest("Grug", Race.HUMAN,
				CharacterClass.BARBARIAN, Alignment.NEUTRAL, new AbilityScores(16, 12, 14, 10, 10, 8), 14, 100)
				.level(11), owner).getId();
		combatService.setResourceUsesSpent(barbarian, "RELENTLESS_RAGE", 200, owner);

		assertThat(combatService.setResourceUsesSpent(barbarian, "RELENTLESS_RAGE", 200, owner).getVersion())
				.isEqualTo(1);
	}

	@Test
	void zeroUsesSpentRemovesTheRow() {
		combatService.setResourceUsesSpent(id, "SECOND_WIND", 1, owner);

		CharacterSheet sheet = combatService.setResourceUsesSpent(id, "SECOND_WIND", 0, owner);

		assertThat(sheet.getVersion()).isEqualTo(2);
		assertThat(usesInTheDatabase()).isEmpty();
	}

	@Test
	void usesAboveTheMaximumAreRejected() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.setResourceUsesSpent(id, "SECOND_WIND", 2, owner))
				.withMessage("Second Wind has 1 uses: 2 spent is too many");
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	@Test
	void resourceTheCharacterDoesNotHaveIsNotFound() {
		assertThatExceptionOfType(ResourceNotFoundException.class)
				.isThrownBy(() -> combatService.setResourceUsesSpent(id, "KI", 1, owner))
				.withMessage("The character has no resource KI");
	}

	@Test
	void counterHasNoMaximum() {
		UUID barbarian = characterService.create(new CharacterCreateRequest("Grug", Race.HUMAN,
				CharacterClass.BARBARIAN, Alignment.NEUTRAL, new AbilityScores(16, 12, 14, 10, 10, 8), 14, 100)
				.level(11), owner).getId();

		CharacterSheet sheet = combatService.setResourceUsesSpent(barbarian, "RELENTLESS_RAGE", 12, owner);

		assertThat(sheet.getResources()).contains(new Resource("RELENTLESS_RAGE", "Relentless Rage", null, 12,
				Recharge.SHORT_REST));
	}

	@Test
	void usesCanBeSetWhileDead() {
		jdbc.update("update characters set current_hp = 0, dead = true where id = ?", id);

		assertThat(combatService.setResourceUsesSpent(id, "SECOND_WIND", 1, owner).getVersion()).isEqualTo(1);
	}

	@Test
	void databaseRejectsZeroUsesAndMalformedKeys() {
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.update(
				"insert into character_resource_uses (character_id, resource_key, used) values (?, 'KI', 0)", id));
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> jdbc.update(
				"insert into character_active_effects (character_id, effect_key) values (?, 'rage')", id));
	}

	// ---------- active effects ----------

	@Test
	void endingAnEffectRemovesItAndIncrementsTheVersion() {
		addEffect("RAGE");

		CharacterSheet sheet = combatService.endActiveEffect(id, "RAGE", owner);

		assertThat(sheet.getActiveEffects()).isEmpty();
		assertThat(sheet.getVersion()).isEqualTo(1);
	}

	@Test
	void endingAnEffectNotActiveChangesNothing() {
		addEffect("RAGE");

		CharacterSheet sheet = combatService.endActiveEffect(id, "WILD_SHAPE", owner);

		assertThat(sheet.getActiveEffects()).containsExactly("RAGE");
		assertThat(sheet.getVersion()).isZero();
	}

	// ---------- rests ----------

	@Test
	void shortRestRechargesOnlyTheShortRestResources() {
		spend("SECOND_WIND", "ACTION_SURGE", "INDOMITABLE", "BREATH_WEAPON");

		combatService.shortRest(id, new ShortRestRequest(List.of()), owner);

		assertThat(usesInTheDatabase()).isEqualTo(Map.of("INDOMITABLE", 1));
	}

	@Test
	void shortRestKeepsTheActiveEffects() {
		addEffect("RAGE");

		assertThat(combatService.shortRest(id, new ShortRestRequest(List.of()), owner).getActiveEffects())
				.containsExactly("RAGE");
	}

	@Test
	void longRestRechargesEverythingAndEndsTheEffectsButFiendishResilience() {
		spend("SECOND_WIND", "INDOMITABLE");
		jdbc.update("insert into character_resource_uses (character_id, resource_key, used) values (?, 'KI', 3)", id);
		addEffect("RAGE");
		addEffect("FIENDISH_RESILIENCE_FIRE");

		CharacterSheet sheet = combatService.longRest(id, owner);

		assertThat(usesInTheDatabase()).isEmpty(); // also a stale key
		assertThat(sheet.getActiveEffects()).containsExactly("FIENDISH_RESILIENCE_FIRE");
	}

	@Test
	void restWithNothingToRechargeKeepsTheVersion() {
		combatService.longRest(id, owner);

		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	// ---------- changes of the sheet ----------

	@Test
	void lowerMaximumClampsTheUses() {
		UUID paladin = characterService.create(new CharacterCreateRequest("Ser", Race.HUMAN, CharacterClass.PALADIN,
				Alignment.NEUTRAL, new AbilityScores(16, 10, 14, 10, 10, 14), 18, 40).level(5), owner).getId();
		combatService.setResourceUsesSpent(paladin, "LAY_ON_HANDS", 20, owner);

		CharacterSheet after = characterService.update(paladin, updateOf(characterService.get(paladin, owner)).level(2),
				owner);

		assertThat(after.getResources()).contains(new Resource("LAY_ON_HANDS", "Lay on Hands", 10, 10,
				Recharge.LONG_REST));
	}

	@Test
	void resourcesTheCharacterNoLongerHasAreDropped() {
		UUID warlock = characterService.create(new CharacterCreateRequest("Vex", Race.TIEFLING, CharacterClass.WARLOCK,
				Alignment.NEUTRAL, new AbilityScores(8, 14, 14, 10, 10, 16), 12, 60)
				.level(5)
				.featureChoices(Set.of(new FeatureChoice("eldritch-invocations", "eldritch-invocation-sign-of-ill-omen"))),
				owner).getId();
		combatService.setResourceUsesSpent(warlock, "SIGN_OF_ILL_OMEN", 1, owner);
		combatService.setResourceUsesSpent(warlock, "INFERNAL_LEGACY_DARKNESS", 1, owner);
		combatService.setResourceUsesSpent(warlock, "INFERNAL_LEGACY_HELLISH_REBUKE", 1, owner);

		// Level 3: no Darkness yet; the invocation is no longer chosen.
		CharacterSheet after = characterService.update(warlock,
				updateOf(characterService.get(warlock, owner)).level(3).featureChoices(new LinkedHashSet<>()), owner);

		assertThat(after.getResources()).containsExactly(new Resource("INFERNAL_LEGACY_HELLISH_REBUKE",
				"Infernal Legacy (Hellish Rebuke)", 1, 1, Recharge.LONG_REST));
		assertThat(jdbc.queryForList("select resource_key from character_resource_uses where character_id = ?",
				String.class, warlock)).containsExactly("INFERNAL_LEGACY_HELLISH_REBUKE");
	}

	@Test
	void putWithTheSameResourcesKeepsTheUses() {
		combatService.setResourceUsesSpent(id, "SECOND_WIND", 1, owner);
		CharacterSheet before = characterService.get(id, owner);

		CharacterSheet after = characterService.update(id, updateOf(before), owner);

		assertThat(after.getVersion()).isEqualTo(before.getVersion());
		assertThat(usesInTheDatabase()).isEqualTo(Map.of("SECOND_WIND", 1));
	}

	// ---------- helpers ----------

	private static CharacterCreateRequest fighter(int level) {
		return new CharacterCreateRequest("Mira", Race.DRAGONBORN, CharacterClass.FIGHTER, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 8), 16, 80)
				.draconicAncestry(it.lorenzoscarpa.dnd.api.model.DraconicAncestry.RED)
				.level(level);
	}

	/** Every editable field of the sheet, unchanged, as in SpellCastServiceTest. */
	private static CharacterUpdateRequest updateOf(CharacterSheet sheet) {
		return new CharacterUpdateRequest()
				.name(sheet.getName())
				.race(sheet.getRace())
				.subrace(sheet.getSubrace())
				.draconicAncestry(sheet.getDraconicAncestry())
				.characterClass(sheet.getCharacterClass())
				.subclass(sheet.getSubclass())
				.level(sheet.getLevel())
				.alignment(sheet.getAlignment())
				.abilityScores(sheet.getAbilityScores())
				.featureChoices(new LinkedHashSet<>(sheet.getFeatureChoices()))
				.armorClass(sheet.getArmorClass())
				.armorWorn(sheet.getArmorWorn())
				.shieldEquipped(sheet.getShieldEquipped())
				.speed(sheet.getSpeed())
				.maxHp(sheet.getMaxHp())
				.currentHp(sheet.getCurrentHp())
				.temporaryHp(sheet.getTemporaryHp())
				.version(sheet.getVersion());
	}

	private void spend(String... keys) {
		for (String key : keys) {
			combatService.setResourceUsesSpent(id, key, 1, owner);
		}
	}

	private void addEffect(String key) {
		jdbc.update("insert into character_active_effects (character_id, effect_key) values (?, ?)", id, key);
	}

	private Map<String, Integer> usesInTheDatabase() {
		Map<String, Integer> result = new HashMap<>();
		jdbc.query("select resource_key, used from character_resource_uses where character_id = ?",
				row -> {
					result.put(row.getString("resource_key"), row.getInt("used"));
				}, id);
		return result;
	}
}
