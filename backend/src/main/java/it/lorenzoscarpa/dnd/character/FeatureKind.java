package it.lorenzoscarpa.dnd.character;

/**
 * How an automated feature works (docs/domain.md, "Come leggere l'elenco", column Tipo). Constant
 * names match the API codes (see FeatureKind in api.yaml).
 */
public enum FeatureKind {
	/** Changes the computed values without actions (e.g. Fast Movement). */
	PASSIVE,
	/** Defines a resource that other features spend (e.g. Ki). */
	RESOURCE,
	/** Applies its effect at once (e.g. Second Wind). */
	USE,
	/** Starts an effect saved in {@code activeEffects} (e.g. Rage). */
	EFFECT,
	/** Only shown, with the SRD description. */
	DESCRIPTIVE
}
