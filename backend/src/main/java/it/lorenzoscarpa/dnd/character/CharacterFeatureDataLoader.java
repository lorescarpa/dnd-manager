package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.SrdCatalog;
import org.springframework.stereotype.Component;

/**
 * Reads from the catalog what the automated features of a character need, as
 * {@link CharacterSpellDataLoader} does for the spells. Only catalog tables are read, so pending
 * changes of the character are not flushed by these queries.
 */
@Component
class CharacterFeatureDataLoader {

	private final SrdCatalog srdCatalog;

	CharacterFeatureDataLoader(SrdCatalog srdCatalog) {
		this.srdCatalog = srdCatalog;
	}

	/** For the character as it is now (also before saving a PUT). */
	CharacterFeatureData load(CharacterEntity character) {
		Subclass subclass = character.getSubclass() == Subclass.CUSTOM ? null : character.getSubclass();
		AbilityScores scores = character.getAbilityScores();
		return new CharacterFeatureData(ResourceRules.resources(new ResourceRules.Owner(
				character.getCharacterClass(), subclass, character.getLevel(), character.getRace(),
				ability -> CharacterRules.abilityModifier(scores.score(ability)),
				character.getFeatureChoices(),
				srdCatalog.levelValues(character.getCharacterClass(), subclass, character.getLevel()))));
	}
}
