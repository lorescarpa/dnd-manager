package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.AbilityKey;
import it.lorenzoscarpa.dnd.character.AttackKind;
import it.lorenzoscarpa.dnd.character.CharacterClass;
import it.lorenzoscarpa.dnd.character.DamageType;
import it.lorenzoscarpa.dnd.character.Die;
import it.lorenzoscarpa.dnd.character.Subclass;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Immutable;

/**
 * SRD spell (table {@code srd_spells}, filled by V4__srd_data.sql).
 *
 * <p>@Immutable: Hibernate never writes it back (no dirty checking, no UPDATE), because the catalog
 * changes only through a new migration. No setters and a protected constructor for the same reason.
 */
@Entity
@Immutable
@Table(name = "srd_spells")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SrdSpellEntity {

	@Id
	private String key;

	private String name;

	/** 0 = cantrip. */
	private int level;

	private String school;

	@Column(name = "casting_time")
	private String castingTime;

	@Column(name = "spell_range")
	private String range;

	@Column(name = "component_verbal")
	private boolean verbal;

	@Column(name = "component_somatic")
	private boolean somatic;

	@Column(name = "component_material")
	private boolean material;

	@Column(name = "material")
	private String materialDescription;

	private String duration;

	private boolean ritual;

	private boolean concentration;

	private String description;

	@Column(name = "higher_level")
	private String higherLevel;

	@Enumerated(EnumType.STRING)
	@Column(name = "attack_kind")
	private AttackKind attackKind;

	@Enumerated(EnumType.STRING)
	@Column(name = "save_ability")
	private AbilityKey saveAbility;

	/** SUBSELECT: listing all spells loads the classes of all of them with one more query, not 319. */
	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_spell_classes", joinColumns = @JoinColumn(name = "spell_key"))
	@Enumerated(EnumType.STRING)
	@Column(name = "character_class")
	private Set<CharacterClass> classes = new HashSet<>();

	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_spell_subclasses", joinColumns = @JoinColumn(name = "spell_key"))
	@Enumerated(EnumType.STRING)
	@Column(name = "subclass")
	private Set<Subclass> subclasses = new HashSet<>();

	/**
	 * Subclasses that give the spell (domain, oath and circle spells, the Fiend expanded list), with
	 * their prerequisites: a Land spell can appear once for each terrain.
	 */
	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_subclass_spells", joinColumns = @JoinColumn(name = "spell_key"))
	private List<SubclassGrant> subclassGrants = new ArrayList<>();

	/** Damage and healing dice by level; read only when a spell is cast (lazy, as every collection). */
	@ElementCollection
	@CollectionTable(name = "srd_spell_dice", joinColumns = @JoinColumn(name = "spell_key"))
	private List<Dice> dice = new ArrayList<>();

	@Embeddable
	@Getter
	@NoArgsConstructor(access = AccessLevel.PROTECTED)
	public static class Dice {

		@Enumerated(EnumType.STRING)
		private CatalogSpellDice.Effect effect;

		private int position;

		@Enumerated(EnumType.STRING)
		@Column(name = "damage_type")
		private DamageType damageType;

		@Enumerated(EnumType.STRING)
		private CatalogSpellDice.Scaling scaling;

		private int level;

		@Column(name = "dice_count")
		private int diceCount;

		@Enumerated(EnumType.STRING)
		private Die die;

		private int bonus;

		@Column(name = "adds_modifier")
		private boolean addsModifier;
	}

	@Embeddable
	@Getter
	@NoArgsConstructor(access = AccessLevel.PROTECTED)
	public static class SubclassGrant {

		@Enumerated(EnumType.STRING)
		private Subclass subclass;

		@Column(name = "min_level")
		private int minLevel;

		/** The feature choice that gives the spell (a Land terrain); null if none is needed. */
		@Column(name = "required_feature")
		private String requiredFeature;
	}
}
