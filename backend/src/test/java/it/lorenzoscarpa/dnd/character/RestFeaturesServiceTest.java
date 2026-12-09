package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DamageType;
import it.lorenzoscarpa.dnd.api.model.FeatureUseRequest;
import it.lorenzoscarpa.dnd.api.model.LongRestRequest;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.ShortRestRequest;
import it.lorenzoscarpa.dnd.api.model.SlotRecovery;
import it.lorenzoscarpa.dnd.api.model.SpellSlotLevel;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The features in the rests through the service and PostgreSQL: Arcane Recovery, Song of Rest,
 * Sorcerous Restoration, Fiendish Resilience. The single rules are in FeatureRestRulesTest.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class RestFeaturesServiceTest {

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

	@Test
	void arcaneRecoveryOncePerLongRest() {
		UUID id = create(new CharacterCreateRequest("Elminster", Race.HUMAN, CharacterClass.WIZARD, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 18, 12, 10), 12, 38).level(6));
		jdbc.update("update characters set spell_slots_used = '{2,1,0,0,0,0,0,0,0}' where id = ?", id);
		ShortRestRequest request = new ShortRestRequest(List.of())
				.slotRecovery(List.of(new SlotRecovery(1, 1), new SlotRecovery(2, 1)));

		CharacterSheet sheet = combatService.shortRest(id, request, owner);

		// 6th level: 4, 3 and 3 slots; 3 levels recovered
		assertThat(sheet.getSpellSlots()).contains(new SpellSlotLevel(1, 4, 1), new SpellSlotLevel(2, 3, 0));
		assertThat(sheet.getResources())
				.filteredOn(resource -> resource.getKey().equals("ARCANE_RECOVERY"))
				.singleElement()
				.satisfies(recovery -> assertThat(recovery.getUsed()).isEqualTo(1));

		ShortRestRequest again = new ShortRestRequest(List.of()).slotRecovery(List.of(new SlotRecovery(1, 1)));
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.shortRest(id, again, owner))
				.withMessage("No ARCANE_RECOVERY left: 1 of 1 used");
		assertThat(characterService.get(id, owner).getVersion()).isEqualTo(sheet.getVersion());
	}

	@Test
	void songOfRestHealsWithTheHitDice() {
		// CON 14 (+ 2)
		UUID id = create(new CharacterCreateRequest("Mira", Race.HUMAN, CharacterClass.FIGHTER, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 8), 16, 30).level(3).currentHp(10));

		CharacterSheet sheet = combatService.shortRest(id, new ShortRestRequest(List.of(5)).songOfRestRoll(4), owner);

		assertThat(sheet.getCurrentHp()).isEqualTo(21); // 10 + 5 + 2 + 4
	}

	@Test
	void sorcerousRestorationGivesBackFourPoints() {
		UUID id = create(new CharacterCreateRequest("Zia", Race.HUMAN, CharacterClass.SORCERER, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 20), 12, 122).subclass(Subclass.DRACONIC).level(20));
		combatService.useFeature(id, new FeatureUseRequest("flexible-casting-creating-spell-slots").slotLevel(5),
				owner); // 7 points

		CharacterSheet sheet = combatService.shortRest(id, new ShortRestRequest(List.of()), owner);

		assertThat(sheet.getResources())
				.filteredOn(resource -> resource.getKey().equals("SORCERY_POINTS"))
				.singleElement()
				.satisfies(points -> assertThat(points.getUsed()).isEqualTo(3));
	}

	@Test
	void fiendishResilienceIsChosenInTheRestsAndReplaced() {
		UUID id = create(new CharacterCreateRequest("Vex", Race.HUMAN, CharacterClass.WARLOCK, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 18), 12, 70).subclass(Subclass.FIEND).level(10));

		CharacterSheet shortRest = combatService.shortRest(id,
				new ShortRestRequest(List.of()).fiendishResilience(DamageType.FIRE), owner);

		assertThat(shortRest.getActiveEffects()).containsExactly("FIENDISH_RESILIENCE_FIRE");

		CharacterSheet longRest = combatService.longRest(id,
				new LongRestRequest().fiendishResilience(DamageType.COLD), owner);

		assertThat(longRest.getActiveEffects()).containsExactly("FIENDISH_RESILIENCE_COLD");
		// kept by the next long rest without a choice
		assertThat(combatService.longRest(id, owner).getActiveEffects()).containsExactly("FIENDISH_RESILIENCE_COLD");
	}

	private UUID create(CharacterCreateRequest request) {
		return characterService.create(request, owner).getId();
	}
}
