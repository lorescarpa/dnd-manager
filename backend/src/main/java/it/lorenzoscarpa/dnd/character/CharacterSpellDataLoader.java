package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogSubclassSpell;
import it.lorenzoscarpa.dnd.srd.SrdCatalog;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Reads from the catalog what the spells of a character need. Shared by the services that return
 * the sheet: every response lists the spells with name and level, and the subclass spells.
 *
 * <p>The reads touch only the catalog tables. Hibernate flushes pending changes before a query
 * only when the query reads a table they change, so a character still being validated is not
 * written by these reads.
 */
@Component
class CharacterSpellDataLoader {

	private final SrdCatalog srdCatalog;

	CharacterSpellDataLoader(SrdCatalog srdCatalog) {
		this.srdCatalog = srdCatalog;
	}

	/** For the spells saved in the character. */
	CharacterSpellData load(CharacterEntity character) {
		return load(character, character.getSpells().stream().map(CharacterSpell::spell).toList());
	}

	/** For the given spells (those of a request), with the class, subclass and level of the character. */
	CharacterSpellData load(CharacterEntity character, Collection<String> spellKeys) {
		Subclass subclass = character.getSubclass();
		List<CatalogSubclassSpell> subclassSpells = subclass == null || subclass == Subclass.CUSTOM
				? List.of()
				: srdCatalog.subclassSpells(subclass);
		String concentration = character.getConcentrationSpell();
		return new CharacterSpellData(
				srdCatalog.spellcasting(character.getCharacterClass(), character.getLevel()),
				srdCatalog.spells(spellKeys),
				subclassSpells,
				concentration == null
						? Optional.empty()
						: Optional.ofNullable(srdCatalog.spells(List.of(concentration)).get(concentration)));
	}
}
