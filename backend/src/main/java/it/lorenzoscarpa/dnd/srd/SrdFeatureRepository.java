package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import java.util.List;
import org.springframework.data.repository.Repository;

/** Read-only, as {@link SrdSpellRepository}. */
public interface SrdFeatureRepository extends Repository<SrdFeatureEntity, String> {

	/** Features of the class and of its SRD subclass; options (features with a parent) excluded. */
	List<SrdFeatureEntity> findByCharacterClassAndParentKeyIsNullOrderByLevelAscNameAsc(CharacterClass characterClass);

	/** Every feature of the class and of its subclass, options included. */
	List<SrdFeatureEntity> findByCharacterClass(CharacterClass characterClass);
}
