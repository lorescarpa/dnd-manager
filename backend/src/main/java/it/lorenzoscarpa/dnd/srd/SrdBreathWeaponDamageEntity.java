package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.Die;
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

/** Breath weapon dice from a character level (table {@code srd_breath_weapon_damage}); read-only. */
@Entity
@Immutable
@Table(name = "srd_breath_weapon_damage")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SrdBreathWeaponDamageEntity {

	@Id
	@Column(name = "min_level")
	private int minLevel;

	@Column(name = "dice_count")
	private int diceCount;

	@Enumerated(EnumType.STRING)
	private Die die;
}
