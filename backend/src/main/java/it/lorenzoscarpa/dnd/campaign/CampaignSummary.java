package it.lorenzoscarpa.dnd.campaign;

import java.util.UUID;

/** Read-only projection for the campaign list, filled by a single JPQL query. */
public record CampaignSummary(UUID id, String title, UUID dmId) {
}
