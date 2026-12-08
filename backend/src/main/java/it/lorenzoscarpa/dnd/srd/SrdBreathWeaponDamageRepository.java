package it.lorenzoscarpa.dnd.srd;

import java.util.Optional;
import org.springframework.data.repository.Repository;

/** Read-only, as {@link SrdSpellRepository}. */
public interface SrdBreathWeaponDamageRepository extends Repository<SrdBreathWeaponDamageEntity, Integer> {

	/** The row of the highest level not above the given one. */
	Optional<SrdBreathWeaponDamageEntity> findFirstByMinLevelLessThanEqualOrderByMinLevelDesc(int level);
}
