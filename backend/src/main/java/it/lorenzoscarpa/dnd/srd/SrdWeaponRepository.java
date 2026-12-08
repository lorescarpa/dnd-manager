package it.lorenzoscarpa.dnd.srd;

import java.util.Collection;
import java.util.List;
import org.springframework.data.repository.Repository;

/** Read-only, as {@link SrdSpellRepository}. */
public interface SrdWeaponRepository extends Repository<SrdWeaponEntity, String> {

	List<SrdWeaponEntity> findAllByOrderByNameAsc();

	List<SrdWeaponEntity> findByKeyIn(Collection<String> keys);
}
