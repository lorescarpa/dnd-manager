package it.lorenzoscarpa.dnd.campaign;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.common.security.TokenService;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.Locale;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Campaign endpoints end to end: real tokens, JSON, services and PostgreSQL. The single rules are
 * in CampaignServiceTest and CampaignControllerTest; this test checks that the layers work together,
 * including the character endpoints that depend on campaign membership.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CampaignIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private TokenService tokenService;

	private UUID dm;
	private UUID player;

	@BeforeEach
	void createUsers() {
		dm = newUser("Master");
		player = newUser("Player");
	}

	/** The same path as the campaign section of api.http. */
	@Test
	void fullCampaignLifecycle() throws Exception {
		String created = body(perform(json(post("/campaigns"), """
				{ "title": "Lost Mine", "description": "Intro" }"""), dm)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.dm.id").value(dm.toString()))
				.andExpect(jsonPath("$.dm.displayName").value("Master"))
				.andExpect(jsonPath("$.participants").value(empty())));
		String campaignId = JsonPath.read(created, "$.id");
		String inviteCode = JsonPath.read(created, "$.inviteCode");
		String characterId = createCharacter(player);

		// Before joining, the player cannot see the campaign nor the DM the character.
		perform(get("/campaigns/{id}", campaignId), player).andExpect(status().isNotFound());
		perform(get("/characters/{id}", characterId), dm).andExpect(status().isNotFound());

		join(inviteCode.toLowerCase(Locale.ROOT), characterId, player)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", not(hasKey("inviteCode"))))
				.andExpect(jsonPath("$.participants[0].characterName").value("Thorin"))
				.andExpect(jsonPath("$.participants[0].displayName").value("Player"));
		join(inviteCode, characterId, player).andExpect(status().isConflict());

		perform(get("/campaigns"), player)
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(campaignId));
		perform(get("/campaigns/{id}", campaignId), dm).andExpect(jsonPath("$.inviteCode").value(inviteCode));
		perform(get("/campaigns/{id}", campaignId), player).andExpect(jsonPath("$", not(hasKey("inviteCode"))));
		perform(get("/characters/{id}", characterId), dm)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.campaignId").value(campaignId));

		perform(json(put("/campaigns/{id}", campaignId), "{ \"title\": \"Renamed\" }"), dm)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Renamed"))
				.andExpect(jsonPath("$.description").value(nullValue()));
		perform(json(put("/campaigns/{id}", campaignId), "{ \"title\": \"Stolen\" }"), player)
				.andExpect(status().isForbidden());

		String newCode = JsonPath.read(body(perform(post("/campaigns/{id}/invite-code", campaignId), dm)
				.andExpect(status().isOk())), "$.inviteCode");
		String otherCharacter = createCharacter(newUser("Newcomer"));
		join(inviteCode, otherCharacter, player).andExpect(status().isNotFound()); // old code

		perform(delete("/campaigns/{id}/characters/{characterId}", campaignId, characterId), player)
				.andExpect(status().isNoContent());
		perform(get("/campaigns/{id}", campaignId), player).andExpect(status().isNotFound());

		join(newCode, characterId, player).andExpect(status().isOk());
		perform(delete("/campaigns/{id}", campaignId), dm).andExpect(status().isNoContent());
		perform(get("/characters/{id}", characterId), player)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.campaignId").value(nullValue()));
	}

	@Test
	void outsidersGet404AndJoinErrorsUseTheirStatusCodes() throws Exception {
		String campaignId = JsonPath.read(body(perform(json(post("/campaigns"), "{ \"title\": \"Lost Mine\" }"), dm)),
				"$.id");
		String inviteCode = JsonPath.read(body(perform(get("/campaigns/{id}", campaignId), dm)), "$.inviteCode");
		UUID outsider = newUser("Outsider");

		perform(get("/campaigns/{id}", campaignId), outsider).andExpect(status().isNotFound());
		perform(delete("/campaigns/{id}", campaignId), outsider).andExpect(status().isNotFound());
		perform(post("/campaigns/{id}/invite-code", campaignId), outsider).andExpect(status().isNotFound());

		join("ZZZZ9999", createCharacter(player), player).andExpect(status().isNotFound());
		join(inviteCode, createCharacter(outsider), player) // not the player's character
				.andExpect(status().isUnprocessableContent())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
		join(inviteCode, createCharacter(dm), dm).andExpect(status().isUnprocessableContent());
	}

	@Test
	void creatingWithTheTokenOfADeletedUserReturns401() throws Exception {
		perform(json(post("/campaigns"), "{ \"title\": \"Lost Mine\" }"), UUID.randomUUID())
				.andExpect(status().isUnauthorized());
	}

	// ---------- helpers ----------

	private String createCharacter(UUID owner) throws Exception {
		return JsonPath.read(body(perform(json(post("/characters"), """
				{
				  "name": "Thorin", "race": "DWARF", "subrace": "HILL_DWARF", "characterClass": "FIGHTER", "alignment": "LAWFUL_GOOD",
				  "abilityScores": { "STR": 16, "DEX": 12, "CON": 15, "INT": 10, "WIS": 13, "CHA": 8 },
				  "armorClass": 16, "maxHp": 12
				}"""), owner).andExpect(status().isCreated())), "$.id");
	}

	private ResultActions join(String inviteCode, String characterId, UUID user) throws Exception {
		return perform(json(post("/campaigns/join"), """
				{ "inviteCode": "%s", "characterId": "%s" }""".formatted(inviteCode, characterId)), user);
	}

	private ResultActions perform(MockHttpServletRequestBuilder request, UUID user) throws Exception {
		return mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenService.issue(user)));
	}

	private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString();
	}

	private UUID newUser(String displayName) {
		return userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", displayName)).getId();
	}
}
