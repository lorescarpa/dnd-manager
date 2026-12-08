package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import it.lorenzoscarpa.dnd.character.Subclass;
import java.util.Collection;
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

	List<SrdSpellEntity> findByKeyIn(Collection<String> keys);

	/**
	 * Spells given by the subclass. "SubclassGrantsSubclass" walks into the collection (a join);
	 * Distinct because a Land spell can be given by more than one terrain.
	 */
	List<SrdSpellEntity> findDistinctBySubclassGrantsSubclass(Subclass subclass);
}
