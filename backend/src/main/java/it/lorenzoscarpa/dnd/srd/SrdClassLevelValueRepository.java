package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import java.util.List;
import org.springframework.data.repository.Repository;

/** Read-only, as {@link SrdSpellRepository}. */
public interface SrdClassLevelValueRepository extends Repository<SrdClassLevelValueEntity, Integer> {

	/** The rows of the class and of all its subclasses up to the level, from the lowest level. */
	List<SrdClassLevelValueEntity> findByCharacterClassAndLevelLessThanEqualOrderByLevelAsc(
			CharacterClass characterClass, int level);
}
