package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.srd.CatalogClassFeature;
import it.lorenzoscarpa.dnd.srd.CatalogTrait;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What the automated features of one character need from the catalog, computed once per request by
 * {@link CharacterFeatureDataLoader}: for the rules and for the sheet.
 *
 * @param resources     the resources the character has, in the order of the sheet
 * @param owner         who has the features, with the class table at the character level
 * @param classFeatures every feature of the class, options included, in catalog order
 * @param traits        the traits of the race and subrace
 * @param featureIds    the keys and groups of the features the character has ({@link FeatureRules#ids})
 * @param monkWeapons   the SRD weapons of the attacks that are monk weapons
 */
record CharacterFeatureData(List<ResourceDefinition> resources, FeatureRules.Owner owner,
		List<CatalogClassFeature> classFeatures, List<CatalogTrait> traits, Set<String> featureIds,
		Set<String> monkWeapons) {

	CharacterFeatureData {
		resources = List.copyOf(resources);
		classFeatures = List.copyOf(classFeatures);
		traits = List.copyOf(traits);
		featureIds = Set.copyOf(featureIds);
		monkWeapons = Set.copyOf(monkWeapons);
	}

	Optional<ResourceDefinition> resource(String key) {
		return resources.stream().filter(resource -> resource.key().equals(key)).findFirst();
	}

	/**
	 * What the passive effects depend on, from the character as it is now: the active effects,
	 * the armor and the vital state can change after this data was loaded.
	 */
	PassiveEffects.Owner passiveOwner(CharacterEntity character) {
		return new PassiveEffects.Owner(featureIds, owner.level(), owner.modifier(), owner.values(),
				Set.copyOf(character.getActiveEffects()), Set.copyOf(character.getFeatureChoices()),
				character.getRace(), character.getDraconicAncestry(), character.getArmorWorn(),
				character.isShieldEquipped(), conscious(character));
	}

	/** As for casting spells: not dead, above 0 HP and without the unconscious condition. */
	static boolean conscious(CharacterEntity character) {
		return CharacterRules.vitalStatus(character.isDead(), character.getCurrentHp(),
				character.getDeathSaveSuccesses()) == VitalStatus.CONSCIOUS
				&& !character.getConditions().contains(Condition.UNCONSCIOUS);
	}
}
