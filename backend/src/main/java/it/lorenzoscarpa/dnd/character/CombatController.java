package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.CombatApi;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DamageRequest;
import it.lorenzoscarpa.dnd.api.model.DamageResult;
import it.lorenzoscarpa.dnd.api.model.DeathSaveRequest;
import it.lorenzoscarpa.dnd.api.model.ExhaustionRequest;
import it.lorenzoscarpa.dnd.api.model.FeatureUseRequest;
import it.lorenzoscarpa.dnd.api.model.FeatureUseResult;
import it.lorenzoscarpa.dnd.api.model.HealingRequest;
import it.lorenzoscarpa.dnd.api.model.LongRestRequest;
import it.lorenzoscarpa.dnd.api.model.ShortRestRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastRequest;
import it.lorenzoscarpa.dnd.api.model.SpellCastResult;
import it.lorenzoscarpa.dnd.api.model.TemporaryHpRequest;
import it.lorenzoscarpa.dnd.api.model.UsesSpentRequest;
import it.lorenzoscarpa.dnd.common.security.CurrentUser;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * HTTP only, as {@link CharacterController}: rules and permissions are in {@link CombatService}.
 *
 * <p>The generated interface has no default methods, so every operation of the Combat tag must be
 * here.
 */
@RestController
public class CombatController implements CombatApi {

	private final CombatService combatService;
	private final CurrentUser currentUser;

	CombatController(CombatService combatService, CurrentUser currentUser) {
		this.combatService = combatService;
		this.currentUser = currentUser;
	}

	@Override
	public ResponseEntity<DamageResult> takeDamage(UUID id, DamageRequest request) {
		return ResponseEntity.ok(combatService.takeDamage(id, request, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> heal(UUID id, HealingRequest request) {
		return ResponseEntity.ok(combatService.heal(id, request.getAmount(), currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> setTemporaryHp(UUID id, TemporaryHpRequest request) {
		return ResponseEntity.ok(combatService.setTemporaryHp(id, request.getAmount(), currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> rollDeathSave(UUID id, DeathSaveRequest request) {
		return ResponseEntity.ok(combatService.rollDeathSave(id, request.getRoll(), currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> stabilize(UUID id) {
		return ResponseEntity.ok(combatService.stabilize(id, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> revive(UUID id) {
		return ResponseEntity.ok(combatService.revive(id, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> setExhaustion(UUID id, ExhaustionRequest request) {
		return ResponseEntity.ok(combatService.setExhaustion(id, request.getLevel(), currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> addCondition(UUID id, it.lorenzoscarpa.dnd.api.model.Condition condition) {
		return ResponseEntity.ok(combatService.addCondition(id, toDomain(condition), currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> removeCondition(UUID id,
			it.lorenzoscarpa.dnd.api.model.Condition condition) {
		return ResponseEntity.ok(combatService.removeCondition(id, toDomain(condition), currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> endConcentration(UUID id) {
		return ResponseEntity.ok(combatService.endConcentration(id, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> setCustomFeatureUsesSpent(UUID id, UUID featureId,
			UsesSpentRequest request) {
		return ResponseEntity.ok(
				combatService.setCustomFeatureUsesSpent(id, featureId, request.getUsesSpent(), currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> shortRest(UUID id, ShortRestRequest request) {
		return ResponseEntity.ok(combatService.shortRest(id, request, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> longRest(UUID id, LongRestRequest request) {
		// The body is optional: without it the rest has no choices.
		return ResponseEntity.ok(request == null
				? combatService.longRest(id, currentUser.id())
				: combatService.longRest(id, request, currentUser.id()));
	}

	@Override
	public ResponseEntity<SpellCastResult> castSpell(UUID id, SpellCastRequest request) {
		return ResponseEntity.ok(combatService.castSpell(id, request, currentUser.id()));
	}

	@Override
	public ResponseEntity<FeatureUseResult> useFeature(UUID id, FeatureUseRequest request) {
		throw notImplementedYet();
	}

	@Override
	public ResponseEntity<CharacterSheet> endActiveEffect(UUID id, String effect) {
		return ResponseEntity.ok(combatService.endActiveEffect(id, effect, currentUser.id()));
	}

	@Override
	public ResponseEntity<CharacterSheet> setResourceUsesSpent(UUID id, String resource, UsesSpentRequest request) {
		return ResponseEntity.ok(
				combatService.setResourceUsesSpent(id, resource, request.getUsesSpent(), currentUser.id()));
	}

	/** Use of the automated features (docs/api.yaml), implemented in a later step. */
	private static ResponseStatusException notImplementedYet() {
		return new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Not implemented yet");
	}

	/** Same constant names (checked by DomainEnumsTest). */
	private static Condition toDomain(it.lorenzoscarpa.dnd.api.model.Condition condition) {
		return Condition.valueOf(condition.name());
	}
}
