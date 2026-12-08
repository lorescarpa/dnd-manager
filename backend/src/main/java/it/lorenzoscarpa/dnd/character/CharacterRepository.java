package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CharacterRepository extends JpaRepository<CharacterEntity, UUID> {

	/** "select new" builds the records directly from the columns: one query, no entities loaded. */
	@Query("""
			select new it.lorenzoscarpa.dnd.character.CharacterSummary(
				c.id, c.name, c.race, c.characterClass, c.level, c.campaignId)
			from CharacterEntity c
			where c.ownerId = :ownerId
			order by c.name, c.id
			""")
	List<CharacterSummary> findSummariesByOwnerId(@Param("ownerId") UUID ownerId);

	/**
	 * True if the user may read the character: owner, DM of its campaign, or owner of another
	 * character in the same campaign. False also when the character does not exist.
	 *
	 * <p>When campaign_id is null, "o.campaignId = c.campaignId" is never true (null = null is
	 * not true in SQL), so characters without a campaign are readable only by their owner.
	 */
	@Query("""
			select count(c) > 0 from CharacterEntity c
			where c.id = :characterId
			  and (c.ownerId = :userId
			       or exists (select 1 from CampaignEntity k
			                  where k.id = c.campaignId and k.dmId = :userId)
			       or exists (select 1 from CharacterEntity o
			                  where o.campaignId = c.campaignId and o.ownerId = :userId))
			""")
	boolean isReadableBy(@Param("characterId") UUID characterId, @Param("userId") UUID userId);

	/**
	 * Loads the character and locks its row until the transaction ends ("select … for update"):
	 * another transaction that asks for the same lock waits here, then reads the state saved by
	 * the first one. Used by the combat actions, which do not send a version (docs/decisions.md):
	 * two damages sent together are applied one after the other, none is lost.
	 *
	 * <p>Only the characters row is locked; the child tables are read normally, which is enough
	 * because every change to a character goes through this row (its version).
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select c from CharacterEntity c where c.id = :id")
	Optional<CharacterEntity> findByIdForUpdate(@Param("id") UUID id);

	/**
	 * Links the character to the campaign only if it belongs to the user and has no campaign yet.
	 * Returns the rows changed: 0 means the condition no longer held (e.g. a concurrent join won).
	 * One atomic UPDATE, so two joins of the same character cannot both succeed.
	 *
	 * <p>A bulk UPDATE bypasses the entity: @Version is not incremented on purpose (campaignId is not
	 * part of what PUT replaces), and @UpdateTimestamp does not run, so the time is passed in.
	 * flushAutomatically writes pending entity changes first; clearAutomatically empties the
	 * persistence context afterwards, so no stale copy of the character stays in memory.
	 *
	 * <p>Throws DataIntegrityViolationException if the user already has a character in the campaign
	 * (constraint uq_characters_owner_campaign).
	 */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("""
			update CharacterEntity c
			set c.campaignId = :campaignId, c.updatedAt = :now
			where c.id = :characterId and c.ownerId = :ownerId and c.campaignId is null
			""")
	int joinCampaign(@Param("characterId") UUID characterId, @Param("ownerId") UUID ownerId,
			@Param("campaignId") UUID campaignId, @Param("now") Instant now);

	/** Unlinks the character only if it is linked to this campaign; returns the rows changed. */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("""
			update CharacterEntity c
			set c.campaignId = null, c.updatedAt = :now
			where c.id = :characterId and c.campaignId = :campaignId
			""")
	int leaveCampaign(@Param("characterId") UUID characterId, @Param("campaignId") UUID campaignId,
			@Param("now") Instant now);
}
