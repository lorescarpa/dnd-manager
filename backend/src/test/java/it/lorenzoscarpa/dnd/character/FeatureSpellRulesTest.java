package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import it.lorenzoscarpa.dnd.character.SpellSlotRules.PactSlots;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FeatureSpellRulesTest {

	private static final CatalogSpell THAUMATURGY = spell("thaumaturgy", 0);
	private static final CatalogSpell HELLISH_REBUKE = spell("hellish-rebuke", 1);
	private static final CatalogSpell DARKNESS = spell("darkness", 2);
	private static final CatalogSpell FIRE_BOLT = spell("fire-bolt", 0);
	private static final CatalogSpell MAGE_ARMOR = spell("mage-armor", 1);
	private static final CatalogSpell SLOW = spell("slow", 3);

	private static final List<ResourceDefinition> TIEFLING = List.of(
			new ResourceDefinition("INFERNAL_LEGACY_HELLISH_REBUKE", "Infernal Legacy (Hellish Rebuke)", 1,
					Recharge.LONG_REST),
			new ResourceDefinition("INFERNAL_LEGACY_DARKNESS", "Infernal Legacy (Darkness)", 1, Recharge.LONG_REST));

	// ---------- the feature ----------

	@Test
	void theCharacterNeedsTheFeature() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("infernal-legacy", THAUMATURGY, caster(5, Set.of())))
				.withMessage("The character has no infernal-legacy");
	}

	@Test
	void aFeatureGrantsOnlyItsSpells() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("infernal-legacy", FIRE_BOLT, tiefling(5)))
				.withMessage("infernal-legacy does not grant fire-bolt");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("rage", FIRE_BOLT, caster(5, Set.of("rage"))))
				.withMessage("rage does not grant fire-bolt");
	}

	// ---------- Infernal Legacy ----------

	@Test
	void thaumaturgyAtWillAtTheCharacterLevel() {
		assertThat(FeatureSpellRules.cast("infernal-legacy", THAUMATURGY, tiefling(1)))
				.isEqualTo(new FeatureSpellRules.Cast(1, AbilityKey.CHA, Map.of(), 0));
	}

	@Test
	void hellishRebukeFromThirdLevelAsASecondLevelSpell() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("infernal-legacy", HELLISH_REBUKE, tiefling(2)))
				.withMessage("infernal-legacy grants hellish-rebuke from level 3: the character is level 2");

		assertThat(FeatureSpellRules.cast("infernal-legacy", HELLISH_REBUKE, tiefling(3))).isEqualTo(
				new FeatureSpellRules.Cast(2, AbilityKey.CHA, Map.of("INFERNAL_LEGACY_HELLISH_REBUKE", 1), 0));
	}

	@Test
	void darknessFromFifthLevelOncePerLongRest() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("infernal-legacy", DARKNESS, tiefling(4)))
				.withMessage("infernal-legacy grants darkness from level 5: the character is level 4");
		assertThat(FeatureSpellRules.cast("infernal-legacy", DARKNESS, tiefling(5))).isEqualTo(
				new FeatureSpellRules.Cast(2, AbilityKey.CHA, Map.of("INFERNAL_LEGACY_DARKNESS", 1), 0));

		FeatureSpellRules.Caster used = new FeatureSpellRules.Caster(5, Set.of("infernal-legacy"), Set.of(), TIEFLING,
				Map.of("INFERNAL_LEGACY_DARKNESS", 1), Optional.empty(), 0);
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("infernal-legacy", DARKNESS, used))
				.withMessage("No INFERNAL_LEGACY_DARKNESS left: 1 of 1 used");
	}

	// ---------- High Elf Cantrip ----------

	@Test
	void theHighElfCastsTheChosenCantripWithIntelligence() {
		FeatureSpellRules.Caster elf = new FeatureSpellRules.Caster(7, Set.of("high-elf-cantrip"),
				Set.of(new FeatureChoice("high-elf-cantrip", "fire-bolt")), List.of(), Map.of(), Optional.empty(), 0);

		assertThat(FeatureSpellRules.cast("high-elf-cantrip", FIRE_BOLT, elf))
				.isEqualTo(new FeatureSpellRules.Cast(7, AbilityKey.INT, Map.of(), 0));
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("high-elf-cantrip", THAUMATURGY, elf))
				.withMessage("high-elf-cantrip does not grant thaumaturgy");
	}

	// ---------- invocations ----------

	@Test
	void anAtWillInvocationSpendsNothing() {
		FeatureSpellRules.Caster warlock = warlock(Set.of("eldritch-invocation-armor-of-shadows"), Map.of(), 0);

		assertThat(FeatureSpellRules.cast("eldritch-invocation-armor-of-shadows", MAGE_ARMOR, warlock))
				.isEqualTo(new FeatureSpellRules.Cast(1, AbilityKey.CHA, Map.of(), 0));
	}

	@Test
	void aOncePerLongRestInvocationSpendsTheUseAndAPactSlot() {
		FeatureSpellRules.Caster warlock = warlock(Set.of("eldritch-invocation-mire-the-mind"), Map.of(), 1);

		// pact slots of 3rd level at 5th level
		assertThat(FeatureSpellRules.cast("eldritch-invocation-mire-the-mind", SLOW, warlock))
				.isEqualTo(new FeatureSpellRules.Cast(3, AbilityKey.CHA, Map.of("MIRE_THE_MIND", 1), 2));
	}

	@Test
	void aOncePerLongRestInvocationNeedsTheUseAndAPactSlot() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("eldritch-invocation-mire-the-mind", SLOW,
						warlock(Set.of("eldritch-invocation-mire-the-mind"), Map.of("MIRE_THE_MIND", 1), 0)))
				.withMessage("No MIRE_THE_MIND left: 1 of 1 used");
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.cast("eldritch-invocation-mire-the-mind", SLOW,
						warlock(Set.of("eldritch-invocation-mire-the-mind"), Map.of(), 2)))
				.withMessage("No pact slots left: 2 of 2 used");
	}

	@Test
	void everyInvocationGrantsOneSpell() {
		assertThat(FeatureSpellRules.invocationSpells()).hasSize(19)
				.containsEntry("eldritch-invocation-fiendish-vigor", "false-life")
				.containsEntry("eldritch-invocation-thief-of-five-fates", "bane");
	}

	// ---------- Mystic Arcanum ----------

	@Test
	void mysticArcanumOncePerLongRest() {
		List<ResourceDefinition> resources = List.of(
				new ResourceDefinition("MYSTIC_ARCANUM_6", "Mystic Arcanum (6th level)", 1, Recharge.LONG_REST));

		assertThat(FeatureSpellRules.spendMysticArcanum(6, resources, Map.of()))
				.isEqualTo(Map.of("MYSTIC_ARCANUM_6", 1));
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.spendMysticArcanum(6, resources, Map.of("MYSTIC_ARCANUM_6", 1)))
				.withMessage("No MYSTIC_ARCANUM_6 left: 1 of 1 used");
	}

	@Test
	void mysticArcanumOfALevelNotReached() {
		assertThatExceptionOfType(RuleViolationException.class)
				.isThrownBy(() -> FeatureSpellRules.spendMysticArcanum(7, List.of(), Map.of()))
				.withMessage("The character has no Mystic Arcanum of level 7");
	}

	// ---------- helpers ----------

	private static FeatureSpellRules.Caster tiefling(int level) {
		return new FeatureSpellRules.Caster(level, Set.of("infernal-legacy"), Set.of(), TIEFLING, Map.of(),
				Optional.empty(), 0);
	}

	private static FeatureSpellRules.Caster caster(int level, Set<String> featureIds) {
		return new FeatureSpellRules.Caster(level, featureIds, Set.of(), List.of(), Map.of(), Optional.empty(), 0);
	}

	/** 5th level: 2 pact slots of 3rd level, Mire the Mind once per long rest. */
	private static FeatureSpellRules.Caster warlock(Set<String> featureIds, Map<String, Integer> uses, int pactUsed) {
		return new FeatureSpellRules.Caster(5, featureIds, Set.of(),
				List.of(new ResourceDefinition("MIRE_THE_MIND", "Mire the Mind", 1, Recharge.LONG_REST)), uses,
				Optional.of(new PactSlots(3, 2)), pactUsed);
	}

	private static CatalogSpell spell(String key, int level) {
		return new CatalogSpell(key, key, level, Set.of());
	}
}
