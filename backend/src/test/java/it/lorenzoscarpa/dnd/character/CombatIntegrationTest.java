package it.lorenzoscarpa.dnd.character;

import static org.hamcrest.Matchers.hasKey;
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
import it.lorenzoscarpa.dnd.campaign.CampaignEntity;
import it.lorenzoscarpa.dnd.campaign.CampaignRepository;
import it.lorenzoscarpa.dnd.campaign.InviteCodeGenerator;
import it.lorenzoscarpa.dnd.common.security.TokenService;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.Random;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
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
 * Combat actions end to end: real tokens, JSON, services and PostgreSQL. Covers the row
 * "Azioni di combattimento e riposi" of the permission table in docs/domain.md for every
 * endpoint of this step. Nothing is rolled back, so every test uses new users.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CombatIntegrationTest {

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
	void createCharacter() throws Exception {
		owner = newUser();
		id = create(owner);
	}

	// ---------- permissions ----------

	/**
	 * Every action with the SQL that puts the character in a state where the action is allowed
	 * (e.g. 0 HP for a death save), so the owner's 200 is not hidden by a 422.
	 */
	static Stream<Arguments> actions() {
		return Stream.of(
				action("damage", id -> json(post("/characters/{id}/damage", id),
						"{ \"amount\": 3, \"damageType\": \"FIRE\" }"), null),
				action("healing", id -> json(post("/characters/{id}/healing", id), "{ \"amount\": 3 }"),
						"current_hp = 5"),
				action("temporary-hp", id -> json(put("/characters/{id}/temporary-hp", id), "{ \"amount\": 4 }"), null),
				action("death-saves", id -> json(post("/characters/{id}/death-saves", id), "{ \"roll\": 12 }"),
						"current_hp = 0"),
				action("stabilize", id -> post("/characters/{id}/stabilize", id), "current_hp = 0"),
				action("revive", id -> post("/characters/{id}/revive", id), "current_hp = 0, dead = true"),
				action("exhaustion", id -> json(put("/characters/{id}/exhaustion", id), "{ \"level\": 2 }"), null),
				action("add condition", id -> put("/characters/{id}/conditions/PRONE", id), null),
				action("remove condition", id -> delete("/characters/{id}/conditions/PRONE", id), "condition"),
				// Nothing to end yet: the version stays 0, so it is checked apart.
				action("end concentration", id -> delete("/characters/{id}/concentration", id), null),
				// The feature added by prepare("feature") has the id of its character (see there).
				action("uses spent", id -> json(put("/characters/{id}/custom-features/{f}/uses-spent", id, id),
						"{ \"usesSpent\": 1 }"), "feature"),
				action("short rest", id -> json(post("/characters/{id}/short-rest", id), "{ \"hitDiceRolls\": [4] }"),
						"current_hp = 5"),
				action("long rest", id -> post("/characters/{id}/long-rest", id), "current_hp = 5"),
				// The fighter has Second Wind; RAGE is added by prepare("effect").
				action("resource uses spent", id -> json(put("/characters/{id}/resources/SECOND_WIND/uses-spent", id),
						"{ \"usesSpent\": 1 }"), null),
				action("end active effect", id -> delete("/characters/{id}/active-effects/RAGE", id), "effect"));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("actions")
	void onlyTheOwnerCanUseCombatActions(String name, Function<String, MockHttpServletRequestBuilder> request,
			String allowedState) throws Exception {
		UUID dm = newUser();
		UUID player = newUser();
		UUID other = newUser();
		UUID campaign = newCampaign(dm);
		joinCampaign(id, campaign);
		joinCampaign(create(player), campaign);
		prepare(allowedState);

		// DM and other players of the campaign can read the character, so they get 403.
		perform(request.apply(id), dm).andExpect(status().isForbidden());
		perform(request.apply(id), player).andExpect(status().isForbidden());
		// Everyone else cannot even see it.
		perform(request.apply(id), other).andExpect(status().isNotFound());
		perform(get("/characters/{id}", id), owner).andExpect(jsonPath("$.version").value(0));

		perform(request.apply(id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath(name.equals("damage") ? "$.character.id" : "$.id").value(id));
		int expectedVersion = name.equals("end concentration") ? 0 : 1;
		perform(get("/characters/{id}", id), owner).andExpect(jsonPath("$.version").value(expectedVersion));
	}

	/** The owner can read the other character, but the feature is not part of this one. */
	@Test
	void customFeatureOfAnotherCharacterReturns404() throws Exception {
		UUID other = UUID.fromString(create(owner));
		insertFeature(other, other);

		perform(json(put("/characters/{id}/custom-features/{f}/uses-spent", id, other), "{ \"usesSpent\": 1 }"),
				owner)
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Custom feature not found"));
	}

	@Test
	void restsGoThroughJson() throws Exception {
		perform(json(post("/characters/{id}/damage", id), "{ \"amount\": 10, \"damageType\": \"FIRE\" }"), owner)
				.andExpect(status().isOk());

		// Fighter: d10 hit dice, CON 15 (+2), level 1.
		perform(json(post("/characters/{id}/short-rest", id), "{ \"hitDiceRolls\": [11] }"), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("hitDiceRolls[0]"));
		perform(json(post("/characters/{id}/short-rest", id), "{ \"hitDiceRolls\": [3] }"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.currentHp").value(7))
				.andExpect(jsonPath("$.hitDiceSpent").value(1));
		perform(json(post("/characters/{id}/short-rest", id), "{ \"hitDiceRolls\": [3] }"), owner)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detail").value("Not enough hit dice: 1 spent, 0 available"));
		perform(post("/characters/{id}/long-rest", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.currentHp").value(12))
				.andExpect(jsonPath("$.hitDiceSpent").value(0));
	}

	@Test
	void unknownCharacterReturns404() throws Exception {
		perform(json(post("/characters/{id}/healing", UUID.randomUUID()), "{ \"amount\": 3 }"), owner)
				.andExpect(status().isNotFound());
	}

	// ---------- JSON end to end ----------

	@Test
	void damageReturnsTheResultAndTheUpdatedSheet() throws Exception {
		perform(json(post("/characters/{id}/damage", id), "{ \"amount\": 9, \"damageType\": \"POISON\" }"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.damageAfterDefenses").value(4)) // dwarf: poison resistance
				.andExpect(jsonPath("$.temporaryHpLost").value(0))
				.andExpect(jsonPath("$.hpLost").value(4))
				.andExpect(jsonPath("$", hasKey("concentrationCheckDc"))) // required, even when null
				.andExpect(jsonPath("$.concentrationCheckDc").value(nullValue()))
				.andExpect(jsonPath("$.relentlessEnduranceUsed").value(false))
				.andExpect(jsonPath("$.character.currentHp").value(8))
				.andExpect(jsonPath("$.character.version").value(1));
	}

	@Test
	void ruleViolationReturns422() throws Exception {
		perform(post("/characters/{id}/stabilize", id), owner)
				.andExpect(status().isUnprocessableContent())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.detail").value(
						"Only an unconscious character at 0 hit points can do this; status is CONSCIOUS"));
	}

	@Test
	void relentlessEnduranceWithoutTheFeatureReturns422() throws Exception {
		perform(json(post("/characters/{id}/damage", id),
				"{ \"amount\": 3, \"damageType\": \"FIRE\", \"useRelentlessEndurance\": true }"), owner)
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.detail").value("The character has no relentless-endurance"));
	}

	@Test
	void unknownConditionReturns400() throws Exception {
		perform(put("/characters/{id}/conditions/SLEEPY", id), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("condition"));
	}

	/** decisions.md: the actions increment the version, so a PUT based on an older read gets 409. */
	@Test
	void putBasedOnAReadBeforeAnActionGets409() throws Exception {
		perform(json(post("/characters/{id}/damage", id), "{ \"amount\": 3, \"damageType\": \"FIRE\" }"), owner)
				.andExpect(status().isOk());

		perform(json(put("/characters/{id}", id), updateBody(0)), owner).andExpect(status().isConflict());
		perform(json(put("/characters/{id}", id), updateBody(1)), owner).andExpect(status().isOk());
	}

	// ---------- helpers ----------

	private static Arguments action(String name, Function<String, MockHttpServletRequestBuilder> request,
			String allowedState) {
		return Arguments.of(name, request, allowedState);
	}

	/**
	 * "condition" adds PRONE; "feature" adds a custom feature whose id is the id of the character
	 * (unique, and known to a request built from the character id); "effect" makes RAGE active;
	 * anything else is the SET clause of an UPDATE.
	 */
	private void prepare(String allowedState) {
		UUID characterId = UUID.fromString(id);
		if (allowedState == null) {
			return;
		}
		if (allowedState.equals("feature")) {
			insertFeature(characterId, characterId);
		} else if (allowedState.equals("effect")) {
			jdbc.update("insert into character_active_effects (character_id, effect_key) values (?, 'RAGE')", characterId);
		} else if (allowedState.equals("condition")) {
			jdbc.update("insert into character_conditions (character_id, condition) values (?, 'PRONE')", characterId);
		} else {
			jdbc.update("update characters set " + allowedState + " where id = ?", characterId);
		}
	}

	/** A custom feature with 2 uses that recharge on a short rest. */
	private void insertFeature(UUID featureId, UUID characterId) {
		jdbc.update("""
				insert into custom_features (id, character_id, position, name, action_cost, max_uses, recharge)
				values (?, ?, 0, 'Battle Cry', 'BONUS_ACTION', 2, 'SHORT_REST')
				""", featureId, characterId);
	}

	private String create(UUID user) throws Exception {
		String response = perform(json(post("/characters"), """
				{
				  "name": "Thorin", "race": "DWARF", "subrace": "HILL_DWARF", "characterClass": "FIGHTER",
				  "alignment": "LAWFUL_GOOD",
				  "abilityScores": { "STR": 16, "DEX": 12, "CON": 15, "INT": 10, "WIS": 13, "CHA": 8 },
				  "armorClass": 16, "maxHp": 12
				}
				"""), user)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(response, "$.id");
	}

	private static String updateBody(int version) {
		return """
				{
				  "name": "Thorin", "race": "DWARF", "subrace": "HILL_DWARF", "characterClass": "FIGHTER", "level": 1,
				  "alignment": "LAWFUL_GOOD",
				  "abilityScores": { "STR": 16, "DEX": 12, "CON": 15, "INT": 10, "WIS": 13, "CHA": 8 },
				  "savingThrowProficiencies": [], "skillProficiencies": [], "armorClass": 16, "speed": 25,
				  "skillExpertise": [], "featureChoices": [], "armorWorn": "NONE", "shieldEquipped": false,
				  "attacks": [], "spells": [], "customFeatures": [],
				  "maxHp": 12, "currentHp": 12, "temporaryHp": 0, "inventory": [], "version": %d
				}
				""".formatted(version);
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

	/** Set the column directly, as in CharacterIntegrationTest. */
	private void joinCampaign(String characterId, UUID campaignId) {
		jdbc.update("update characters set campaign_id = ? where id = ?", campaignId, UUID.fromString(characterId));
	}
}
