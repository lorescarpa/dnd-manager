package it.lorenzoscarpa.dnd.srd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.common.security.TokenService;
import it.lorenzoscarpa.dnd.user.UserEntity;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * SRD catalog end to end: real token, JSON and the imported data. Any authenticated user can
 * read it (docs/domain.md, "Permessi"), so a new user without characters is enough.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SrdIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private TokenService tokenService;

	private UUID user;

	@BeforeEach
	void createUser() {
		user = userRepository.save(new UserEntity(UUID.randomUUID() + "@example.com", "hash", "User")).getId();
	}

	// ---------- spells ----------

	@Test
	void allSpellsSortedByLevel() throws Exception {
		String body = perform(get("/srd/spells"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(319)))
				.andReturn().getResponse().getContentAsString();

		List<Integer> levels = JsonPath.read(body, "$[*].level");
		assertThat(levels).isSorted().first().isEqualTo(0);
	}

	@Test
	void filtersByClassAndLevelSortedByName() throws Exception {
		String body = perform(get("/srd/spells").param("characterClass", "WIZARD").param("level", "3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].key", hasItem("fireball")))
				.andExpect(jsonPath("$[*].key", not(hasItem("revivify")))) // cleric and paladin, not wizard
				.andExpect(jsonPath("$[*].level", everyItem(is(3))))
				.andExpect(jsonPath("$[*].classes", everyItem(hasItem("WIZARD"))))
				.andReturn().getResponse().getContentAsString();

		List<String> names = JsonPath.read(body, "$[*].name");
		assertThat(names).isSortedAccordingTo(Comparator.comparing(String::toLowerCase));
	}

	@Test
	void cantripsOfEveryClass() throws Exception {
		perform(get("/srd/spells").param("level", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].key", hasItem("fire-bolt")))
				.andExpect(jsonPath("$[*].level", everyItem(is(0))));
	}

	@Test
	void spellDetail() throws Exception {
		perform(get("/srd/spells/{key}", "fireball"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.key").value("fireball"))
				.andExpect(jsonPath("$.name").value("Fireball"))
				.andExpect(jsonPath("$.level").value(3))
				.andExpect(jsonPath("$.school").value("Evocation"))
				.andExpect(jsonPath("$.castingTime").value("1 action"))
				.andExpect(jsonPath("$.ritual").value(false))
				.andExpect(jsonPath("$.concentration").value(false))
				.andExpect(jsonPath("$.classes").value(contains("SORCERER", "WIZARD")))
				.andExpect(jsonPath("$.range").value("150 feet"))
				.andExpect(jsonPath("$.components").value(contains("V", "S", "M")))
				.andExpect(jsonPath("$.material").value("A tiny ball of bat guano and sulfur."))
				.andExpect(jsonPath("$.duration").value("Instantaneous"))
				.andExpect(jsonPath("$.higherLevel").isString());
	}

	/** Required but null: the key must be in the JSON. */
	@Test
	void absentOptionalTextsAreNull() throws Exception {
		perform(get("/srd/spells/{key}", "fire-bolt"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasKey("material")))
				.andExpect(jsonPath("$.material").value(nullValue()))
				.andExpect(jsonPath("$.higherLevel").value(nullValue()))
				.andExpect(jsonPath("$.subclasses").isArray());
	}

	@Test
	void unknownSpellReturns404() throws Exception {
		perform(get("/srd/spells/{key}", "wish-upon-a-star"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Spell not found"));
	}

	// ---------- weapons ----------

	@Test
	void weaponsSortedByNameReadyForAttacks() throws Exception {
		String body = perform(get("/srd/weapons"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(35)))
				.andReturn().getResponse().getContentAsString();

		// Sorted by the database collation, as campaigns and characters: spaces are ignored, so
		// "Warhammer" comes before "War pick".
		List<String> names = JsonPath.read(body, "$[*].name");
		assertThat(names).startsWith("Battleaxe", "Club").endsWith("Warhammer", "War pick", "Whip");
		perform(get("/srd/weapons"))
				.andExpect(jsonPath("$[?(@.key == 'longsword')].category").value(contains("MARTIAL")))
				.andExpect(jsonPath("$[?(@.key == 'longsword')].kind").value(contains("MELEE")))
				.andExpect(jsonPath("$[?(@.key == 'longsword')].damageDie").value(contains("D8")))
				.andExpect(jsonPath("$[?(@.key == 'longsword')].versatileDie").value(contains("D10")))
				.andExpect(jsonPath("$[?(@.key == 'longsword')].normalRange").value(contains(nullValue())))
				.andExpect(jsonPath("$[?(@.key == 'handaxe')].properties[*]").value(contains("LIGHT", "THROWN")));
	}

	// ---------- features ----------

	@Test
	void warlockFeaturesWithTheirChoices() throws Exception {
		String body = perform(get("/srd/features").param("characterClass", "WARLOCK"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].characterClass", everyItem(is("WARLOCK"))))
				.andExpect(jsonPath("$[*].key", not(hasItem("eldritch-invocation-agonizing-blast")))) // an option
				.andExpect(jsonPath("$[?(@.key == 'eldritch-invocations')].choice.countByLevel[0].level")
						.value(contains(2)))
				.andExpect(jsonPath("$[?(@.key == 'eldritch-invocations')].choice.countByLevel[0].count")
						.value(contains(2)))
				.andExpect(jsonPath("$[?(@.key == 'eldritch-invocations')].choice.options.length()").value(contains(32)))
				.andExpect(jsonPath("$[?(@.key == 'pact-magic')].choice").value(contains(nullValue())))
				.andExpect(jsonPath("$[?(@.key == 'dark-ones-blessing')].subclass").value(contains("FIEND")))
				.andReturn().getResponse().getContentAsString();

		List<Integer> levels = JsonPath.read(body, "$[*].level");
		assertThat(levels).isSorted();
	}

	@Test
	void unknownClassReturns400() throws Exception {
		perform(get("/srd/features").param("characterClass", "ARTIFICER"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("characterClass"));
	}

	@Test
	void catalogRequiresAToken() throws Exception {
		mockMvc.perform(get("/srd/weapons")).andExpect(status().isUnauthorized());
	}

	// ---------- helpers ----------

	private ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
		return mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenService.issue(user)));
	}
}
