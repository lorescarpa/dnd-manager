package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.api.model.AbilityScores;
import it.lorenzoscarpa.dnd.api.model.Alignment;
import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterSpellRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.Concentration;
import it.lorenzoscarpa.dnd.api.model.DamageRequest;
import it.lorenzoscarpa.dnd.api.model.DamageResult;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.PactMagic;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.api.model.ShortRestRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastResult;
import it.lorenzoscarpa.dnd.api.model.SpellDamage;
import it.lorenzoscarpa.dnd.api.model.SpellEffect;
import it.lorenzoscarpa.dnd.api.model.SpellSlotLevel;
import it.lorenzoscarpa.dnd.api.model.Subclass;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Slots, casting and concentration with the real SRD catalog, through the services and
 * PostgreSQL. The rules are in SpellCastRulesTest, SpellSlotRulesTest and ConcentrationRulesTest;
 * permissions and HTTP in SpellCastIntegrationTest. Not @Transactional, as CombatServiceTest.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SpellCastServiceTest {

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

	// ---------- slots in the sheet ----------

	@Test
	void theSheetShowsTheSlotsOfTheClassTable() {
		CharacterSheet sheet = characterService.create(wizard(5), owner);

		assertThat(sheet.getSpellSlots()).containsExactly(
				new SpellSlotLevel(1, 4, 0), new SpellSlotLevel(2, 3, 0), new SpellSlotLevel(3, 2, 0));
		assertThat(sheet.getPactMagic()).isNull();
		assertThat(sheet.getConcentration()).isNull();
	}

	@Test
	void theWarlockHasPactMagicInsteadOfSpellSlots() {
		CharacterSheet sheet = characterService.create(warlock(5), owner);

		assertThat(sheet.getSpellSlots()).isEmpty();
		assertThat(sheet.getPactMagic()).isEqualTo(new PactMagic(3, 2, 0));
	}

	/** Flexible Casting comes with the automated features; the column is already read. */
	@Test
	void extraSlotsAddToTheTableSlots() {
		UUID id = characterService.create(wizard(5), owner).getId();
		jdbc.update("update characters set extra_spell_slots = '{1,0,0,1,0,0,0,0,0}' where id = ?", id);

		assertThat(characterService.get(id, owner).getSpellSlots()).containsExactly(
				new SpellSlotLevel(1, 5, 0), new SpellSlotLevel(2, 3, 0), new SpellSlotLevel(3, 2, 0),
				new SpellSlotLevel(4, 1, 0));
	}

	// ---------- casting ----------

	/** Wizard level 5, INT 16: proficiency +3, modifier +3, save DC 14. */
	@Test
	void castingWithASlotSpendsItAndReturnsTheDice() {
		UUID id = characterService.create(wizard(5), owner).getId();

		SpellCastResult result = combatService.castSpell(id, slot("fireball", 3), owner);

		assertThat(result.getEffect()).isEqualTo(new SpellEffect()
				.castLevel(3)
				.attack(null)
				.attackBonus(null)
				.saveAbility(it.lorenzoscarpa.dnd.api.model.AbilityKey.DEX)
				.saveDc(14)
				.damage(List.of(new SpellDamage(dice(8, "D6", 0), it.lorenzoscarpa.dnd.api.model.DamageType.FIRE)))
				.healing(null));
		CharacterSheet sheet = result.getCharacter();
		assertThat(sheet.getSpellSlots()).contains(new SpellSlotLevel(3, 2, 1));
		assertThat(sheet.getVersion()).isEqualTo(1);
		assertThat(characterService.get(id, owner)).isEqualTo(sheet);
		assertThat(slotsUsed(id)).isEqualTo("{0,0,1,0,0,0,0,0,0}");
	}

	@Test
	void aHigherSlotGivesMoreDice() {
		UUID id = characterService.create(wizard(5), owner).getId();

		SpellEffect effect = combatService.castSpell(id, slot("magic-missile", 3), owner).getEffect();

		assertThat(effect.getCastLevel()).isEqualTo(3);
		assertThat(effect.getDamage()).extracting(damage -> damage.getRoll().getCount()).containsExactly(5);
		assertThat(slotsUsed(id)).isEqualTo("{0,0,1,0,0,0,0,0,0}");
	}

	/** Nothing is spent and no concentration starts: the version stays the same. */
	@Test
	void aCantripScalesWithTheCharacterLevelAndChangesNothing() {
		UUID id = characterService.create(wizard(5), owner).getId();

		SpellCastResult result = combatService.castSpell(id, cast("fire-bolt", "CANTRIP"), owner);

		assertThat(result.getEffect().getCastLevel()).isEqualTo(5);
		assertThat(result.getEffect().getAttack()).isEqualTo(it.lorenzoscarpa.dnd.api.model.AttackKind.RANGED);
		assertThat(result.getEffect().getAttackBonus()).isEqualTo(6);
		assertThat(result.getEffect().getDamage()).containsExactly(
				new SpellDamage(dice(2, "D10", 0), it.lorenzoscarpa.dnd.api.model.DamageType.FIRE));
		assertThat(result.getCharacter().getVersion()).isZero();
	}

	@Test
	void aRitualSpendsNoSlotEvenIfNotPrepared() {
		UUID id = characterService.create(wizard(5), owner).getId();

		CharacterSheet sheet = combatService.castSpell(id, cast("detect-magic", "RITUAL"), owner).getCharacter();

		assertThat(slotsUsed(id)).isEqualTo("{0,0,0,0,0,0,0,0,0}");
		assertThat(sheet.getConcentration()).isEqualTo(new Concentration("detect-magic", "Detect Magic"));
	}

	@Test
	void aDomainSpellIsCastWithoutBeingSaved() {
		UUID id = characterService.create(cleric(3), owner).getId();

		SpellCastResult result = combatService.castSpell(id, slot("cure-wounds", 2), owner);

		assertThat(result.getEffect().getHealing()).isEqualTo(dice(2, "D8", 7)); // + WIS modifier, + 2 + the cast level (Disciple of Life)
		assertThat(result.getCharacter().getSpellSlots()).contains(new SpellSlotLevel(2, 2, 1));
	}

	@Test
	void theWarlockCastsWithPactSlotsRecoveredByAShortRest() {
		UUID id = characterService.create(warlock(5), owner).getId();

		SpellCastResult result = combatService.castSpell(id, cast("hold-person", "PACT_SLOT"), owner);
		assertThat(result.getEffect().getCastLevel()).isEqualTo(3);
		assertThat(result.getEffect().getSaveDc()).isEqualTo(14); // CHA 16
		combatService.castSpell(id, cast("hold-person", "PACT_SLOT"), owner);
		assertThat(characterService.get(id, owner).getPactMagic()).isEqualTo(new PactMagic(3, 2, 2));

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id, cast("hold-person", "PACT_SLOT"), owner))
				.withMessage("No pact slots left: 2 of 2 used");

		CharacterSheet rested = combatService.shortRest(id, new ShortRestRequest(List.of()), owner);
		assertThat(rested.getPactMagic()).isEqualTo(new PactMagic(3, 2, 0));
	}

	@Test
	void noSlotsLeftGives422AndChangesNothing() {
		UUID id = characterService.create(wizard(5), owner).getId();
		combatService.castSpell(id, slot("fireball", 3), owner);
		combatService.castSpell(id, slot("fireball", 3), owner);

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id, slot("fireball", 3), owner))
				.withMessage("No level 3 spell slots left: 2 of 2 used");
		assertThat(characterService.get(id, owner).getVersion()).isEqualTo(2);
	}

	@Test
	void requestErrorsAreFieldErrorsSortedByField() {
		UUID id = characterService.create(wizard(5), owner).getId();

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.castSpell(id, cast("hellfire", "SLOT"), owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("slotLevel", "is required with SLOT"),
						new InvalidField("spell", "is not an SRD spell")));
		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.castSpell(id, cast("fireball", "MYSTIC_ARCANUM"), owner))
				.satisfies(e -> assertThat(e.getErrors()).extracting(InvalidField::field).containsExactly("method"));
	}

	@Test
	void automatedFeatureFieldsAreRejectedSortedByField() {
		UUID id = characterService.create(wizard(5), owner).getId();
		SpellCastRequest request = cast("fire-bolt", "FEATURE").feature("pact-of-the-tome")
				.metamagic(Set.of("metamagic-careful-spell")).overchannel(true);

		assertThatExceptionOfType(InvalidCharacterException.class)
				.isThrownBy(() -> combatService.castSpell(id, request, owner))
				.satisfies(e -> assertThat(e.getErrors()).containsExactly(
						new InvalidField("feature", "is not available yet: it comes with the automated features; must be absent"),
						new InvalidField("metamagic", "is not available yet: it comes with the automated features; must be absent"),
						new InvalidField("method", "FEATURE is not available yet: it comes with the automated features"),
						new InvalidField("overchannel", "is not available yet: it comes with the automated features; must be absent")));
		assertThat(characterService.get(id, owner).getVersion()).isZero();
	}

	@Test
	void emptyMetamagicAndNoOverchannelAreAccepted() {
		UUID id = characterService.create(wizard(5), owner).getId();

		SpellCastResult result = combatService.castSpell(id,
				cast("fire-bolt", "CANTRIP").metamagic(Set.of()).overchannel(false), owner);

		assertThat(result.getEffect().getCastLevel()).isEqualTo(5);
		assertThat(result.getSelfDamage()).isNull();
	}

	@Test
	void anSrdSpellTheCharacterDoesNotHaveGives422() {
		UUID id = characterService.create(wizard(5), owner).getId();

		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> combatService.castSpell(id, slot("cure-wounds", 1), owner))
				.withMessage("cure-wounds is not among the spells of the character");
	}

	// ---------- concentration ----------

	@Test
	void aConcentrationSpellReplacesThePreviousOneUntilEnded() {
		UUID id = characterService.create(wizard(5), owner).getId();

		combatService.castSpell(id, slot("hold-person", 2), owner);
		CharacterSheet sheet = combatService.castSpell(id, cast("detect-magic", "RITUAL"), owner).getCharacter();
		assertThat(sheet.getConcentration()).isEqualTo(new Concentration("detect-magic", "Detect Magic"));
		assertThat(sheet.getVersion()).isEqualTo(2);

		sheet = combatService.endConcentration(id, owner);
		assertThat(sheet.getConcentration()).isNull();
		assertThat(sheet.getVersion()).isEqualTo(3);
		assertThat(combatService.endConcentration(id, owner).getVersion()).isEqualTo(3); // idempotent
	}

	@Test
	void damageWhileConcentratingGivesTheDcAndDropping0HpEndsIt() {
		UUID id = characterService.create(wizard(5), owner).getId(); // 20 HP
		combatService.castSpell(id, slot("hold-person", 2), owner);

		DamageResult hit = combatService.takeDamage(id, damage(9), owner);
		assertThat(hit.getConcentrationCheckDc()).isEqualTo(10);
		assertThat(hit.getCharacter().getConcentration()).isNotNull();

		DamageResult bigHit = combatService.takeDamage(id, damage(11), owner); // to 0 HP
		assertThat(bigHit.getConcentrationCheckDc()).isNull();
		assertThat(bigHit.getCharacter().getConcentration()).isNull();
		assertThat(concentrationSpell(id)).isNull();
	}

	@Test
	void largeDamageGivesAHigherDc() {
		UUID id = characterService.create(wizard(5).maxHp(60), owner).getId();
		combatService.castSpell(id, slot("hold-person", 2), owner);

		assertThat(combatService.takeDamage(id, damage(45), owner).getConcentrationCheckDc()).isEqualTo(22);
	}

	@Test
	void anIncapacitatingConditionEndsConcentrationTheOthersDoNot() {
		UUID id = characterService.create(wizard(5), owner).getId();
		combatService.castSpell(id, slot("hold-person", 2), owner);

		assertThat(combatService.addCondition(id, Condition.PRONE, owner).getConcentration()).isNotNull();
		assertThat(combatService.addCondition(id, Condition.STUNNED, owner).getConcentration()).isNull();
	}

	@Test
	void exhaustion6EndsConcentration() {
		UUID id = characterService.create(wizard(5), owner).getId();
		combatService.castSpell(id, slot("hold-person", 2), owner);

		assertThat(combatService.setExhaustion(id, 6, owner).getConcentration()).isNull();
	}

	// ---------- rests ----------

	@Test
	void aShortRestKeepsTheSlotsALongRestRecoversThemAndEndsConcentration() {
		UUID id = characterService.create(wizard(5), owner).getId();
		combatService.castSpell(id, slot("hold-person", 2), owner);
		jdbc.update("update characters set extra_spell_slots = '{1,0,0,0,0,0,0,0,0}' where id = ?", id);

		CharacterSheet shortRest = combatService.shortRest(id, new ShortRestRequest(List.of()), owner);
		assertThat(shortRest.getSpellSlots()).contains(new SpellSlotLevel(2, 3, 1));
		assertThat(shortRest.getConcentration()).isNotNull();

		CharacterSheet longRest = combatService.longRest(id, owner);
		assertThat(longRest.getSpellSlots()).containsExactly(
				new SpellSlotLevel(1, 4, 0), new SpellSlotLevel(2, 3, 0), new SpellSlotLevel(3, 2, 0));
		assertThat(longRest.getConcentration()).isNull();
		assertThat(slotsUsed(id)).isEqualTo("{0,0,0,0,0,0,0,0,0}");
	}

	// ---------- PUT ----------

	/** decisions.md: slots used above the new maximum go back to it, the PUT is not rejected. */
	@Test
	void loweringTheLevelBringsTheUsedSlotsBackToTheNewMaximum() {
		CharacterSheet created = characterService.create(wizard(5).spells(List.of(
				spell("fire-bolt", false), spell("magic-missile", true))), owner);
		jdbc.update("update characters set spell_slots_used = '{4,3,2,0,0,0,0,0,0}' where id = ?", created.getId());

		CharacterSheet updated = characterService.update(created.getId(), update(created).level(3), owner);

		assertThat(updated.getSpellSlots()).containsExactly(new SpellSlotLevel(1, 4, 4), new SpellSlotLevel(2, 2, 2));
		assertThat(slotsUsed(created.getId())).isEqualTo("{4,2,0,0,0,0,0,0,0}");
	}

	@Test
	void changingClassBringsThePactSlotsBackToTheNewMaximum() {
		CharacterSheet created = characterService.create(warlock(5).spells(List.of(spell("eldritch-blast", false))),
				owner);
		jdbc.update("update characters set pact_slots_used = 2, spell_slots_used = '{1,0,0,0,0,0,0,0,0}' where id = ?",
				created.getId());

		CharacterSheet warlock1 = characterService.update(created.getId(), update(created).level(1), owner);
		assertThat(warlock1.getPactMagic()).isEqualTo(new PactMagic(1, 1, 1));
		assertThat(slotsUsed(created.getId())).isEqualTo("{0,0,0,0,0,0,0,0,0}"); // no spell slots for a warlock

		CharacterSheet fighter = characterService.update(created.getId(), update(warlock1)
				.characterClass(CharacterClass.FIGHTER).spells(List.of()), owner);
		assertThat(fighter.getPactMagic()).isNull();
		assertThat(jdbc.queryForObject("select pact_slots_used from characters where id = ?", Integer.class,
				created.getId())).isZero();
	}

	@Test
	void concentrationIsKeptByThePut() {
		CharacterSheet created = characterService.create(wizard(5), owner);
		CharacterSheet cast = combatService.castSpell(created.getId(), slot("hold-person", 2), owner).getCharacter();

		CharacterSheet updated = characterService.update(created.getId(), update(cast).name("Lia the Wise"), owner);

		assertThat(updated.getConcentration()).isEqualTo(new Concentration("hold-person", "Hold Person"));
	}

	// ---------- database constraints ----------

	@Test
	void theDatabaseRejectsMalformedSlotArrays() {
		UUID id = characterService.create(wizard(5), owner).getId();

		for (String value : List.of("'{0,0,0,0,0,0,0,0}'", "'{0,0,0,0,0,0,0,0,0,0}'", "'{0,0,0,0,NULL,0,0,0,0}'",
				"'{0,0,0,-1,0,0,0,0,0}'", "'{{0,0,0},{0,0,0},{0,0,0}}'")) {
			assertThatExceptionOfType(DataIntegrityViolationException.class).as(value).isThrownBy(() ->
					jdbc.update("update characters set spell_slots_used = " + value + " where id = ?", id));
			assertThatExceptionOfType(DataIntegrityViolationException.class).as(value).isThrownBy(() ->
					jdbc.update("update characters set extra_spell_slots = " + value + " where id = ?", id));
		}
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() ->
				jdbc.update("update characters set pact_slots_used = -1 where id = ?", id));
		assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() ->
				jdbc.update("update characters set concentration_spell = 'hellfire' where id = ?", id));
	}

	// ---------- helpers ----------

	private String slotsUsed(UUID id) {
		return jdbc.queryForObject("select spell_slots_used::text from characters where id = ?", String.class, id);
	}

	private String concentrationSpell(UUID id) {
		return jdbc.queryForObject("select concentration_spell from characters where id = ?", String.class, id);
	}

	/** INT 16 (+3), 20 HP. Spellbook with a cantrip, a ritual left unprepared and two concentration spells. */
	private static CharacterCreateRequest wizard(int level) {
		return new CharacterCreateRequest("Lia", Race.HUMAN, CharacterClass.WIZARD, Alignment.NEUTRAL_GOOD,
				new AbilityScores(8, 14, 12, 16, 12, 10), 12, 20)
				.level(level)
				.spells(List.of(
						spell("fire-bolt", false),
						spell("magic-missile", true),
						spell("detect-magic", false),
						spell("hold-person", true),
						spell("fireball", true)));
	}

	/** CHA 16 (+3). */
	private static CharacterCreateRequest warlock(int level) {
		return new CharacterCreateRequest("Vex", Race.TIEFLING, CharacterClass.WARLOCK, Alignment.CHAOTIC_NEUTRAL,
				new AbilityScores(8, 14, 14, 12, 10, 16), 12, 30)
				.level(level)
				.spells(List.of(spell("eldritch-blast", false), spell("hold-person", false)));
	}

	/** Life domain, WIS 16 (+3): cure wounds is a domain spell, always prepared. */
	private static CharacterCreateRequest cleric(int level) {
		return new CharacterCreateRequest("Mira", Race.HUMAN, CharacterClass.CLERIC, Alignment.LAWFUL_GOOD,
				new AbilityScores(12, 10, 14, 10, 16, 12), 16, 20)
				.subclass(Subclass.LIFE)
				.level(level);
	}

	/** Every editable field of the sheet, unchanged, as in CharacterSrdServiceTest. */
	private static CharacterUpdateRequest update(CharacterSheet sheet) {
		return new CharacterUpdateRequest()
				.name(sheet.getName())
				.race(sheet.getRace())
				.characterClass(sheet.getCharacterClass())
				.subclass(sheet.getSubclass())
				.level(sheet.getLevel())
				.alignment(sheet.getAlignment())
				.abilityScores(sheet.getAbilityScores())
				.featureChoices(new LinkedHashSet<>(sheet.getFeatureChoices()))
				.spells(sheet.getSpells().stream()
						.filter(spell -> !spell.getAlwaysPrepared())
						.map(spell -> spell(spell.getSpell(), spell.getPrepared()))
						.toList())
				.armorClass(sheet.getArmorClass())
				.armorWorn(sheet.getArmorWorn())
				.shieldEquipped(sheet.getShieldEquipped())
				.speed(sheet.getSpeed())
				.maxHp(sheet.getMaxHp())
				.currentHp(sheet.getCurrentHp())
				.temporaryHp(sheet.getTemporaryHp())
				.version(sheet.getVersion());
	}

	private static CharacterSpellRequest spell(String key, boolean prepared) {
		return new CharacterSpellRequest(key).prepared(prepared);
	}

	private static SpellCastRequest cast(String spell, String method) {
		return new SpellCastRequest(spell, it.lorenzoscarpa.dnd.api.model.CastMethod.valueOf(method));
	}

	private static SpellCastRequest slot(String spell, int level) {
		return cast(spell, "SLOT").slotLevel(level);
	}

	private static DamageRequest damage(int amount) {
		return new DamageRequest(amount, it.lorenzoscarpa.dnd.api.model.DamageType.FIRE);
	}

	private static DiceRoll dice(int count, String die, int bonus) {
		return new DiceRoll().count(count).die(it.lorenzoscarpa.dnd.api.model.Die.valueOf(die)).bonus(bonus);
	}
}
