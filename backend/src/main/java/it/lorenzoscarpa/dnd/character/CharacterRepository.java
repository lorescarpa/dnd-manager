package it.lorenzoscarpa.dnd.character;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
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
	 * <p>Native SQL because there is no Campaign entity yet (see decisions.md): JPQL can only
	 * query mapped entities. To be rewritten in JPQL with the campaign step.
	 */
	@Query(nativeQuery = true, value = """
			select exists (
				select 1 from characters c
				where c.id = :characterId
				  and (c.owner_id = :userId
				       or exists (select 1 from campaigns k
				                  where k.id = c.campaign_id and k.dm_id = :userId)
				       or exists (select 1 from characters other
				                  where other.campaign_id = c.campaign_id and other.owner_id = :userId)))
			""")
	boolean isReadableBy(@Param("characterId") UUID characterId, @Param("userId") UUID userId);
}
