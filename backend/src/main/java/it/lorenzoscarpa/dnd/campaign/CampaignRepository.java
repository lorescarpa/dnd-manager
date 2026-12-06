package it.lorenzoscarpa.dnd.campaign;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Some queries join entities that have no JPA relation (CharacterEntity.campaignId is a plain
 * UUID): JPQL allows {@code join Entity e on ...} and subqueries on any mapped entity.
 */
public interface CampaignRepository extends JpaRepository<CampaignEntity, UUID> {

	/** The code must already be normalized (upper case); the comparison is exact. */
	Optional<CampaignEntity> findByInviteCode(String inviteCode);

	boolean existsByInviteCode(String inviteCode);

	/** Campaigns where the user is DM or owns a linked character. */
	@Query("""
			select new it.lorenzoscarpa.dnd.campaign.CampaignSummary(k.id, k.title, k.dmId)
			from CampaignEntity k
			where k.dmId = :userId
			   or exists (select 1 from CharacterEntity c
			              where c.campaignId = k.id and c.ownerId = :userId)
			order by k.title, k.id
			""")
	List<CampaignSummary> findSummariesForUser(@Param("userId") UUID userId);

	@Query("""
			select new it.lorenzoscarpa.dnd.campaign.CampaignParticipant(u.id, u.displayName, c.id, c.name)
			from CharacterEntity c
			join UserEntity u on u.id = c.ownerId
			where c.campaignId = :campaignId
			order by u.displayName, c.id
			""")
	List<CampaignParticipant> findParticipants(@Param("campaignId") UUID campaignId);

	/** True if the user owns a character linked to the campaign. */
	@Query("""
			select count(c) > 0 from CharacterEntity c
			where c.campaignId = :campaignId and c.ownerId = :userId
			""")
	boolean isParticipant(@Param("campaignId") UUID campaignId, @Param("userId") UUID userId);
}
