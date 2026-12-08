package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * One row of the class table: spells of a class at a level (table {@code srd_class_spellcasting}).
 * Read-only as {@link SrdSpellEntity}. The warlock pact slots are in the column of their level.
 */
@Entity
@Immutable
@Table(name = "srd_class_spellcasting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SrdClassSpellcastingEntity {

	/**
	 * Composite primary key: @EmbeddedId maps its fields to the key columns. A record works as the
	 * key because it is immutable and has equals and hashCode, which Hibernate needs.
	 */
	@EmbeddedId
	private Key id;

	/** Null for the classes without cantrips. */
	@Column(name = "cantrips_known")
	private Integer cantripsKnown;

	/** Null for the classes that prepare their spells. */
	@Column(name = "spells_known")
	private Integer spellsKnown;

	@Column(name = "slots_level_1")
	private int slotsLevel1;

	@Column(name = "slots_level_2")
	private int slotsLevel2;

	@Column(name = "slots_level_3")
	private int slotsLevel3;

	@Column(name = "slots_level_4")
	private int slotsLevel4;

	@Column(name = "slots_level_5")
	private int slotsLevel5;

	@Column(name = "slots_level_6")
	private int slotsLevel6;

	@Column(name = "slots_level_7")
	private int slotsLevel7;

	@Column(name = "slots_level_8")
	private int slotsLevel8;

	@Column(name = "slots_level_9")
	private int slotsLevel9;

	/** Slots of levels 1 to 9, in order. */
	public List<Integer> slots() {
		return List.of(slotsLevel1, slotsLevel2, slotsLevel3, slotsLevel4, slotsLevel5, slotsLevel6, slotsLevel7,
				slotsLevel8, slotsLevel9);
	}

	@Embeddable
	public record Key(
			@Enumerated(EnumType.STRING) @Column(name = "character_class") CharacterClass characterClass,
			int level) {
	}
}
