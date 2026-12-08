package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.AbilityKey;
import it.lorenzoscarpa.dnd.character.DamageType;
import it.lorenzoscarpa.dnd.character.DraconicAncestry;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/** Breath weapon of a draconic ancestry (table {@code srd_draconic_ancestries}); read-only. */
@Entity
@Immutable
@Table(name = "srd_draconic_ancestries")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SrdDraconicAncestryEntity {

	@Id
	@Enumerated(EnumType.STRING)
	private DraconicAncestry ancestry;

	@Enumerated(EnumType.STRING)
	@Column(name = "damage_type")
	private DamageType damageType;

	@Enumerated(EnumType.STRING)
	@Column(name = "area_shape")
	private AreaShape areaShape;

	/** Feet: length of the cone or of the line (5 ft wide). */
	@Column(name = "area_size")
	private int areaSize;

	@Enumerated(EnumType.STRING)
	@Column(name = "save_ability")
	private AbilityKey saveAbility;
}
