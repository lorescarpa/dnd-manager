package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.DraconicAncestry;
import java.util.Optional;
import org.springframework.data.repository.Repository;

/** Read-only, as {@link SrdSpellRepository}. */
public interface SrdDraconicAncestryRepository extends Repository<SrdDraconicAncestryEntity, DraconicAncestry> {

	Optional<SrdDraconicAncestryEntity> findById(DraconicAncestry ancestry);
}
