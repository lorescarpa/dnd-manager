package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.api.model.Feature;
import it.lorenzoscarpa.dnd.api.model.Spell;
import it.lorenzoscarpa.dnd.api.model.SpellSummary;
import it.lorenzoscarpa.dnd.api.model.Weapon;
import it.lorenzoscarpa.dnd.character.CharacterClass;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SRD catalog, readable by every authenticated user. readOnly transactions: the mapping reads the
 * lazy collections, so it must happen while the session is open, as in the other services.
 */
@Service
public class SrdService {

	private final SrdSpellRepository spellRepository;
	private final SrdWeaponRepository weaponRepository;
	private final SrdFeatureRepository featureRepository;

	SrdService(SrdSpellRepository spellRepository, SrdWeaponRepository weaponRepository,
			SrdFeatureRepository featureRepository) {
		this.spellRepository = spellRepository;
		this.weaponRepository = weaponRepository;
		this.featureRepository = featureRepository;
	}

	/** Both filters optional; sorted by level and name. */
	@Transactional(readOnly = true)
	public List<SpellSummary> listSpells(CharacterClass characterClass, Integer level) {
		List<SrdSpellEntity> spells;
		if (characterClass != null && level != null) {
			spells = spellRepository.findByClassesContainingAndLevelOrderByNameAsc(characterClass, level);
		} else if (characterClass != null) {
			spells = spellRepository.findByClassesContainingOrderByLevelAscNameAsc(characterClass);
		} else if (level != null) {
			spells = spellRepository.findByLevelOrderByNameAsc(level);
		} else {
			spells = spellRepository.findAllByOrderByLevelAscNameAsc();
		}
		return spells.stream().map(SrdMapper::toSummary).toList();
	}

	@Transactional(readOnly = true)
	public Spell getSpell(String key) {
		return spellRepository.findById(key).map(SrdMapper::toSpell)
				.orElseThrow(() -> new SrdNotFoundException("Spell"));
	}

	@Transactional(readOnly = true)
	public List<Weapon> listWeapons() {
		return weaponRepository.findAllByOrderByNameAsc().stream().map(SrdMapper::toWeapon).toList();
	}

	@Transactional(readOnly = true)
	public List<Feature> listFeatures(CharacterClass characterClass) {
		return featureRepository.findByCharacterClassAndParentKeyIsNullOrderByLevelAscNameAsc(characterClass).stream()
				.map(SrdMapper::toFeature)
				.toList();
	}
}
