package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CastMethod;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterSpellRequest;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.FeatureChoice;
import it.lorenzoscarpa.dnd.api.model.FeatureUseRequest;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.Resource;
import it.lorenzoscarpa.dnd.api.model.SpellCastRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastResult;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.srd.SrdCatalog;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * The spells of the features through the services and PostgreSQL: the method FEATURE, Mystic
 * Arcanum, the rituals of Book of Ancient Secrets and the spells beyond the class limits. The
 * single rules are in FeatureSpellRulesTest, SpellCastRulesTest and SpellExtrasTest.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class FeatureSpellsServiceTest {

	@Autowired
	private CombatService combatService;

	@Autowired
	private CharacterService characterService;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private SrdCatalog srdCatalog;

	private UUID owner;

	@BeforeEach
	void createOwner() {
		owner = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	// ---------- FEATURE ----------

	@Test
	void hellishRebukeOfATieflingFighter() {
		UUID id = create(new CharacterCreateRequest("Zariel", Race.TIEFLING, CharacterClass.FIGHTER, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 14), 16, 28).level(3));

		SpellCastResult result = combatService.castSpell(id, feature("hellish-rebuke", "infernal-legacy"), owner);

		// cast as a 2nd level spell: 3d10 fire
		assertThat(result.getEffect().getCastLevel()).isEqualTo(2);
		assertThat(result.getEffect().getDamage()).singleElement()
				.satisfies(fire -> assertThat(fire.getRoll()).isEqualTo(new DiceRoll().count(3)
						.die(it.lorenzoscarpa.dnd.api.model.Die.D10).bonus(0)));
		assertThat(result.getCharacter().getResources()).contains(new Resource("INFERNAL_LEGACY_HELLISH_REBUKE",
				"Infernal Legacy (Hellish Rebuke)", 1, 1, it.lorenzoscarpa.dnd.api.model.Recharge.LONG_REST));

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id, feature("hellish-rebuke", "infernal-legacy"), owner))
				.withMessage("No INFERNAL_LEGACY_HELLISH_REBUKE left: 1 of 1 used");
	}

	@Test
	void aRagingTieflingCannotCastThaumaturgy() {
		UUID id = create(new CharacterCreateRequest("Karn", Race.TIEFLING, CharacterClass.BARBARIAN, Alignment.NEUTRAL,
				new AbilityScores(16, 12, 14, 10, 10, 14), 14, 12));
		combatService.useFeature(id, new FeatureUseRequest("rage"), owner);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id, feature("thaumaturgy", "infernal-legacy"), owner))
				.withMessage("A raging character cannot cast spells");
	}

	@Test
	void armorOfShadowsCastsMageArmorWithoutSlots() {
		UUID id = create(warlock(2).featureChoices(choices(
				new FeatureChoice("eldritch-invocations", "eldritch-invocation-armor-of-shadows")))
				.spells(List.of(spell("eldritch-blast"))));

		SpellCastResult result = combatService.castSpell(id,
				feature("mage-armor", "eldritch-invocation-armor-of-shadows"), owner);

		assertThat(result.getEffect().getCastLevel()).isEqualTo(1);
		assertThat(result.getCharacter().getPactMagic().getUsed()).isZero();
	}

	// ---------- Mystic Arcanum ----------

	@Test
	void mysticArcanumOncePerLongRest() {
		UUID id = create(warlock(11).spells(List.of(spell("eldritch-blast"), spell("circle-of-death"))));

		SpellCastResult result = combatService.castSpell(id,
				new SpellCastRequest("circle-of-death", CastMethod.MYSTIC_ARCANUM), owner);

		assertThat(result.getEffect().getCastLevel()).isEqualTo(6);
		assertThat(result.getCharacter().getPactMagic().getUsed()).isZero();
		assertThat(result.getCharacter().getResources())
				.filteredOn(resource -> resource.getKey().equals("MYSTIC_ARCANUM_6"))
				.singleElement()
				.satisfies(arcanum -> assertThat(arcanum.getUsed()).isEqualTo(1));
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id,
						new SpellCastRequest("circle-of-death", CastMethod.MYSTIC_ARCANUM), owner))
				.withMessage("No MYSTIC_ARCANUM_6 left: 1 of 1 used");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id,
						new SpellCastRequest("circle-of-death", CastMethod.PACT_SLOT), owner))
				.withMessage("circle-of-death is a level 6 spell: a warlock casts it with MYSTIC_ARCANUM");
	}

	// ---------- Book of Ancient Secrets ----------

	@Test
	void aBookRitualIsSavedBeyondTheLimitsAndCastOnlyAsARitual() {
		UUID id = create(warlock(3).featureChoices(choices(
				new FeatureChoice("pact-boon", "pact-of-the-tome"),
				new FeatureChoice("eldritch-invocations", "eldritch-invocation-book-of-ancient-secrets")))
				.spells(List.of(spell("eldritch-blast"), spell("detect-magic"))));

		assertThat(combatService.castSpell(id, new SpellCastRequest("detect-magic", CastMethod.RITUAL), owner)
				.getEffect().getCastLevel()).isEqualTo(1);
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id,
						new SpellCastRequest("detect-magic", CastMethod.PACT_SLOT), owner))
				.withMessage("detect-magic is a Book of Ancient Secrets ritual: cast it with RITUAL");
	}

	@Test
	void everySpellOfTheInvocationsIsAnSrdSpell() {
		Set<String> spells = Set.copyOf(FeatureSpellRules.invocationSpells().values());

		assertThat(srdCatalog.spells(spells).keySet()).containsExactlyInAnyOrderElementsOf(spells);
	}

	// ---------- spells beyond the limits ----------

	@Test
	void theDruidOfTheLandSavesThreeCantrips() {
		CharacterSheet sheet = characterService.create(new CharacterCreateRequest("Oak", Race.HUMAN,
				CharacterClass.DRUID, Alignment.NEUTRAL, new AbilityScores(10, 12, 14, 10, 16, 8), 13, 18)
				.subclass(Subclass.LAND).level(2)
				.spells(List.of(spell("druidcraft"), spell("guidance"), spell("produce-flame"))), owner);

		assertThat(sheet.getSpells()).hasSize(3);
	}

	// ---------- helpers ----------

	private UUID create(CharacterCreateRequest request) {
		return characterService.create(request, owner).getId();
	}

	/** CHA 18 (+ 4). */
	private static CharacterCreateRequest warlock(int level) {
		return new CharacterCreateRequest("Vex", Race.HUMAN, CharacterClass.WARLOCK, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 18), 12, 8 * level).level(level);
	}

	private static SpellCastRequest feature(String spell, String feature) {
		return new SpellCastRequest(spell, CastMethod.FEATURE).feature(feature);
	}

	private static LinkedHashSet<FeatureChoice> choices(FeatureChoice... choices) {
		return new LinkedHashSet<>(List.of(choices));
	}

	private static CharacterSpellRequest spell(String key) {
		return new CharacterSpellRequest(key).prepared(false);
	}
}
