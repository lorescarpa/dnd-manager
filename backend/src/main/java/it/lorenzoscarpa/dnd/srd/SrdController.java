package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.api.SrdApi;
import it.lorenzoscarpa.dnd.api.model.Feature;
import it.lorenzoscarpa.dnd.api.model.Spell;
import it.lorenzoscarpa.dnd.api.model.SpellSummary;
import it.lorenzoscarpa.dnd.api.model.Weapon;
import it.lorenzoscarpa.dnd.character.CharacterClass;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP only. Any authenticated user may read the catalog, so the user id is not needed; the
 * security configuration still requires a token for every path.
 */
@RestController
public class SrdController implements SrdApi {

	private final SrdService srdService;

	SrdController(SrdService srdService) {
		this.srdService = srdService;
	}

	@Override
	public ResponseEntity<List<SpellSummary>> listSpells(it.lorenzoscarpa.dnd.api.model.CharacterClass characterClass,
			Integer level) {
		return ResponseEntity.ok(srdService.listSpells(toDomain(characterClass), level));
	}

	@Override
	public ResponseEntity<Spell> getSpell(String key) {
		return ResponseEntity.ok(srdService.getSpell(key));
	}

	@Override
	public ResponseEntity<List<Weapon>> listWeapons() {
		return ResponseEntity.ok(srdService.listWeapons());
	}

	@Override
	public ResponseEntity<List<Feature>> listFeatures(it.lorenzoscarpa.dnd.api.model.CharacterClass characterClass) {
		return ResponseEntity.ok(srdService.listFeatures(toDomain(characterClass)));
	}

	/** Same constant names (checked by DomainEnumsTest); null when the filter is absent. */
	private static CharacterClass toDomain(it.lorenzoscarpa.dnd.api.model.CharacterClass characterClass) {
		return characterClass == null ? null : CharacterClass.valueOf(characterClass.name());
	}
}
