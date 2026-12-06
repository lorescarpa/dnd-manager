package it.lorenzoscarpa.dnd.campaign;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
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

import it.lorenzoscarpa.dnd.api.model.Campaign;
import it.lorenzoscarpa.dnd.api.model.CampaignDm;
import it.lorenzoscarpa.dnd.api.model.CampaignSummary;
import it.lorenzoscarpa.dnd.api.model.InviteCodeResponse;
import it.lorenzoscarpa.dnd.common.json.JsonConfig;
import it.lorenzoscarpa.dnd.common.security.CurrentUser;
import it.lorenzoscarpa.dnd.common.security.SecurityTestConfig;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Web layer only: routes, status codes, request validation, error responses and the JSON of the
 * campaign. CampaignService is mocked; its rules are tested in CampaignServiceTest. JsonConfig is
 * imported because the slice does not load @Configuration classes, and it decides the JSON shape.
 */
@WebMvcTest(CampaignController.class)
@Import({ SecurityTestConfig.class, CurrentUser.class, JsonConfig.class })
class CampaignControllerTest {

	private static final UUID USER = UUID.randomUUID();
	private static final UUID CAMPAIGN = UUID.randomUUID();
	private static final UUID CHARACTER = UUID.randomUUID();
	private static final String VALID_REQUEST = """
			{ "title": "Lost Mine", "description": "Intro" }
			""";
	private static final String VALID_JOIN = """
			{ "inviteCode": "abcd1234", "characterId": "%s" }
			""".formatted(CHARACTER);

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CampaignService campaignService;

	@MockitoBean // required by the AuthenticationManager bean in SecurityConfig
	private UserDetailsService userDetailsService;

	// ---------- success: status, body and user id from the token ----------

	@Test
	void listReturns200() throws Exception {
		given(campaignService.listFor(USER)).willReturn(List.of(new CampaignSummary(CAMPAIGN, "Lost Mine", USER)));

		perform(get("/campaigns"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].id").value(CAMPAIGN.toString()))
				.andExpect(jsonPath("$[0].dmId").value(USER.toString()));
	}

	@Test
	void createReturns201() throws Exception {
		given(campaignService.create(any(), eq(USER))).willReturn(campaign("ABCD1234"));

		perform(json(post("/campaigns"), VALID_REQUEST))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(CAMPAIGN.toString()));
	}

	@Test
	void campaignForTheDmContainsTheInviteCode() throws Exception {
		given(campaignService.get(CAMPAIGN, USER)).willReturn(campaign("ABCD1234"));

		perform(get("/campaigns/{id}", CAMPAIGN))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.inviteCode").value("ABCD1234"));
	}

	/** Absent, not null: the contract allows the field only for the DM and never as null. */
	@Test
	void campaignForAParticipantHasNoInviteCodeButKeepsTheOtherNulls() throws Exception {
		given(campaignService.get(CAMPAIGN, USER)).willReturn(campaign(null));

		perform(get("/campaigns/{id}", CAMPAIGN))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", not(hasKey("inviteCode"))))
				.andExpect(jsonPath("$", hasKey("description"))) // required, so written even when null
				.andExpect(jsonPath("$.description").isEmpty());
	}

	@Test
	void updateReturns200() throws Exception {
		given(campaignService.update(eq(CAMPAIGN), any(), eq(USER))).willReturn(campaign("ABCD1234"));

		perform(json(put("/campaigns/{id}", CAMPAIGN), VALID_REQUEST)).andExpect(status().isOk());
	}

	@Test
	void deleteReturns204() throws Exception {
		perform(delete("/campaigns/{id}", CAMPAIGN))
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));

		verify(campaignService).delete(CAMPAIGN, USER);
	}

	@Test
	void regenerateInviteCodeReturns200() throws Exception {
		given(campaignService.regenerateInviteCode(CAMPAIGN, USER)).willReturn(new InviteCodeResponse("WXYZ9876"));

		perform(post("/campaigns/{id}/invite-code", CAMPAIGN))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.inviteCode").value("WXYZ9876"));
	}

	@Test
	void joinReturns200() throws Exception {
		given(campaignService.join(any(), eq(USER))).willReturn(campaign(null));

		perform(json(post("/campaigns/join"), VALID_JOIN))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", not(hasKey("inviteCode"))));
	}

	@Test
	void removeCharacterReturns204() throws Exception {
		perform(delete("/campaigns/{id}/characters/{characterId}", CAMPAIGN, CHARACTER))
				.andExpect(status().isNoContent());

		verify(campaignService).removeCharacter(CAMPAIGN, CHARACTER, USER);
	}

	// ---------- 400 ----------

	@Test
	void invalidCampaignRequestReturns400WithEveryInvalidField() throws Exception {
		String body = """
				{ "title": "", "description": "%s" }
				""".formatted("x".repeat(2001));

		expectProblem(perform(json(post("/campaigns"), body)), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains("description", "title")));

		verifyNoInteractions(campaignService);
	}

	@Test
	void clientCannotSendTheDm() throws Exception {
		String body = """
				{ "title": "Lost Mine", "dmId": "%s" }
				""".formatted(UUID.randomUUID());

		expectProblem(perform(json(post("/campaigns"), body)), 400)
				.andExpect(jsonPath("$.errors[0].field").value("dmId"));
	}

	@Test
	void malformedInviteCodeReturns400() throws Exception {
		expectProblem(perform(json(post("/campaigns/join"), VALID_JOIN.replace("abcd1234", "abc-1234"))), 400)
				.andExpect(jsonPath("$.errors[0].field").value("inviteCode"));

		verifyNoInteractions(campaignService);
	}

	// ---------- 401 ----------

	static Stream<MockHttpServletRequestBuilder> allEndpoints() {
		return Stream.of(
				get("/campaigns"),
				json(post("/campaigns"), VALID_REQUEST),
				json(post("/campaigns/join"), VALID_JOIN),
				get("/campaigns/{id}", CAMPAIGN),
				json(put("/campaigns/{id}", CAMPAIGN), VALID_REQUEST),
				delete("/campaigns/{id}", CAMPAIGN),
				post("/campaigns/{id}/invite-code", CAMPAIGN),
				delete("/campaigns/{id}/characters/{characterId}", CAMPAIGN, CHARACTER));
	}

	@ParameterizedTest
	@MethodSource("allEndpoints")
	void everyEndpointRequiresAToken(MockHttpServletRequestBuilder request) throws Exception {
		expectProblem(mockMvc.perform(request), 401);

		verifyNoInteractions(campaignService);
	}

	// ---------- 403 / 404 / 409 / 422 ----------

	static Stream<RuntimeException> notFoundExceptions() {
		return Stream.of(new CampaignNotFoundException(), new InviteCodeNotFoundException(),
				new CharacterNotInCampaignException());
	}

	@ParameterizedTest
	@MethodSource("notFoundExceptions")
	void notFoundExceptionsReturn404(RuntimeException failure) throws Exception {
		willThrow(failure).given(campaignService).removeCharacter(any(), any(), any());

		expectProblem(perform(delete("/campaigns/{id}/characters/{characterId}", CAMPAIGN, CHARACTER)), 404)
				.andExpect(jsonPath("$.detail").value(failure.getMessage()));
	}

	@Test
	void dmOnlyActionReturns403() throws Exception {
		willThrow(new AccessDeniedException("internal detail")).given(campaignService).delete(any(), any());

		expectProblem(perform(delete("/campaigns/{id}", CAMPAIGN)), 403)
				.andExpect(jsonPath("$.detail").value("You are not allowed to perform this action"));
	}

	@Test
	void joinConflictReturns409() throws Exception {
		given(campaignService.join(any(), any())).willThrow(JoinConflictException.userAlreadyInCampaign());

		expectProblem(perform(json(post("/campaigns/join"), VALID_JOIN)), 409)
				.andExpect(jsonPath("$.detail").value("You already have a character in this campaign"));
	}

	@Test
	void joinNotAllowedReturns422() throws Exception {
		given(campaignService.join(any(), any())).willThrow(JoinNotAllowedException.userIsDm());

		expectProblem(perform(json(post("/campaigns/join"), VALID_JOIN)), 422)
				.andExpect(jsonPath("$.detail").value("The DM cannot join their own campaign with a character"));
	}

	// ---------- helpers ----------

	private static Campaign campaign(String inviteCode) {
		OffsetDateTime now = OffsetDateTime.of(2026, 12, 6, 10, 0, 0, 0, ZoneOffset.UTC);
		return new Campaign(CAMPAIGN, "Lost Mine", null, new CampaignDm(USER, "Master"), List.of(), now, now)
				.inviteCode(inviteCode);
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
