package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.character.SpellSlotRules.PactSlots;
import it.lorenzoscarpa.dnd.srd.CatalogSpellcasting;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Spell slots and pact slots from the SRD class tables (rows copied from the SRD). */
class SpellSlotRulesTest {

	private static final CatalogSpellcasting WIZARD_5 = table(4, 3, 2, 0, 0, 0, 0, 0, 0);
	private static final CatalogSpellcasting WARLOCK_5 = table(0, 0, 2, 0, 0, 0, 0, 0, 0);
	private static final CatalogSpellcasting WARLOCK_11 = table(0, 0, 0, 0, 3, 0, 0, 0, 0);
	private static final CatalogSpellcasting PALADIN_1 = table(0, 0, 0, 0, 0, 0, 0, 0, 0);

	@Test
	void maxSlotsAreTheTableSlotsPlusTheExtraOnes() {
		assertThat(SpellSlotRules.maxSlots(CharacterClass.WIZARD, Optional.of(WIZARD_5), SpellSlotRules.none()))
				.containsExactly(4, 3, 2, 0, 0, 0, 0, 0, 0);
		assertThat(SpellSlotRules.maxSlots(CharacterClass.SORCERER, Optional.of(WIZARD_5),
				List.of(0, 1, 0, 0, 2, 0, 0, 0, 0)))
				.containsExactly(4, 4, 2, 0, 2, 0, 0, 0, 0);
	}

	@Test
	void theWarlockTableSlotsArePactSlotsNotSpellSlots() {
		assertThat(SpellSlotRules.maxSlots(CharacterClass.WARLOCK, Optional.of(WARLOCK_5), SpellSlotRules.none()))
				.containsOnly(0);
		assertThat(SpellSlotRules.pactSlots(CharacterClass.WARLOCK, Optional.of(WARLOCK_5)))
				.contains(new PactSlots(3, 2));
		assertThat(SpellSlotRules.pactSlots(CharacterClass.WARLOCK, Optional.of(WARLOCK_11)))
				.contains(new PactSlots(5, 3));
	}

	@Test
	void classesWithoutSlotsHaveNone() {
		assertThat(SpellSlotRules.maxSlots(CharacterClass.FIGHTER, Optional.empty(), SpellSlotRules.none()))
				.containsOnly(0);
		assertThat(SpellSlotRules.maxSlots(CharacterClass.PALADIN, Optional.of(PALADIN_1), SpellSlotRules.none()))
				.containsOnly(0);
		assertThat(SpellSlotRules.pactSlots(CharacterClass.WIZARD, Optional.of(WIZARD_5))).isEmpty();
		assertThat(SpellSlotRules.pactSlots(CharacterClass.WARLOCK, Optional.empty())).isEmpty();
	}

	@Test
	void usedSlotsAboveTheNewMaximumGoBackToIt() {
		assertThat(SpellSlotRules.clampUsed(List.of(4, 3, 2, 1, 0, 0, 0, 0, 0), List.of(4, 2, 0, 0, 0, 0, 0, 0, 0)))
				.containsExactly(4, 2, 0, 0, 0, 0, 0, 0, 0);
		assertThat(SpellSlotRules.clampUsed(List.of(1, 0, 0, 0, 0, 0, 0, 0, 0), List.of(4, 3, 2, 0, 0, 0, 0, 0, 0)))
				.containsExactly(1, 0, 0, 0, 0, 0, 0, 0, 0);
	}

	@Test
	void usedPactSlotsGoBackToTheNewMaximum() {
		assertThat(SpellSlotRules.clampPactUsed(2, Optional.of(new PactSlots(1, 1)))).isEqualTo(1);
		assertThat(SpellSlotRules.clampPactUsed(1, Optional.of(new PactSlots(3, 2)))).isEqualTo(1);
		assertThat(SpellSlotRules.clampPactUsed(2, Optional.empty())).isZero(); // no longer a warlock
	}

	@Test
	void spendingASlotAddsOneAtItsLevel() {
		assertThat(SpellSlotRules.spend(List.of(1, 0, 0, 0, 0, 0, 0, 0, 0), 3))
				.containsExactly(1, 0, 1, 0, 0, 0, 0, 0, 0);
	}

	private static CatalogSpellcasting table(Integer... slots) {
		return new CatalogSpellcasting(3, null, List.of(slots));
	}
}
