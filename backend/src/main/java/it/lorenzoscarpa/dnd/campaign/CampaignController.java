package it.lorenzoscarpa.dnd.campaign;

import it.lorenzoscarpa.dnd.api.CampaignsApi;
import it.lorenzoscarpa.dnd.api.model.Campaign;
import it.lorenzoscarpa.dnd.api.model.CampaignRequest;
import it.lorenzoscarpa.dnd.api.model.InviteCodeResponse;
import it.lorenzoscarpa.dnd.api.model.JoinCampaignRequest;
import it.lorenzoscarpa.dnd.common.security.CurrentUser;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP only: routes and @Valid come from the generated interface, rules and permissions are in
 * the service. The user id (and so the DM) always comes from the token.
 */
@RestController
public class CampaignController implements CampaignsApi {

	private final CampaignService campaignService;
	private final CurrentUser currentUser;

	CampaignController(CampaignService campaignService, CurrentUser currentUser) {
		this.campaignService = campaignService;
		this.currentUser = currentUser;
	}

	@Override
	public ResponseEntity<List<it.lorenzoscarpa.dnd.api.model.CampaignSummary>> listMyCampaigns() {
		return ResponseEntity.ok(campaignService.listFor(currentUser.id()));
	}

	@Override
	public ResponseEntity<Campaign> createCampaign(CampaignRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(campaignService.create(request, currentUser.id()));
	}

	@Override
	public ResponseEntity<Campaign> getCampaign(UUID id) {
		return ResponseEntity.ok(campaignService.get(id, currentUser.id()));
	}

	@Override
	public ResponseEntity<Campaign> updateCampaign(UUID id, CampaignRequest request) {
		return ResponseEntity.ok(campaignService.update(id, request, currentUser.id()));
	}

	@Override
	public ResponseEntity<Void> deleteCampaign(UUID id) {
		campaignService.delete(id, currentUser.id());
		return ResponseEntity.noContent().build();
	}

	@Override
	public ResponseEntity<InviteCodeResponse> regenerateInviteCode(UUID id) {
		return ResponseEntity.ok(campaignService.regenerateInviteCode(id, currentUser.id()));
	}

	@Override
	public ResponseEntity<Campaign> joinCampaign(JoinCampaignRequest request) {
		return ResponseEntity.ok(campaignService.join(request, currentUser.id()));
	}

	@Override
	public ResponseEntity<Void> removeCharacterFromCampaign(UUID id, UUID characterId) {
		campaignService.removeCharacter(id, characterId, currentUser.id());
		return ResponseEntity.noContent().build();
	}
}
