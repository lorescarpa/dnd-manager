package it.lorenzoscarpa.dnd.campaign;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

/**
 * Campaign. Maps the {@code campaigns} table (V1__init.sql).
 *
 * <p>No @Version: the contract chose "last write wins" for PUT /campaigns/{id}. Participants are
 * not a field: they are derived from the characters whose campaign_id points here, and
 * CharacterEntity keeps that link as a plain UUID column.
 */
@Entity
@Table(name = "campaigns")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA, not meant for application code
public class CampaignEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Setter
	@Column(nullable = false)
	private String title;

	@Setter
	private String description;

	/** Set once from the authenticated user; the DM role is not transferable. */
	@Column(name = "dm_id", nullable = false, updatable = false)
	private UUID dmId;

	/**
	 * The column is char(8), not varchar: without the explicit type, Hibernate's schema
	 * validation (ddl-auto=validate) would reject the mapping at startup.
	 */
	@Setter
	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(name = "invite_code", nullable = false, length = InviteCodeGenerator.LENGTH)
	private String inviteCode;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	public CampaignEntity(UUID dmId, String inviteCode) {
		this.dmId = dmId;
		this.inviteCode = inviteCode;
	}
}
