package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogBreathWeapon;
import it.lorenzoscarpa.dnd.srd.CatalogClassFeature;
import it.lorenzoscarpa.dnd.srd.CatalogLevelValues;
import it.lorenzoscarpa.dnd.srd.CatalogTrait;
import it.lorenzoscarpa.dnd.srd.SrdCatalog;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;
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
		ToIntFunction<AbilityKey> modifier = ability -> CharacterRules.abilityModifier(scores.score(ability));
		int level = character.getLevel();
		CatalogLevelValues values = srdCatalog.levelValues(character.getCharacterClass(), subclass, level);
		// a dragonborn always has an ancestry (CharacterRules); the check keeps the loader safe
		CatalogBreathWeapon breathWeapon = character.getRace() == Race.DRAGONBORN
				&& character.getDraconicAncestry() != null
				? srdCatalog.breathWeapon(character.getDraconicAncestry(), level)
				: null;
		FeatureRules.Owner owner = new FeatureRules.Owner(character.getCharacterClass(), subclass, level, modifier,
				Set.copyOf(character.getFeatureChoices()), values, breathWeapon);
		List<CatalogClassFeature> classFeatures = srdCatalog.classFeatures(character.getCharacterClass());
		List<CatalogTrait> traits = srdCatalog.traits(character.getRace(), character.getSubrace());
		return new CharacterFeatureData(
				ResourceRules.resources(new ResourceRules.Owner(character.getCharacterClass(), subclass, level,
						character.getRace(), modifier, character.getFeatureChoices(), values)),
				owner, classFeatures, traits, FeatureRules.ids(owner, classFeatures, traits),
				srdCatalog.monkWeapons(character.getAttacks().stream()
						.map(AttackEntity::getSrdWeapon)
						.filter(Objects::nonNull)
						.collect(Collectors.toSet())));
	}
}
