package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/**
 * Weapon attack defined by the user. Maps {@code attacks}; created and deleted only through its
 * character, which replaces the whole list on every update (so ids change, as for inventory).
 */
@Entity
@Table(name = "attacks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA, not meant for application code
public class AttackEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Getter(AccessLevel.NONE)
	@Setter(AccessLevel.PACKAGE) // set by CharacterEntity.replaceAttacks
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "character_id", nullable = false, updatable = false)
	private CharacterEntity character;

	/** Order sent by the client; set by CharacterEntity.replaceAttacks. */
	@Setter(AccessLevel.PACKAGE)
	@Column(nullable = false)
	private int position;

	@Column(nullable = false)
	private String name;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AttackKind kind;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AbilityKey ability;

	@Column(nullable = false)
	private boolean proficient;

	@Column(name = "damage_dice_count", nullable = false)
	private int damageDiceCount;

	@Enumerated(EnumType.STRING)
	@Column(name = "damage_die", nullable = false)
	private Die damageDie;

	@Enumerated(EnumType.STRING)
	@Column(name = "versatile_die")
	private Die versatileDie;

	@Enumerated(EnumType.STRING)
	@Column(name = "damage_type", nullable = false)
	private DamageType damageType;

	@Column(name = "magic_bonus", nullable = false)
	private int magicBonus;

	/**
	 * SUBSELECT: the first access loads the properties of all the attacks of the character in one
	 * query ("where attack_id in (select id from attacks where …)"), instead of one query per
	 * attack (the N+1 problem).
	 */
	@Getter(AccessLevel.NONE)
	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "attack_properties", joinColumns = @JoinColumn(name = "attack_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "property", nullable = false)
	private Set<WeaponProperty> properties = new HashSet<>();

	@Column(name = "normal_range")
	private Integer normalRange;

	@Column(name = "long_range")
	private Integer longRange;

	@Column(name = "srd_weapon")
	private String srdWeapon;

	private String notes;

	/** A builder because the attack has 13 fields: positional arguments would be easy to swap. */
	@Builder
	private AttackEntity(String name, AttackKind kind, AbilityKey ability, boolean proficient, int damageDiceCount,
			Die damageDie, Die versatileDie, DamageType damageType, int magicBonus,
			Collection<WeaponProperty> properties, Integer normalRange, Integer longRange, String srdWeapon,
			String notes) {
		this.name = name;
		this.kind = kind;
		this.ability = ability;
		this.proficient = proficient;
		this.damageDiceCount = damageDiceCount;
		this.damageDie = damageDie;
		this.versatileDie = versatileDie;
		this.damageType = damageType;
		this.magicBonus = magicBonus;
		if (properties != null) {
			this.properties.addAll(properties);
		}
		this.normalRange = normalRange;
		this.longRange = longRange;
		this.srdWeapon = srdWeapon;
		this.notes = notes;
	}

	/** In enum order, so the response does not depend on the order of the hash set. */
	public Set<WeaponProperty> getProperties() {
		return properties.isEmpty()
				? Collections.emptySet()
				: Collections.unmodifiableSet(EnumSet.copyOf(properties));
	}
}
