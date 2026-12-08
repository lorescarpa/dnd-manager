package it.lorenzoscarpa.dnd.srd;

import java.util.Optional;
import org.springframework.data.repository.Repository;

/** Read-only, as {@link SrdSpellRepository}. */
public interface SrdClassSpellcastingRepository
		extends Repository<SrdClassSpellcastingEntity, SrdClassSpellcastingEntity.Key> {

	Optional<SrdClassSpellcastingEntity> findById(SrdClassSpellcastingEntity.Key key);
}
