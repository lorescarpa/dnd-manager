package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * An option chosen for an SRD feature (e.g. the Defense fighting style), by catalog key.
 *
 * <p>@Embeddable record: a value without an id, stored as a row of the collection table.
 * Hibernate creates it through the canonical constructor, so it can stay immutable.
 */
@Embeddable
public record FeatureChoice(
		@Column(name = "feature_key", nullable = false) String feature,
		@Column(name = "option_key", nullable = false) String option) {
}
