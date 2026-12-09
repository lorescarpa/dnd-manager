package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.ActionCost;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.Die;
import it.lorenzoscarpa.dnd.api.model.FeatureChoice;
import it.lorenzoscarpa.dnd.api.model.FeatureKind;
import it.lorenzoscarpa.dnd.api.model.FeatureState;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Subclass;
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
 * The {@code features} of the sheet for sample characters, with the SRD data of PostgreSQL. The
 * single rules are tested in FeatureRulesTest; the saved state is changed with SQL, because the
 * actions that change it (useFeature) come later.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class FeatureListServiceTest {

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

	// ---------- Berserker barbarian, 11th level ----------

	@Test
	void berserkerBarbarian() {
		CharacterSheet sheet = characterService.create(barbarian(), owner);

		assertThat(keys(sheet)).containsExactly("rage", "barbarian-unarmored-defense", "danger-sense",
				"reckless-attack", "frenzy", "barbarian-extra-attack", "fast-movement", "mindless-rage",
				"feral-instinct", "brutal-critical-1-die", "intimidating-presence", "relentless-rage");
		assertThat(feature(sheet, "rage")).isEqualTo(new FeatureState("rage", "Rage", FeatureKind.EFFECT,
				ActionCost.BONUS_ACTION, "RAGE", true, null, null));
		assertThat(feature(sheet, "frenzy").getCost()).isNull();
		assertThat(feature(sheet, "brutal-critical-1-die").getKind()).isEqualTo(FeatureKind.PASSIVE);
		assertThat(feature(sheet, "relentless-rage").getSaveDc()).isEqualTo(10);
	}

	@Test
	void ragingAndSpentUsesChangeWhatIsAvailable() {
		UUID id = characterService.create(barbarian(), owner).getId();
		jdbc.update("insert into character_active_effects (character_id, effect_key) values (?, 'RAGE')", id);
		combatService.setResourceUsesSpent(id, "RELENTLESS_RAGE", 2, owner);

		CharacterSheet sheet = characterService.get(id, owner);

		assertThat(feature(sheet, "rage").getAvailable()).isFalse();
		assertThat(feature(sheet, "frenzy").getAvailable()).isFalse();
		assertThat(feature(sheet, "relentless-rage").getAvailable()).isTrue(); // a counter
		assertThat(feature(sheet, "relentless-rage").getSaveDc()).isEqualTo(20);
	}

	@Test
	void noUsesOfRageLeft() {
		UUID id = characterService.create(barbarian(), owner).getId();

		CharacterSheet sheet = combatService.setResourceUsesSpent(id, "RAGE", 4, owner);

		assertThat(feature(sheet, "rage").getAvailable()).isFalse();
		assertThat(feature(sheet, "frenzy").getAvailable()).isFalse();
	}

	// ---------- Fiend warlock, 11th level, tiefling ----------

	@Test
	void fiendWarlockWithInvocationsAndTraits() {
		CharacterSheet sheet = characterService.create(warlock(), owner);

		assertThat(keys(sheet)).containsExactly("dark-ones-blessing", "eldritch-invocation-armor-of-shadows",
				"eldritch-invocation-sign-of-ill-omen", "pact-of-the-chain", "dark-ones-own-luck",
				"fiendish-resilience", "mystic-arcanum-6th-level",
				"darkvision", "hellish-resistance", "infernal-legacy");
		assertThat(feature(sheet, "eldritch-invocation-sign-of-ill-omen")).isEqualTo(new FeatureState(
				"eldritch-invocation-sign-of-ill-omen", "Eldritch Invocation: Sign of Ill Omen", FeatureKind.USE, null,
				"SIGN_OF_ILL_OMEN", true, null, null));
		assertThat(feature(sheet, "mystic-arcanum-6th-level").getResource()).isEqualTo("MYSTIC_ARCANUM_6");
		assertThat(feature(sheet, "dark-ones-own-luck").getDice()).isEqualTo(dice(1, Die.D10, 0));
		assertThat(feature(sheet, "infernal-legacy").getName()).isEqualTo("Infernal Legacy");
	}

	@Test
	void anInvocationWithAPactSlotNeedsAFreeOne() {
		UUID id = characterService.create(warlock(), owner).getId();
		jdbc.update("update characters set pact_slots_used = 3 where id = ?", id); // 3 slots at 11th level

		CharacterSheet sheet = characterService.get(id, owner);

		assertThat(feature(sheet, "eldritch-invocation-sign-of-ill-omen").getAvailable()).isFalse();
		assertThat(feature(sheet, "eldritch-invocation-armor-of-shadows").getAvailable()).isTrue(); // at will
	}

	// ---------- dragonborn fighter, 9th level ----------

	@Test
	void dragonbornFighter() {
		CharacterSheet sheet = characterService.create(fighter(), owner);

		// no fighting style chosen: the container shows nothing
		assertThat(keys(sheet)).containsExactly("second-wind", "action-surge-1-use", "extra-attack-1",
				"indomitable-1-use", "breath-weapon", "damage-resistance", "draconic-ancestry");
		assertThat(feature(sheet, "second-wind").getDice()).isEqualTo(dice(1, Die.D10, 9));
		// 3d6 from 6th level; DC 8 + CON 2 + proficiency 4
		assertThat(feature(sheet, "breath-weapon")).isEqualTo(new FeatureState("breath-weapon", "Breath Weapon",
				FeatureKind.USE, ActionCost.ACTION, "BREATH_WEAPON", true, dice(3, Die.D6, 0), 14));
	}

	@Test
	void theChosenFightingStyleIsListed() {
		CharacterSheet sheet = characterService.create(fighter().featureChoices(
				Set.of(new FeatureChoice("fighter-fighting-style", "fighter-fighting-style-archery"))), owner);

		// in the place of Fighting Style, before Second Wind (1st level, by name)
		assertThat(keys(sheet)).startsWith("fighter-fighting-style-archery", "second-wind");
	}

	@Test
	void atZeroHitPointsOnlyFreeFeaturesAreAvailable() {
		UUID id = characterService.create(fighter(), owner).getId();
		jdbc.update("update characters set current_hp = 0 where id = ?", id);

		CharacterSheet sheet = characterService.get(id, owner);

		assertThat(feature(sheet, "second-wind").getAvailable()).isFalse(); // BONUS_ACTION
		assertThat(feature(sheet, "breath-weapon").getAvailable()).isFalse(); // ACTION
		assertThat(feature(sheet, "action-surge-1-use").getAvailable()).isTrue(); // FREE
	}

	// ---------- helpers ----------

	private static CharacterCreateRequest barbarian() {
		return new CharacterCreateRequest("Grug", Race.HUMAN, CharacterClass.BARBARIAN, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 8), 14, 100)
				.subclass(Subclass.BERSERKER)
				.level(11);
	}

	private static CharacterCreateRequest warlock() {
		return new CharacterCreateRequest("Vex", Race.TIEFLING, CharacterClass.WARLOCK, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 16), 12, 60)
				.subclass(Subclass.FIEND)
				.level(11)
				.featureChoices(Set.of(
						new FeatureChoice("eldritch-invocations", "eldritch-invocation-sign-of-ill-omen"),
						new FeatureChoice("eldritch-invocations", "eldritch-invocation-armor-of-shadows"),
						new FeatureChoice("pact-boon", "pact-of-the-chain")));
	}

	private static CharacterCreateRequest fighter() {
		return new CharacterCreateRequest("Mira", Race.DRAGONBORN, CharacterClass.FIGHTER, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 8), 16, 80)
				.draconicAncestry(it.lorenzoscarpa.dnd.api.model.DraconicAncestry.RED)
				.level(9);
	}

	private static List<String> keys(CharacterSheet sheet) {
		return sheet.getFeatures().stream().map(FeatureState::getKey).toList();
	}

	private static FeatureState feature(CharacterSheet sheet, String key) {
		return sheet.getFeatures().stream().filter(feature -> feature.getKey().equals(key)).findFirst().orElseThrow();
	}

	private static DiceRoll dice(int count, Die die, int bonus) {
		return new DiceRoll().count(count).die(die).bonus(bonus);
	}
}
