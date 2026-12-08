package it.lorenzoscarpa.dnd.srd;

import java.util.List;
import org.springframework.data.repository.Repository;

/** Read-only, as {@link SrdSpellRepository}. */
public interface SrdTraitRepository extends Repository<SrdTraitEntity, String> {

	/** Every trait: few rows, filtered in the catalog. */
	List<SrdTraitEntity> findAllByOrderByKeyAsc();
}
