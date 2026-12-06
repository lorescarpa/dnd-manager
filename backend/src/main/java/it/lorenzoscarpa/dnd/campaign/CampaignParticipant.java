package it.lorenzoscarpa.dnd.campaign;

import java.util.UUID;

/** A character linked to a campaign, with its owner's display name. Read with one query. */
public record CampaignParticipant(UUID userId, String displayName, UUID characterId, String characterName) {
}
