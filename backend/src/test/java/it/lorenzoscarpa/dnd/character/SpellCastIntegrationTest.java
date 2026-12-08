package it.lorenzoscarpa.dnd.character;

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
 * Spell casts end to end: real tokens, JSON, services and PostgreSQL. Covers the row "Azioni di
 * combattimento e riposi" of the permission table in docs/domain.md for POST /spell-casts (the
 * other actions are in CombatIntegrationTest). Nothing is rolled back, so every test uses new users.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SpellCastIntegrationTest {

	private static final String MAGIC_MISSILE = "{ \"spell\": \"magic-missile\", \"method\": \"SLOT\", \"slotLevel\": 1 }";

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
	void createWizard() throws Exception {
		owner = newUser();
		id = create(owner);
	}

	@Test
	void onlyTheOwnerCanCastSpells() throws Exception {
		UUID dm = newUser();
		UUID player = newUser();
		UUID other = newUser();
		UUID campaign = newCampaign(dm);
		joinCampaign(id, campaign);
		joinCampaign(create(player), campaign);

		// DM and other players of the campaign can read the character, so they get 403.
		perform(cast(MAGIC_MISSILE), dm).andExpect(status().isForbidden());
		perform(cast(MAGIC_MISSILE), player).andExpect(status().isForbidden());
		// Everyone else cannot even see it.
		perform(cast(MAGIC_MISSILE), other).andExpect(status().isNotFound());
		perform(get("/characters/{id}", id), owner).andExpect(jsonPath("$.spellSlots[0].used").value(0));

		perform(cast(MAGIC_MISSILE), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.character.id").value(id));
		perform(get("/characters/{id}", id), owner)
				.andExpect(jsonPath("$.version").value(1))
				.andExpect(jsonPath("$.spellSlots[0].used").value(1));
	}

	/** Wizard level 1: Magic Missile is 3 darts of 1d4 + 1, so 3d4 + 3 (the modifier is not added). */
	@Test
	void castReturnsTheEffectWithEveryRequiredField() throws Exception {
		perform(cast(MAGIC_MISSILE), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.effect.castLevel").value(1))
				.andExpect(jsonPath("$.effect", hasKey("attack")))
				.andExpect(jsonPath("$.effect.attack").value(nullValue()))
				.andExpect(jsonPath("$.effect", hasKey("attackBonus")))
				.andExpect(jsonPath("$.effect", hasKey("saveAbility")))
				.andExpect(jsonPath("$.effect", hasKey("saveDc")))
				.andExpect(jsonPath("$.effect.damage[0].roll.count").value(3))
				.andExpect(jsonPath("$.effect.damage[0].roll.die").value("D4"))
				.andExpect(jsonPath("$.effect.damage[0].roll.bonus").value(3))
				.andExpect(jsonPath("$.effect.damage[0].damageType").value("FORCE"))
				.andExpect(jsonPath("$.effect", hasKey("healing")))
				.andExpect(jsonPath("$.effect.healing").value(nullValue()))
				.andExpect(jsonPath("$.character.spellSlots[0].level").value(1))
				.andExpect(jsonPath("$.character.spellSlots[0].max").value(2))
				.andExpect(jsonPath("$.character.spellSlots[0].used").value(1));
	}

	@Test
	void concentrationGoesThroughJson() throws Exception {
		perform(cast("{ \"spell\": \"detect-magic\", \"method\": \"RITUAL\" }"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.character.concentration.spell").value("detect-magic"))
				.andExpect(jsonPath("$.character.concentration.name").value("Detect Magic"));

		perform(json(post("/characters/{id}/damage", id), "{ \"amount\": 3, \"damageType\": \"FIRE\" }"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.concentrationCheckDc").value(10));
	}

	@Test
	void ruleViolationReturns422() throws Exception {
		perform(cast(MAGIC_MISSILE), owner).andExpect(status().isOk());
		perform(cast(MAGIC_MISSILE), owner).andExpect(status().isOk());

		perform(cast(MAGIC_MISSILE), owner)
				.andExpect(status().isUnprocessableContent())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.detail").value("No level 1 spell slots left: 2 of 2 used"));
	}

	@Test
	void requestErrorsReturn400OnTheirFields() throws Exception {
		perform(cast("{ \"spell\": \"hellfire\", \"method\": \"CANTRIP\", \"slotLevel\": 1 }"), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("slotLevel"))
				.andExpect(jsonPath("$.errors[1].field").value("spell"));
	}

	// ---------- helpers ----------

	private MockHttpServletRequestBuilder cast(String body) {
		return json(post("/characters/{id}/spell-casts", id), body);
	}

	/** Level 1 human wizard, INT 16, 2 slots of level 1. */
	private String create(UUID user) throws Exception {
		String response = perform(json(post("/characters"), """
				{
				  "name": "Lia", "race": "HUMAN", "characterClass": "WIZARD", "alignment": "NEUTRAL_GOOD",
				  "abilityScores": { "STR": 8, "DEX": 14, "CON": 12, "INT": 16, "WIS": 12, "CHA": 10 },
				  "armorClass": 12, "maxHp": 8,
				  "spells": [
				    { "spell": "fire-bolt" },
				    { "spell": "magic-missile", "prepared": true },
				    { "spell": "detect-magic" }
				  ]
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
