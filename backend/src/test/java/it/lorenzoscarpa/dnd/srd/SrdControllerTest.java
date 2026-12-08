package it.lorenzoscarpa.dnd.srd;

import static org.hamcrest.Matchers.contains;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.lorenzoscarpa.dnd.api.model.Spell;
import it.lorenzoscarpa.dnd.api.model.SpellSummary;
import it.lorenzoscarpa.dnd.character.CharacterClass;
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
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Web layer of the SRD catalog: routes, parameters and errors. SrdService is mocked. */
@WebMvcTest(SrdController.class)
@Import(SecurityTestConfig.class)
class SrdControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private SrdService srdService;

	@MockitoBean // required by the AuthenticationManager bean in SecurityConfig
	private UserDetailsService userDetailsService;

	// ---------- success: filters passed to the service ----------

	@Test
	void listSpellsWithoutFilters() throws Exception {
		given(srdService.listSpells(null, null)).willReturn(List.of(new SpellSummary().key("fire-bolt")));

		perform(get("/srd/spells"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].key").value(contains("fire-bolt")));
	}

	@Test
	void listSpellsWithBothFilters() throws Exception {
		given(srdService.listSpells(CharacterClass.WIZARD, 0)).willReturn(List.of(new SpellSummary().key("light")));

		perform(get("/srd/spells").param("characterClass", "WIZARD").param("level", "0"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].key").value(contains("light")));
	}

	@Test
	void getSpell() throws Exception {
		given(srdService.getSpell("fireball")).willReturn(new Spell().key("fireball").level(3));

		perform(get("/srd/spells/{key}", "fireball"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.level").value(3));
	}

	@Test
	void listFeaturesOfAClass() throws Exception {
		given(srdService.listFeatures(CharacterClass.WARLOCK))
				.willReturn(List.of(new it.lorenzoscarpa.dnd.api.model.Feature().key("pact-boon")));

		perform(get("/srd/features").param("characterClass", "WARLOCK"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].key").value("pact-boon"));
	}

	// ---------- 400 ----------

	@Test
	void levelAbove9Returns400() throws Exception {
		expectProblem(perform(get("/srd/spells").param("level", "10")), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains("level")));
		verifyNoInteractions(srdService);
	}

	@Test
	void unknownClassReturns400() throws Exception {
		expectProblem(perform(get("/srd/spells").param("characterClass", "ARTIFICER")), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains("characterClass")));
		verifyNoInteractions(srdService);
	}

	@Test
	void featuresWithoutClassReturns400() throws Exception {
		expectProblem(perform(get("/srd/features")), 400);
		verifyNoInteractions(srdService);
	}

	/** A key that does not match the SrdKey pattern can never exist: rejected before the service. */
	@Test
	void malformedKeyReturns400() throws Exception {
		expectProblem(perform(get("/srd/spells/{key}", "Fire_Bolt")), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains("key")));
		verifyNoInteractions(srdService);
	}

	// ---------- 401 / 404 ----------

	static Stream<MockHttpServletRequestBuilder> allEndpoints() {
		return Stream.of(
				get("/srd/spells"),
				get("/srd/spells/{key}", "fireball"),
				get("/srd/weapons"),
				get("/srd/features").param("characterClass", "WIZARD"));
	}

	@ParameterizedTest
	@MethodSource("allEndpoints")
	void everyEndpointRequiresAToken(MockHttpServletRequestBuilder request) throws Exception {
		expectProblem(mockMvc.perform(request), 401);
		verifyNoInteractions(srdService);
	}

	@Test
	void unknownSpellReturns404() throws Exception {
		given(srdService.getSpell("wish-upon-a-star")).willThrow(new SrdNotFoundException("Spell"));

		expectProblem(perform(get("/srd/spells/{key}", "wish-upon-a-star")), 404)
				.andExpect(jsonPath("$.detail").value("Spell not found"));
	}

	// ---------- helpers ----------

	private ResultActions perform(MockHttpServletRequestBuilder request) throws Exception {
		return mockMvc.perform(request.with(jwt().jwt(token -> token.subject(UUID.randomUUID().toString()))));
	}

	private static ResultActions expectProblem(ResultActions result, int status) throws Exception {
		return result
				.andExpect(status().is(status))
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(status));
	}
}
