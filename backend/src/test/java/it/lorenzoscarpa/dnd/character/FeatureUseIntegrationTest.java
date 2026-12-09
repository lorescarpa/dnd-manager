package it.lorenzoscarpa.dnd.character;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.campaign.CampaignEntity;
import it.lorenzoscarpa.dnd.campaign.CampaignRepository;
import it.lorenzoscarpa.dnd.campaign.InviteCodeGenerator;
import it.lorenzoscarpa.dnd.common.security.TokenService;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.Random;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Feature uses end to end: real tokens, JSON, services and PostgreSQL. Covers the row "Azioni di
 * combattimento e riposi" of the permission table in docs/domain.md for POST /feature-uses (the
 * other actions are in CombatIntegrationTest and SpellCastIntegrationTest). Nothing is rolled back,
 * so every test uses new users.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class FeatureUseIntegrationTest {

	/** Second Wind: 1d10 + the fighter level, the roll is sent. */
	private static final String SECOND_WIND = "{ \"feature\": \"second-wind\", \"roll\": 5 }";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private CampaignRepository campaignRepository;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private JdbcTemplate jdbc;

	private UUID owner;
	private String id;

	@BeforeEach
	void createFighter() throws Exception {
		owner = newUser();
		id = create(owner);
	}

	@Test
	void onlyTheOwnerCanUseFeatures() throws Exception {
		UUID dm = newUser();
		UUID player = newUser();
		UUID other = newUser();
		UUID campaign = newCampaign(dm);
		joinCampaign(id, campaign);
		joinCampaign(create(player), campaign);

		// DM and other players of the campaign can read the character, so they get 403.
		perform(use(SECOND_WIND), dm).andExpect(status().isForbidden());
		perform(use(SECOND_WIND), player).andExpect(status().isForbidden());
		// Everyone else cannot even see it.
		perform(use(SECOND_WIND), other).andExpect(status().isNotFound());
		perform(get("/characters/{id}", id), owner)
				.andExpect(jsonPath("$.version").value(0))
				.andExpect(jsonPath("$.currentHp").value(10));

		perform(use(SECOND_WIND), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.character.id").value(id));
		perform(get("/characters/{id}", id), owner)
				.andExpect(jsonPath("$.version").value(1))
				.andExpect(jsonPath("$.currentHp").value(17));
	}

	@Test
	void unauthenticatedReturns401() throws Exception {
		mockMvc.perform(use(SECOND_WIND)).andExpect(status().isUnauthorized());
	}

	/** 2nd level fighter: 5 + 2 hit points. */
	@Test
	void useReturnsTheEffectWithEveryRequiredField() throws Exception {
		perform(use(SECOND_WIND), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.effect", hasKey("damage")))
				.andExpect(jsonPath("$.effect.damage").value(nullValue()))
				.andExpect(jsonPath("$.effect", hasKey("saveAbility")))
				.andExpect(jsonPath("$.effect", hasKey("saveDc")))
				.andExpect(jsonPath("$.effect.hpHealed").value(7))
				.andExpect(jsonPath("$.character.currentHp").value(17))
				.andExpect(jsonPath("$.character.resources[?(@.key == 'SECOND_WIND')].used").value(1));
	}

	@Test
	void fieldErrorsReturn400SortedByField() throws Exception {
		perform(use("{ \"feature\": \"second-wind\", \"amount\": 3 }"), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("amount"))
				.andExpect(jsonPath("$.errors[1].field").value("roll"));
	}

	@Test
	void aFeatureTheCharacterDoesNotHaveReturns404() throws Exception {
		perform(use("{ \"feature\": \"rage\" }"), owner)
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void ruleViolationReturns422() throws Exception {
		perform(use(SECOND_WIND), owner).andExpect(status().isOk());

		perform(use(SECOND_WIND), owner)
				.andExpect(status().isUnprocessableContent())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.detail").value("No SECOND_WIND left: 1 of 1 used"));
	}

	/**
	 * The dragon ancestor keys of the SRD dataset have three dashes: the request accepts them, and
	 * Elemental Affinity (6th level) uses the ancestor's damage type.
	 */
	@Test
	void aDraconicSorcererChoosesTheAncestorAndUsesElementalAffinity() throws Exception {
		String response = perform(json(post("/characters"), """
				{
				  "name": "Kael", "race": "HUMAN", "characterClass": "SORCERER", "subclass": "DRACONIC",
				  "level": 6, "alignment": "NEUTRAL",
				  "abilityScores": { "STR": 8, "DEX": 14, "CON": 14, "INT": 10, "WIS": 12, "CHA": 16 },
				  "armorClass": 15, "maxHp": 44,
				  "featureChoices": [{ "feature": "dragon-ancestor", "option": "dragon-ancestor-red---fire-damage" }],
				  "spells": [{ "spell": "fireball" }]
				}
				"""), owner)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.featureChoices[0].option").value("dragon-ancestor-red---fire-damage"))
				.andReturn().getResponse().getContentAsString();
		String sorcerer = JsonPath.read(response, "$.id");

		// CHA 16 (+3) on the fire damage of the spell
		perform(json(post("/characters/{id}/spell-casts", sorcerer),
				"{ \"spell\": \"fireball\", \"method\": \"SLOT\", \"slotLevel\": 3 }"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.effect.damage[0].roll.bonus").value(3))
				.andExpect(jsonPath("$.effect.damage[0].damageType").value("FIRE"));

		perform(json(post("/characters/{id}/feature-uses", sorcerer), "{ \"feature\": \"elemental-affinity\" }"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.character.activeEffects[0]").value("ELEMENTAL_AFFINITY"))
				.andExpect(jsonPath("$.character.defenses.resistances", hasItem("FIRE")))
				.andExpect(jsonPath("$.character.resources[?(@.key == 'SORCERY_POINTS')].used").value(1));
	}

	// ---------- helpers ----------

	private MockHttpServletRequestBuilder use(String body) {
		return json(post("/characters/{id}/feature-uses", id), body);
	}

	/** 2nd level human fighter at 10 of 20 HP: Second Wind and Action Surge. */
	private String create(UUID user) throws Exception {
		String response = perform(json(post("/characters"), """
				{
				  "name": "Mira", "race": "HUMAN", "characterClass": "FIGHTER", "alignment": "NEUTRAL",
				  "abilityScores": { "STR": 16, "DEX": 12, "CON": 14, "INT": 10, "WIS": 10, "CHA": 8 },
				  "armorClass": 16, "maxHp": 20, "currentHp": 10, "level": 2
				}
				"""), user)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(response, "$.id");
	}

	private ResultActions perform(MockHttpServletRequestBuilder request, UUID user) throws Exception {
		return mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenService.issue(user)));
	}

	private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private UUID newUser() {
		return userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	private UUID newCampaign(UUID dmId) {
		CampaignEntity campaign = new CampaignEntity(dmId, new InviteCodeGenerator(new Random()).next());
		campaign.setTitle("Campaign");
		return campaignRepository.save(campaign).getId();
	}

	private void joinCampaign(String characterId, UUID campaignId) {
		jdbc.update("update characters set campaign_id = ? where id = ?", campaignId, UUID.fromString(characterId));
	}
}
