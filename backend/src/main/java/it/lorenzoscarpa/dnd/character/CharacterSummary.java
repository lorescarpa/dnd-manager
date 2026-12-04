package it.lorenzoscarpa.dnd.character;

import java.util.UUID;

/**
 * Read-only projection for the character list: only columns of {@code characters}, filled by a
 * single JPQL query (no entities, no collections, so no N+1).
 */
public record CharacterSummary(
		UUID id,
		String name,
		Race race,
		CharacterClass characterClass,
		int level,
		UUID campaignId) {
}
