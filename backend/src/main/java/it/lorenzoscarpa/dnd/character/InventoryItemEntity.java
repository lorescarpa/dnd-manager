package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Inventory item. Maps {@code inventory_items}; created and deleted only through its character. */
@Entity
@Table(name = "inventory_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA, not meant for application code
public class InventoryItemEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	/**
	 * Owning side of the relation (holds character_id). Lazy: an item never needs its character
	 * loaded, and the default for @ManyToOne would be eager.
	 */
	@Getter(AccessLevel.NONE)
	@Setter(AccessLevel.PACKAGE) // set by CharacterEntity.replaceInventory
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "character_id", nullable = false, updatable = false)
	private CharacterEntity character;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private int quantity;

	private String notes;

	public InventoryItemEntity(String name, int quantity, String notes) {
		this.name = name;
		this.quantity = quantity;
		this.notes = notes;
	}
}
