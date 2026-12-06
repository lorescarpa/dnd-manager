package it.lorenzoscarpa.dnd.character;

import static org.hamcrest.Matchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.lorenzoscarpa.dnd.api.model.CharacterClass;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterSummary;
import it.lorenzoscarpa.dnd.api.model.Race;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.common.security.CurrentUser;
import it.lorenzoscarpa.dnd.common.security.SecurityTestConfig;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Web layer only: routes, status codes, request validation and error responses. CharacterService
 * is mocked; its rules are tested in CharacterServiceTest.
 *
 * <p>{@code jwt()} puts an already authenticated token in the security context; signature
 * checks are covered by AuthIntegrationTest.
 */
@WebMvcTest(CharacterController.class)
@Import({ SecurityTestConfig.class, CurrentUser.class })
class CharacterControllerTest {

	private static final UUID USER = UUID.randomUUID();
	private static final UUID CHARACTER = UUID.randomUUID();

	private static final String VALID_CREATE = """
			{
			  "name": "Thorin", "race": "DWARF", "subrace": "HILL_DWARF", "characterClass": "FIGHTER", "alignment": "LAWFUL_GOOD",
			  "abilityScores": { "STR": 16, "DEX": 12, "CON": 15, "INT": 10, "WIS": 13, "CHA": 8 },
			  "armorClass": 16, "maxHp": 12
			}
			""";

	private static final String VALID_UPDATE = """
			{
			  "name": "Thorin", "race": "DWARF", "subrace": "HILL_DWARF", "characterClass": "FIGHTER", "level": 1,
			  "alignment": "LAWFUL_GOOD",
			  "abilityScores": { "STR": 16, "DEX": 12, "CON": 15, "INT": 10, "WIS": 13, "CHA": 8 },
			  "savingThrowProficiencies": [], "skillProficiencies": [], "armorClass": 16, "speed": 25,
			  "skillExpertise": [], "featureChoices": [], "armorWorn": "NONE", "shieldEquipped": false, "attacks": [], "spells": [], "customFeatures": [],
			  "maxHp": 12, "currentHp": 12, "temporaryHp": 0, "inventory": [], "version": 0
			}
			""";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CharacterService characterService;

	@MockitoBean // required by the AuthenticationManager bean in SecurityConfig
	private UserDetailsService userDetailsService;

	// ---------- success: status and user id from the token ----------

	@Test
	void listReturns200() throws Exception {
		given(characterService.listOwnedBy(USER)).willReturn(List.of(new CharacterSummary(
				CHARACTER, "Thorin", Race.DWARF, CharacterClass.FIGHTER, 1, null)));

		perform(get("/characters"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(CHARACTER.toString()))
				.andExpect(jsonPath("$[0].race").value("DWARF"));
	}

	@Test
	void createReturns201() throws Exception {
		given(characterService.create(any(), eq(USER))).willReturn(new CharacterSheet().id(CHARACTER));

		perform(json(post("/characters"), VALID_CREATE))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(CHARACTER.toString()));
	}

	@Test
	void getReturns200() throws Exception {
		given(characterService.get(CHARACTER, USER)).willReturn(new CharacterSheet().id(CHARACTER));

		perform(get("/characters/{id}", CHARACTER))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(CHARACTER.toString()));
	}

	@Test
	void updateReturns200() throws Exception {
		given(characterService.update(eq(CHARACTER), any(), eq(USER)))
				.willReturn(new CharacterSheet().id(CHARACTER).version(1));

		perform(json(put("/characters/{id}", CHARACTER), VALID_UPDATE))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.version").value(1));
	}

	@Test
	void deleteReturns204WithoutBody() throws Exception {
		perform(delete("/characters/{id}", CHARACTER))
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));

		verify(characterService).delete(CHARACTER, USER);
	}

	// ---------- 400 ----------

	@Test
	void createWithInvalidFieldsReturns400WithEveryInvalidField() throws Exception {
		String body = VALID_CREATE
				.replace("\"Thorin\"", "\"\"")
				.replace("\"STR\": 16", "\"STR\": 21")
				.replace("\"maxHp\": 12", "\"maxHp\": 12, \"inventory\": [{ \"name\": \"Rope\", \"quantity\": 0 }]");

		expectProblem(perform(json(post("/characters"), body)), 400)
				.andExpect(jsonPath("$.errors[*].field")
						.value(contains("abilityScores.STR", "inventory[0].quantity", "name")));

		verifyNoInteractions(characterService);
	}

	@Test
	void updateWithoutInventoryReturns400InsteadOfClearingIt() throws Exception {
		String body = VALID_UPDATE.replace("\"inventory\": [], ", "");

		expectProblem(perform(json(put("/characters/{id}", CHARACTER), body)), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains("inventory")));

		verifyNoInteractions(characterService);
	}

	@Test
	void unknownEnumValueReturns400() throws Exception {
		expectProblem(perform(json(post("/characters"), VALID_CREATE.replace("DWARF", "ORC"))), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains("race")));
	}

	@Test
	void currentHpAboveMaxHpReturns400OnCurrentHp() throws Exception {
		given(characterService.create(any(), any())).willThrow(new InvalidCharacterException(
				List.of(new InvalidField("currentHp", "must be less than or equal to maxHp"))));

		expectProblem(perform(json(post("/characters"), VALID_CREATE)), 400)
				.andExpect(jsonPath("$.errors[0].field").value("currentHp"))
				.andExpect(jsonPath("$.errors[0].message").value("must be less than or equal to maxHp"));
	}

	// ---------- 401 ----------

	static Stream<MockHttpServletRequestBuilder> allEndpoints() {
		return Stream.of(
				get("/characters"),
				json(post("/characters"), VALID_CREATE),
				get("/characters/{id}", CHARACTER),
				json(put("/characters/{id}", CHARACTER), VALID_UPDATE),
				delete("/characters/{id}", CHARACTER));
	}

	@ParameterizedTest
	@MethodSource("allEndpoints")
	void everyEndpointRequiresAToken(MockHttpServletRequestBuilder request) throws Exception {
		expectProblem(mockMvc.perform(request), 401);

		verifyNoInteractions(characterService);
	}

	// ---------- 403 / 404 / 409 ----------

	@Test
	void getUnreadableCharacterReturns404() throws Exception {
		given(characterService.get(any(), any())).willThrow(new CharacterNotFoundException());

		expectProblem(perform(get("/characters/{id}", CHARACTER)), 404)
				.andExpect(jsonPath("$.detail").value("Character not found"));
	}

	static Stream<HttpMethod> writeMethods() {
		return Stream.of(HttpMethod.PUT, HttpMethod.DELETE);
	}

	@ParameterizedTest
	@MethodSource("writeMethods")
	void changingAnUnreadableCharacterReturns404(HttpMethod method) throws Exception {
		expectProblem(performFailingWrite(method, new CharacterNotFoundException()), 404);
	}

	@ParameterizedTest
	@MethodSource("writeMethods")
	void changingSomeoneElsesCharacterReturns403(HttpMethod method) throws Exception {
		expectProblem(performFailingWrite(method, new AccessDeniedException("internal detail")), 403)
				.andExpect(jsonPath("$.detail").value("You are not allowed to perform this action"));
	}

	@ParameterizedTest
	@MethodSource("writeMethods")
	void versionConflictReturns409(HttpMethod method) throws Exception {
		expectProblem(performFailingWrite(method, new CharacterVersionConflictException()), 409)
				.andExpect(jsonPath("$.detail").value("The character was modified or deleted by another request"));
	}

	// ---------- helpers ----------

	private ResultActions performFailingWrite(HttpMethod method, RuntimeException failure) throws Exception {
		given(characterService.update(any(), any(), any())).willThrow(failure);
		willThrow(failure).given(characterService).delete(any(), any());

		MockHttpServletRequestBuilder request = MockMvcRequestBuilders.request(method, "/characters/{id}", CHARACTER);
		return perform(method == HttpMethod.PUT ? json(request, VALID_UPDATE) : request);
	}

	/** Sends the request as USER. */
	private ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
		return mockMvc.perform(request.with(jwt().jwt(token -> token.subject(USER.toString()))));
	}

	private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(body);
	}

	private static ResultActions expectProblem(ResultActions result, int status) throws Exception {
		return result
				.andExpect(status().is(status))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(status));
	}
}
