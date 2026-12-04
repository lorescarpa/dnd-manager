package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.CharactersApi;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.common.security.CurrentUser;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP only: routes and @Valid come from the generated interface, rules and permissions are in
 * the service. The user id always comes from the token.
 */
@RestController
public class CharacterController implements CharactersApi {

	private final CharacterService characterService;
	private final CurrentUser currentUser;

	CharacterController(CharacterService characterService, CurrentUser currentUser) {
		this.characterService = characterService;
		this.currentUser = currentUser;
	}

	@Override
	public ResponseEntity<List<it.lorenzoscarpa.dnd.api.model.CharacterSummary>> listMyCharacters() {
		return ResponseEntity.ok(characterService.listOwnedBy(currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> createCharacter(CharacterCreateRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(characterService.create(request, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> getCharacter(UUID id) {
		return ResponseEntity.ok(characterService.get(id, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> updateCharacter(UUID id, CharacterUpdateRequest request) {
		return ResponseEntity.ok(characterService.update(id, request, currentUser.id()));
	}

	@Override
	public ResponseEntity<Void> deleteCharacter(UUID id) {
		characterService.delete(id, currentUser.id());
		return ResponseEntity.noContent().build();
	}
}
