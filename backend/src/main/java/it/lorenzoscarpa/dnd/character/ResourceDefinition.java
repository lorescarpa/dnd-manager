package it.lorenzoscarpa.dnd.character;

/**
 * A resource of an automated feature that the character has (e.g. uses of Rage, ki points).
 *
 * @param key      the {@code CatalogKey} of api.yaml (e.g. {@code RAGE})
 * @param name     the SRD name, in English as the catalog texts
 * @param max      null for the counters without maximum (Relentless Rage, Overchannel)
 * @param recharge SHORT_REST (also with a long rest) or LONG_REST
 */
public record ResourceDefinition(String key, String name, Integer max, Recharge recharge) {

	public boolean isCounter() {
		return max == null;
	}
}
