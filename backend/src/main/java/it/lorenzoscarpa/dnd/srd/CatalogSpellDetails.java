package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.AbilityKey;
import it.lorenzoscarpa.dnd.character.AttackKind;
import java.util.List;

/**
 * What casting a spell needs to know about it, on top of {@link CatalogSpell}.
 *
 * @param school      as in the SRD data (e.g. {@code Evocation})
 * @param attackKind  null if the spell needs no attack roll
 * @param saveAbility null if the spell needs no saving throw
 * @param dice        every row of damage and healing dice, in no particular order
 */
public record CatalogSpellDetails(CatalogSpell spell, String school, boolean ritual, boolean concentration,
		AttackKind attackKind, AbilityKey saveAbility, List<CatalogSpellDice> dice) {
}
