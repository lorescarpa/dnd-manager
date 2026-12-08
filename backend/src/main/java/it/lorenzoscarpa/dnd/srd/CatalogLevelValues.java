package it.lorenzoscarpa.dnd.srd;

import java.util.Map;
import java.util.OptionalInt;

/**
 * The values of the class table at one level. A key without value is 0 (the feature does not exist
 * yet); an empty OptionalInt means no limit (e.g. Rage at 20th level).
 *
 * @param ofClass    values of the class
 * @param ofSubclass values of the subclass of the character (none without subclass); kept apart
 *                   because a key can mean another feature (paladin: Aura of Protection, Devotion:
 *                   Aura of Devotion)
 */
public record CatalogLevelValues(Map<ClassLevelValue, OptionalInt> ofClass,
		Map<ClassLevelValue, OptionalInt> ofSubclass) {

	public CatalogLevelValues {
		ofClass = Map.copyOf(ofClass);
		ofSubclass = Map.copyOf(ofSubclass);
	}

	public OptionalInt classValue(ClassLevelValue key) {
		return ofClass.getOrDefault(key, OptionalInt.of(0));
	}

	public OptionalInt subclassValue(ClassLevelValue key) {
		return ofSubclass.getOrDefault(key, OptionalInt.of(0));
	}
}
