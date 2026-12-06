package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.Repository;

/**
 * Read-only: extends Repository, not JpaRepository, so it has only the methods declared here (no
 * save or delete). Spring Data writes the queries from the method names: "ClassesContaining"
 * becomes "where :characterClass member of s.classes".
 */
public interface SrdSpellRepository extends Repository<SrdSpellEntity, String> {

	Optional<SrdSpellEntity> findById(String key);

	List<SrdSpellEntity> findAllByOrderByLevelAscNameAsc();

	List<SrdSpellEntity> findByLevelOrderByNameAsc(int level);

	List<SrdSpellEntity> findByClassesContainingOrderByLevelAscNameAsc(CharacterClass characterClass);

	List<SrdSpellEntity> findByClassesContainingAndLevelOrderByNameAsc(CharacterClass characterClass, int level);
}
