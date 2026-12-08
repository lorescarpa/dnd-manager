package it.lorenzoscarpa.dnd.character;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
 * Character endpoints end to end: real tokens, JSON, services and PostgreSQL. Checks that the
 * layers work together; the single cases are in CharacterControllerTest and CharacterServiceTest.
 * Nothing is rolled back, so every test uses new users.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CharacterIntegrationTest {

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

	@BeforeEach
	void createOwner() {
		owner = newUser();
	}

	@Test
	void createListReadUpdateAndDelete() throws Exception {
		String id = create(owner);

		perform(get("/characters"), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(id));

		perform(get("/characters/{id}", id), owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.ownerId").value(owner.toString()))
				// Required by the contract even when null, so they must not be left out.
				.andExpect(jsonPath("$", hasKey("campaignId")))
				.andExpect(jsonPath("$", hasKey("subclass")))
				.andExpect(jsonPath("$.skills.length()").value(18))
				.andExpect(jsonPath("$.inventory[*].name").value(contains("Axe", "Rope")));

		update(id, 0, owner)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Lia"))
				.andExpect(jsonPath("$.inventory").value(empty()))
				.andExpect(jsonPath("$.version").value(1));

		update(id, 0, owner) // version already used
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		perform(delete("/characters/{id}", id), owner).andExpect(status().isNoContent());
		perform(get("/characters/{id}", id), owner).andExpect(status().isNotFound());
	}

	@Test
	void dmAndPlayersOfTheCampaignCanReadButNotChange() throws Exception {
		UUID dm = newUser();
		UUID player = newUser();
		UUID campaign = newCampaign(dm);
		String id = create(owner);
		joinCampaign(id, campaign);
		joinCampaign(create(player), campaign);

		for (UUID reader : new UUID[] { dm, player }) {
			perform(get("/characters/{id}", id), reader).andExpect(status().isOk());
			update(id, 0, reader).andExpect(status().isForbidden());
			perform(delete("/characters/{id}", id), reader).andExpect(status().isForbidden());
		}
		perform(get("/characters/{id}", id), owner).andExpect(jsonPath("$.version").value(0));
	}

	@Test
	void otherUsersAlwaysGet404() throws Exception {
		UUID other = newUser();
		String id = create(owner);

		perform(get("/characters/{id}", id), other).andExpect(status().isNotFound());
		update(id, 0, other).andExpect(status().isNotFound());
		perform(delete("/characters/{id}", id), other).andExpect(status().isNotFound());
		perform(get("/characters/{id}", id), owner).andExpect(status().isOk());
	}

	@ParameterizedTest
	@ValueSource(strings = { "ownerId", "campaignId" })
	void clientCannotSetOwnerOrCampaign(String field) throws Exception {
		String body = createBody("\"%s\": \"%s\"".formatted(field, UUID.randomUUID()));

		perform(json(post("/characters"), body), owner)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value(field));
	}

	/** Not stopped by the generated validation: the mapper would fail with a 500. */
	@ParameterizedTest
	@ValueSource(strings = { "inventory", "skillProficiencies", "savingThrowProficiencies", "skillExpertise",
			"featureChoices", "attacks", "spells", "customFeatures" })
	void nullInsideAListReturns400(String field) throws Exception {
		perform(json(post("/characters"), createBody("\"%s\": [null]".formatted(field))), owner)
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.errors[0].field").value(startsWith(field)));
	}

	/** The combat sheet fields through JSON: names, enum codes and nulls as in api.yaml. */
	@Test
	void combatSheetFieldsGoThroughJson() throws Exception {
		String body = """
				{
				  "name": "Kriv", "race": "DRAGONBORN", "draconicAncestry": "RED", "characterClass": "FIGHTER",
				  "subclass": "CUSTOM", "customSubclassName": "Eldritch Knight", "level": 3,
				  "alignment": "LAWFUL_NEUTRAL",
				  "abilityScores": { "STR": 16, "DEX": 14, "CON": 12, "INT": 10, "WIS": 8, "CHA": 6 },
				  "armorClass": 18, "armorWorn": "HEAVY", "shieldEquipped": true, "maxHp": 28,
				  "attacks": [{ "name": "Longsword", "kind": "MELEE", "ability": "STR", "proficient": true,
				                "damageDiceCount": 1, "damageDie": "D8", "versatileDie": "D10",
				                "damageType": "SLASHING", "properties": ["VERSATILE"] }],
				  "customFeatures": [{ "name": "Weapon Bond", "actionCost": "BONUS_ACTION" }]
				}
				""";

		perform(json(post("/characters"), body), owner)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.draconicAncestry").value("RED"))
				.andExpect(jsonPath("$", hasKey("subrace")))
				.andExpect(jsonPath("$.subrace").value(nullValue()))
				.andExpect(jsonPath("$.subclass").value("CUSTOM"))
				.andExpect(jsonPath("$.customSubclassName").value("Eldritch Knight"))
				.andExpect(jsonPath("$.attacks[0].versatileDie").value("D10"))
				.andExpect(jsonPath("$.attacks[0]", hasKey("normalRange")))
				.andExpect(jsonPath("$.customFeatures[0]", hasKey("maxUses")))
				.andExpect(jsonPath("$.customFeatures[0].usesSpent").value(0))
				.andExpect(jsonPath("$.deathSaves.successes").value(0))
				.andExpect(jsonPath("$.vitalStatus").value("CONSCIOUS"))
				.andExpect(jsonPath("$.hitDie").value("D10"))
				.andExpect(jsonPath("$", hasKey("spellcasting")))
				.andExpect(jsonPath("$", hasKey("pactMagic")))
				.andExpect(jsonPath("$", hasKey("concentration")))
				.andExpect(jsonPath("$.defenses.resistances").value(contains("FIRE")))
				.andExpect(jsonPath("$.attackOptions[*].name").value(contains("Longsword", "Unarmed Strike")))
				.andExpect(jsonPath("$.attackOptions[0].versatileDamage.die").value("D10"))
				.andExpect(jsonPath("$.attackOptions[1]", hasKey("attackId")))
				.andExpect(jsonPath("$.attackOptions[1].attackId").value(nullValue()))
				.andExpect(jsonPath("$.attackOptions[1].damage.die").value(nullValue()));
	}

	/** Level 1 fighter: no subclass yet, and no expertise at all. */
	@Test
	void rulesAcrossFieldsReturn400WithEveryInvalidField() throws Exception {
		String extra = """
				"subclass": "CHAMPION", "customSubclassName": "Nope", "skillExpertise": ["ATHLETICS"]""";

		perform(json(post("/characters"), createBody(extra)), owner)
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.errors[*].field")
						.value(contains("customSubclassName", "skillExpertise", "subclass")));
	}

	/** References to the SRD catalog through JSON: names and computed fields of api.yaml. */
	@Test
	void srdReferencesGoThroughJson() throws Exception {
		String body = """
				{
				  "name": "Vex", "race": "TIEFLING", "characterClass": "WARLOCK", "subclass": "FIEND", "level": 3,
				  "alignment": "CHAOTIC_NEUTRAL",
				  "abilityScores": { "STR": 8, "DEX": 14, "CON": 14, "INT": 12, "WIS": 10, "CHA": 16 },
				  "armorClass": 12, "maxHp": 20,
				  "featureChoices": [{ "feature": "pact-boon", "option": "pact-of-the-tome" }],
				  "spells": [{ "spell": "burning-hands", "prepared": true }, { "spell": "eldritch-blast" }],
				  "attacks": [{ "name": "Dagger", "kind": "MELEE", "ability": "DEX", "proficient": true,
				                "damageDiceCount": 1, "damageDie": "D4", "damageType": "PIERCING",
				                "srdWeapon": "dagger" }]
				}
				""";

		perform(json(post("/characters"), body), owner)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.featureChoices[0].feature").value("pact-boon"))
				.andExpect(jsonPath("$.featureChoices[0].option").value("pact-of-the-tome"))
				.andExpect(jsonPath("$.spells[*].spell").value(contains("eldritch-blast", "burning-hands")))
				.andExpect(jsonPath("$.spells[1].name").value("Burning Hands"))
				.andExpect(jsonPath("$.spells[1].level").value(1))
				.andExpect(jsonPath("$.spells[1].prepared").value(false)) // warlocks do not prepare
				.andExpect(jsonPath("$.spells[1].alwaysPrepared").value(false))
				.andExpect(jsonPath("$.attacks[0].srdWeapon").value("dagger"));
	}

	@Test
	void invalidSrdReferencesReturn400WithTheirIndex() throws Exception {
		String extra = """
				"featureChoices": [{ "feature": "fighter-fighting-style", "option": "pact-of-the-tome" }],
				"spells": [{ "spell": "light" }],
				"attacks": [{ "name": "Vorpal", "kind": "MELEE", "ability": "STR", "proficient": true,
				              "damageDiceCount": 1, "damageDie": "D8", "damageType": "SLASHING",
				              "srdWeapon": "vorpal-sword" }]""";

		perform(json(post("/characters"), createBody(extra)), owner)
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.errors[*].field")
						.value(contains("attacks[0].srdWeapon", "featureChoices[0].option", "spells")));
	}

	@Test
	void creatingWithTheTokenOfADeletedUserReturns401() throws Exception {
		perform(json(post("/characters"), createBody("\"level\": 1")), UUID.randomUUID())
				.andExpect(status().isUnauthorized());
	}

	// ---------- helpers ----------

	private String create(UUID user) throws Exception {
		String body = createBody("""
				"inventory": [{ "name": "Rope", "quantity": 1 }, { "name": "Axe", "quantity": 2 }]""");
		String response = perform(json(post("/characters"), body), user)
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(response, "$.id");
	}

	/** Required fields plus the given JSON member. */
	private static String createBody(String extraMember) {
		return """
				{
				  "name": "Thorin", "race": "DWARF", "subrace": "HILL_DWARF", "characterClass": "FIGHTER", "alignment": "LAWFUL_GOOD",
				  "abilityScores": { "STR": 16, "DEX": 12, "CON": 15, "INT": 10, "WIS": 13, "CHA": 8 },
				  "armorClass": 16, "maxHp": 12, %s
				}
				""".formatted(extraMember);
	}

	private ResultActions update(String id, int version, UUID user) throws Exception {
		return perform(json(put("/characters/{id}", id), """
				{
				  "name": "Lia", "race": "ELF", "subrace": "HIGH_ELF", "characterClass": "WIZARD", "level": 2,
				  "alignment": "CHAOTIC_GOOD",
				  "abilityScores": { "STR": 8, "DEX": 14, "CON": 12, "INT": 16, "WIS": 12, "CHA": 10 },
				  "savingThrowProficiencies": [], "skillProficiencies": [], "armorClass": 12, "speed": 30,
				  "skillExpertise": [], "featureChoices": [], "armorWorn": "NONE", "shieldEquipped": false, "attacks": [], "spells": [], "customFeatures": [],
				  "maxHp": 14, "currentHp": 10, "temporaryHp": 0, "inventory": [], "version": %d
				}
				""".formatted(version)), user);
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

	/** Joining a campaign is not implemented yet: set the column directly. */
	private void joinCampaign(String characterId, UUID campaignId) {
		jdbc.update("update characters set campaign_id = ? where id = ?", campaignId, UUID.fromString(characterId));
	}
}
