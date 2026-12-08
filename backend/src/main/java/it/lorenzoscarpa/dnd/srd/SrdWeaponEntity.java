package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.AttackKind;
import it.lorenzoscarpa.dnd.character.DamageType;
import it.lorenzoscarpa.dnd.character.Die;
import it.lorenzoscarpa.dnd.character.WeaponProperty;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Immutable;

/** SRD weapon (table {@code srd_weapons}); read-only as {@link SrdSpellEntity}. */
@Entity
@Immutable
@Table(name = "srd_weapons")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SrdWeaponEntity {

	public enum Category {
		SIMPLE, MARTIAL
	}

	@Id
	private String key;

	private String name;

	@Enumerated(EnumType.STRING)
	private Category category;

	@Enumerated(EnumType.STRING)
	private AttackKind kind;

	@Column(name = "damage_dice_count")
	private int damageDiceCount;

	@Enumerated(EnumType.STRING)
	@Column(name = "damage_die")
	private Die damageDie;

	@Enumerated(EnumType.STRING)
	@Column(name = "versatile_die")
	private Die versatileDie;

	@Enumerated(EnumType.STRING)
	@Column(name = "damage_type")
	private DamageType damageType;

	/** Only for ranged and thrown weapons. */
	@Column(name = "normal_range")
	private Integer normalRange;

	@Column(name = "long_range")
	private Integer longRange;

	/** Monk weapon (Martial Arts): the "monk" property of the dataset, not an SRD property. */
	private boolean monk;

	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_weapon_properties", joinColumns = @JoinColumn(name = "weapon_key"))
	@Enumerated(EnumType.STRING)
	@Column(name = "property")
	private Set<WeaponProperty> properties = new HashSet<>();
}
