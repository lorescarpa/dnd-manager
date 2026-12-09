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
import it.lorenzoscarpa.dnd.api.model.SpellCastRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastResult;
import it.lorenzoscarpa.dnd.api.model.SpellDamage;
import it.lorenzoscarpa.dnd.api.model.Subclass;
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
 * The features on casting spells through the service and PostgreSQL: the Wild Shape block and the
 * features that change the effect. The single rules are in SpellFeatureRulesTest.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SpellFeaturesServiceTest {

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

	@Test
	void noSpellsInWildShapeUntilBeastSpells() {
		UUID young = create(druid(2));
		combatService.useFeature(young, new FeatureUseRequest("wild-shape-cr-1-4-or-below-no-flying-or-swim-speed"), owner);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(young, slot("cure-wounds", 1), owner))
				.withMessage("A character in Wild Shape cannot cast spells without beast-spells");
		assertThat(characterService.get(young, owner).getSpellSlots().get(0).getUsed()).isZero();

		UUID archdruid = create(druid(18));
		combatService.useFeature(archdruid, new FeatureUseRequest("wild-shape-cr-1-or-below"), owner);

		assertThat(combatService.castSpell(archdruid, slot("cure-wounds", 1), owner).getEffect().getHealing())
				.isNotNull();
	}

	@Test
	void supremeHealingAndDiscipleOfLife() {
		// WIS 16 (+ 3): cure wounds at 1st level, 1d8 + 3 at its maximum 11, + 2 + 1
		UUID id = create(new CharacterCreateRequest("Mira", Race.HUMAN, CharacterClass.CLERIC, Alignment.LAWFUL_GOOD,
				new AbilityScores(12, 10, 14, 10, 16, 12), 16, 100).subclass(Subclass.LIFE).level(17));

		SpellCastResult result = combatService.castSpell(id, slot("cure-wounds", 1), owner);

		assertThat(result.getEffect().getHealing()).isEqualTo(new DiceRoll().count(0).die(null).bonus(14));
	}

	@Test
	void empoweredEvocationAddsIntelligenceToFireball() {
		UUID id = create(new CharacterCreateRequest("Lia", Race.HUMAN, CharacterClass.WIZARD, Alignment.NEUTRAL_GOOD,
				new AbilityScores(8, 14, 12, 16, 12, 10), 12, 60).subclass(Subclass.EVOCATION).level(10)
				.spells(List.of(spell("fireball", true))));

		SpellCastResult result = combatService.castSpell(id, slot("fireball", 3), owner);

		assertThat(result.getEffect().getDamage()).containsExactly(new SpellDamage()
				.roll(new DiceRoll().count(8).die(it.lorenzoscarpa.dnd.api.model.Die.D6).bonus(3))
				.damageType(it.lorenzoscarpa.dnd.api.model.DamageType.FIRE));
	}

	@Test
	void elementalAffinityAddsCharismaToTheAncestorType() {
		UUID id = create(new CharacterCreateRequest("Zia", Race.HUMAN, CharacterClass.SORCERER, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 20), 12, 40).subclass(Subclass.DRACONIC).level(6)
				.featureChoices(choices(new FeatureChoice("dragon-ancestor", "dragon-ancestor-red---fire-damage")))
				.spells(List.of(spell("fire-bolt", false))));

		SpellCastResult result = combatService.castSpell(id, cantrip("fire-bolt"), owner);

		assertThat(result.getEffect().getDamage()).singleElement()
				.satisfies(fire -> assertThat(fire.getRoll().getBonus()).isEqualTo(5));
	}

	@Test
	void agonizingBlastAddsCharismaToEveryBeam() {
		UUID id = create(new CharacterCreateRequest("Vex", Race.HUMAN, CharacterClass.WARLOCK, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 18), 12, 30).level(2)
				.featureChoices(choices(new FeatureChoice("eldritch-invocations", "eldritch-invocation-agonizing-blast")))
				.spells(List.of(spell("eldritch-blast", false))));

		SpellCastResult result = combatService.castSpell(id, cantrip("eldritch-blast"), owner);

		assertThat(result.getEffect().getDamage()).singleElement()
				.satisfies(beam -> assertThat(beam.getRoll()).isEqualTo(new DiceRoll().count(1)
						.die(it.lorenzoscarpa.dnd.api.model.Die.D10).bonus(4)));
	}

	// ---------- metamagic ----------

	@Test
	void metamagicSpendsTheSorceryPoints() {
		UUID id = create(sorcerer());

		SpellCastResult quickened = combatService.castSpell(id,
				cantrip("fire-bolt").metamagic(Set.of("metamagic-quickened-spell")), owner);

		assertThat(sorceryPointsUsed(quickened.getCharacter())).isEqualTo(2);
		// 1 point left: Twinned on a 2nd level slot costs 2
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id,
						slot("hold-person", 2).metamagic(Set.of("metamagic-twinned-spell")), owner))
				.withMessage("Metamagic needs 2 sorcery points: 1 left");
		CharacterSheet unchanged = characterService.get(id, owner);
		assertThat(unchanged.getSpellSlots().get(1).getUsed()).isZero();
		assertThat(unchanged.getConcentration()).isNull();
	}

	@Test
	void anOptionNotChosenIsRejected() {
		UUID id = create(sorcerer());

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id,
						cantrip("fire-bolt").metamagic(Set.of("metamagic-careful-spell")), owner))
				.withMessage("The character has not chosen metamagic-careful-spell");
	}

	// ---------- Overchannel ----------

	@Test
	void overchannelMaximizesTheDamageAndHurtsFromTheSecondUse() {
		UUID id = create(new CharacterCreateRequest("Lia", Race.HUMAN, CharacterClass.WIZARD, Alignment.NEUTRAL_GOOD,
				new AbilityScores(8, 14, 12, 16, 12, 10), 12, 80).subclass(Subclass.EVOCATION).level(14)
				.spells(List.of(spell("fireball", true))));

		SpellCastResult first = combatService.castSpell(id, slot("fireball", 3).overchannel(true), owner);

		// 8d6 at their maximum, + INT 3 (Empowered Evocation)
		assertThat(first.getEffect().getDamage()).singleElement()
				.satisfies(fire -> assertThat(fire.getRoll()).isEqualTo(new DiceRoll().count(0).die(null).bonus(51)));
		assertThat(first.getSelfDamage()).isNull();

		SpellCastResult second = combatService.castSpell(id, slot("fireball", 3).overchannel(true), owner);

		assertThat(second.getSelfDamage()).isEqualTo(new SpellDamage()
				.roll(new DiceRoll().count(6).die(it.lorenzoscarpa.dnd.api.model.Die.D12).bonus(0))
				.damageType(it.lorenzoscarpa.dnd.api.model.DamageType.NECROTIC));
		assertThat(second.getCharacter().getResources())
				.filteredOn(resource -> resource.getKey().equals("OVERCHANNEL"))
				.singleElement()
				.satisfies(counter -> assertThat(counter.getUsed()).isEqualTo(2));
	}

	// ---------- helpers ----------

	/** 3rd level: 3 sorcery points, Quickened and Twinned Spell. */
	private static CharacterCreateRequest sorcerer() {
		return new CharacterCreateRequest("Zia", Race.HUMAN, CharacterClass.SORCERER, Alignment.NEUTRAL,
				new AbilityScores(8, 14, 14, 10, 10, 16), 12, 20).level(3)
				.featureChoices(choices(new FeatureChoice("metamagic-1", "metamagic-quickened-spell"),
						new FeatureChoice("metamagic-1", "metamagic-twinned-spell")))
				.spells(List.of(spell("fire-bolt", false), spell("hold-person", false)));
	}

	private static int sorceryPointsUsed(CharacterSheet sheet) {
		return sheet.getResources().stream()
				.filter(resource -> resource.getKey().equals("SORCERY_POINTS"))
				.findFirst()
				.orElseThrow()
				.getUsed();
	}

	private UUID create(CharacterCreateRequest request) {
		return characterService.create(request, owner).getId();
	}

	/** Circle of the Land from 2nd level, WIS 16; cure wounds prepared. */
	private static CharacterCreateRequest druid(int level) {
		return new CharacterCreateRequest("Oak", Race.HUMAN, CharacterClass.DRUID, Alignment.NEUTRAL,
				new AbilityScores(10, 12, 14, 10, 16, 8), 13, 20 + level * 5).subclass(Subclass.LAND).level(level)
				.spells(List.of(spell("cure-wounds", true)));
	}

	private static LinkedHashSet<FeatureChoice> choices(FeatureChoice... choices) {
		return new LinkedHashSet<>(List.of(choices));
	}

	private static CharacterSpellRequest spell(String key, boolean prepared) {
		return new CharacterSpellRequest(key).prepared(prepared);
	}

	private static SpellCastRequest slot(String spell, int level) {
		return new SpellCastRequest(spell, CastMethod.SLOT).slotLevel(level);
	}

	private static SpellCastRequest cantrip(String spell) {
		return new SpellCastRequest(spell, CastMethod.CANTRIP);
	}
}
