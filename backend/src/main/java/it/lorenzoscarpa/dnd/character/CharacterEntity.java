package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Character sheet. Maps the {@code characters} table and its child tables (V1__init.sql).
 *
 * <p>The three collections are lazy and never fetched together in one query: joining them would
 * multiply rows (skills × saving throws × items). Lists use the {@link CharacterSummary}
 * projection and never touch them.
 *
 * <p>Collections are replaced through the {@code replace…} methods, which clear and refill the
 * same instance. Assigning a new collection would break Hibernate: it tracks changes on the
 * instance it loaded, and with orphanRemoval it refuses a collection that is "no longer
 * referenced".
 */
@Entity
@Table(name = "characters")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA, not meant for application code
public class CharacterEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	/** Set once from the authenticated user; ownership is not transferable. */
	@Column(name = "owner_id", nullable = false, updatable = false)
	private UUID ownerId;

	/** Changed only by joining or leaving a campaign, never by the character endpoints. */
	@Setter
	@Column(name = "campaign_id")
	private UUID campaignId;

	@Setter
	@Column(nullable = false)
	private String name;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Race race;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(name = "character_class", nullable = false)
	private CharacterClass characterClass;

	@Setter
	private String subclass;

	@Setter
	@Column(nullable = false)
	private int level;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Alignment alignment;

	@Setter
	@Embedded
	@AttributeOverride(name = "strength", column = @Column(name = "str_score", nullable = false))
	@AttributeOverride(name = "dexterity", column = @Column(name = "dex_score", nullable = false))
	@AttributeOverride(name = "constitution", column = @Column(name = "con_score", nullable = false))
	@AttributeOverride(name = "intelligence", column = @Column(name = "int_score", nullable = false))
	@AttributeOverride(name = "wisdom", column = @Column(name = "wis_score", nullable = false))
	@AttributeOverride(name = "charisma", column = @Column(name = "cha_score", nullable = false))
	private AbilityScores abilityScores;

	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_saving_throw_proficiencies",
			joinColumns = @JoinColumn(name = "character_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "ability", nullable = false)
	private Set<AbilityKey> savingThrowProficiencies = new HashSet<>();

	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_skill_proficiencies",
			joinColumns = @JoinColumn(name = "character_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "skill", nullable = false)
	private Set<SkillKey> skillProficiencies = new HashSet<>();

	@Setter
	@Column(name = "armor_class", nullable = false)
	private int armorClass;

	@Setter
	@Column(nullable = false)
	private int speed;

	@Setter
	@Column(name = "max_hp", nullable = false)
	private int maxHp;

	@Setter
	@Column(name = "current_hp", nullable = false)
	private int currentHp;

	@Setter
	@Column(name = "temporary_hp", nullable = false)
	private int temporaryHp;

	/** Items are saved and deleted with the character; ordered by name in every read. */
	@Getter(AccessLevel.NONE)
	@OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("name")
	private List<InventoryItemEntity> inventory = new ArrayList<>();

	/**
	 * Optimistic lock: Hibernate adds "where version = ?" to every UPDATE and increments it.
	 * This alone only protects the current transaction; the service also compares the version
	 * the client sent.
	 */
	@Version
	@Column(nullable = false)
	private Long version;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	public CharacterEntity(UUID ownerId) {
		this.ownerId = ownerId;
	}

	public Set<AbilityKey> getSavingThrowProficiencies() {
		return Collections.unmodifiableSet(savingThrowProficiencies);
	}

	public void replaceSavingThrowProficiencies(Collection<AbilityKey> abilities) {
		savingThrowProficiencies.clear();
		savingThrowProficiencies.addAll(abilities);
	}

	public Set<SkillKey> getSkillProficiencies() {
		return Collections.unmodifiableSet(skillProficiencies);
	}

	public void replaceSkillProficiencies(Collection<SkillKey> skills) {
		skillProficiencies.clear();
		skillProficiencies.addAll(skills);
	}

	public List<InventoryItemEntity> getInventory() {
		return Collections.unmodifiableList(inventory);
	}

	/** Removed items are deleted (orphanRemoval); new ones are inserted with the character. */
	public void replaceInventory(Collection<InventoryItemEntity> items) {
		inventory.clear();
		items.forEach(this::addInventoryItem);
	}

	private void addInventoryItem(InventoryItemEntity item) {
		item.setCharacter(this); // owning side of the relation: sets character_id
		inventory.add(item);
	}
}
