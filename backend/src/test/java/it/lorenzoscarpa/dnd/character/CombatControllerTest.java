package it.lorenzoscarpa.dnd.character;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import it.lorenzoscarpa.dnd.api.model.CastMethod;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.DamageResult;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.FeatureEffect;
import it.lorenzoscarpa.dnd.api.model.FeatureUseRequest;
import it.lorenzoscarpa.dnd.api.model.FeatureUseResult;
import it.lorenzoscarpa.dnd.api.model.SpellCastResult;
import it.lorenzoscarpa.dnd.api.model.SpellDamage;
import it.lorenzoscarpa.dnd.api.model.SpellEffect;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.common.security.CurrentUser;
import it.lorenzoscarpa.dnd.common.security.SecurityTestConfig;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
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
 * Web layer of the combat actions: routes, request validation and error responses. CombatService
 * is mocked; the rules are tested in CombatRulesTest and CombatServiceTest.
 */
@WebMvcTest(CombatController.class)
@Import({ SecurityTestConfig.class, CurrentUser.class })
class CombatControllerTest {

	private static final UUID USER = UUID.randomUUID();
	private static final UUID CHARACTER = UUID.randomUUID();
	private static final UUID FEATURE = UUID.randomUUID();
	private static final CharacterSheet SHEET = new CharacterSheet().id(CHARACTER).version(3);

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CombatService combatService;

	@MockitoBean // required by the AuthenticationManager bean in SecurityConfig
	private UserDetailsService userDetailsService;

	// ---------- success: values from the request, user id from the token ----------

	@Test
	void damageReturnsTheResult() throws Exception {
		given(combatService.takeDamage(eq(CHARACTER), argThat(request -> request.getAmount() == 9
				&& request.getDamageType() == it.lorenzoscarpa.dnd.api.model.DamageType.FIRE
				&& Boolean.TRUE.equals(request.getCritical())), eq(USER)))
				.willReturn(new DamageResult(SHEET, 4, 1, 3, null, false, false));

		perform(json(post("/characters/{id}/damage", CHARACTER),
				"{ \"amount\": 9, \"damageType\": \"FIRE\", \"critical\": true }"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.character.version").value(3))
				.andExpect(jsonPath("$.damageAfterDefenses").value(4))
				.andExpect(jsonPath("$.temporaryHpLost").value(1))
				.andExpect(jsonPath("$.hpLost").value(3))
				.andExpect(jsonPath("$.concentrationCheckDc").value(nullValue()))
				.andExpect(jsonPath("$.relentlessEnduranceUsed").value(false));
	}

	static Stream<Arguments> sheetActions() {
		return Stream.of(
				Arguments.of(json(post("/characters/{id}/healing", CHARACTER), "{ \"amount\": 5 }"), "heal"),
				Arguments.of(json(put("/characters/{id}/temporary-hp", CHARACTER), "{ \"amount\": 0 }"), "tempHp"),
				Arguments.of(json(post("/characters/{id}/death-saves", CHARACTER), "{ \"roll\": 20 }"), "deathSave"),
				Arguments.of(post("/characters/{id}/stabilize", CHARACTER), "stabilize"),
				Arguments.of(post("/characters/{id}/revive", CHARACTER), "revive"),
				Arguments.of(json(put("/characters/{id}/exhaustion", CHARACTER), "{ \"level\": 6 }"), "exhaustion"),
				Arguments.of(put("/characters/{id}/conditions/{c}", CHARACTER, "PRONE"), "addCondition"),
				Arguments.of(delete("/characters/{id}/conditions/{c}", CHARACTER, "PRONE"), "removeCondition"),
				Arguments.of(delete("/characters/{id}/concentration", CHARACTER), "endConcentration"),
				Arguments.of(json(put("/characters/{id}/custom-features/{f}/uses-spent", CHARACTER, FEATURE),
						"{ \"usesSpent\": 2 }"), "usesSpent"),
				Arguments.of(json(post("/characters/{id}/short-rest", CHARACTER), "{ \"hitDiceRolls\": [3, 12] }"),
						"shortRest"),
				Arguments.of(post("/characters/{id}/long-rest", CHARACTER), "longRest"));
	}

	@ParameterizedTest(name = "{1}")
	@MethodSource("sheetActions")
	void sheetActionsReturnTheUpdatedSheet(MockHttpServletRequestBuilder request, String action) throws Exception {
		given(combatService.heal(CHARACTER, 5, USER)).willReturn(SHEET);
		given(combatService.setTemporaryHp(CHARACTER, 0, USER)).willReturn(SHEET);
		given(combatService.rollDeathSave(CHARACTER, 20, USER)).willReturn(SHEET);
		given(combatService.stabilize(CHARACTER, USER)).willReturn(SHEET);
		given(combatService.revive(CHARACTER, USER)).willReturn(SHEET);
		given(combatService.setExhaustion(CHARACTER, 6, USER)).willReturn(SHEET);
		given(combatService.addCondition(CHARACTER, Condition.PRONE, USER)).willReturn(SHEET);
		given(combatService.removeCondition(CHARACTER, Condition.PRONE, USER)).willReturn(SHEET);
		given(combatService.endConcentration(CHARACTER, USER)).willReturn(SHEET);
		given(combatService.setCustomFeatureUsesSpent(CHARACTER, FEATURE, 2, USER)).willReturn(SHEET);
		given(combatService.shortRest(eq(CHARACTER),
				argThat(rest -> rest.getHitDiceRolls().equals(List.of(3, 12)) && rest.getSlotRecovery().isEmpty()),
				eq(USER))).willReturn(SHEET);
		given(combatService.longRest(CHARACTER, USER)).willReturn(SHEET);

		// Only the stub with the exact arguments returns the sheet: a wrong value gives an empty body.
		perform(request)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(CHARACTER.toString()))
				.andExpect(jsonPath("$.version").value(3));
	}

	// ---------- 400 ----------

	private static final String USES_SPENT = "/custom-features/" + FEATURE + "/uses-spent";

	static Stream<Arguments> invalidBodies() {
		return Stream.of(
				Arguments.of("/damage", "{ \"amount\": 0, \"damageType\": \"FIRE\" }", "amount"),
				Arguments.of("/damage", "{ \"amount\": 10000, \"damageType\": \"FIRE\" }", "amount"),
				Arguments.of("/damage", "{ \"amount\": 5 }", "damageType"),
				Arguments.of("/damage", "{ \"amount\": 5, \"damageType\": \"HOLY\" }", "damageType"),
				Arguments.of("/damage", "{ \"amount\": 5, \"damageType\": \"FIRE\", \"source\": \"x\" }", "source"),
				Arguments.of("/healing", "{ \"amount\": 0 }", "amount"),
				Arguments.of("/healing", "{ }", "amount"),
				Arguments.of("/temporary-hp", "{ \"amount\": -1 }", "amount"),
				Arguments.of("/death-saves", "{ \"roll\": 0 }", "roll"),
				Arguments.of("/death-saves", "{ \"roll\": 21 }", "roll"),
				Arguments.of("/exhaustion", "{ \"level\": 7 }", "level"),
				Arguments.of(USES_SPENT, "{ \"usesSpent\": -1 }", "usesSpent"),
				Arguments.of(USES_SPENT, "{ }", "usesSpent"),
				Arguments.of("/short-rest", "{ }", "hitDiceRolls"),
				Arguments.of("/short-rest", "{ \"hitDiceRolls\": [3, 0] }", "hitDiceRolls[1]"),
				Arguments.of("/short-rest", "{ \"hitDiceRolls\": [13] }", "hitDiceRolls[0]"),
				Arguments.of("/short-rest", "{ \"hitDiceRolls\": " + Collections.nCopies(21, 1) + " }",
						"hitDiceRolls"),
				Arguments.of("/short-rest",
						"{ \"hitDiceRolls\": [], \"slotRecovery\": [{ \"level\": 6, \"count\": 1 }] }",
						"slotRecovery[0].level"));
	}

	@ParameterizedTest(name = "{0} {1}")
	@MethodSource("invalidBodies")
	void invalidBodyReturns400OnTheField(String path, String body, String field) throws Exception {
		MockHttpServletRequestBuilder request = List.of("/temporary-hp", "/exhaustion", USES_SPENT).contains(path)
				? put("/characters/{id}" + path, CHARACTER)
				: post("/characters/{id}" + path, CHARACTER);

		expectProblem(perform(json(request, body)), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains(field)));
		verifyNoInteractions(combatService);
	}

	@Test
	void unknownConditionReturns400OnThePathParameter() throws Exception {
		expectProblem(perform(put("/characters/{id}/conditions/{c}", CHARACTER, "SLEEPY")), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains("condition")));
		verifyNoInteractions(combatService);
	}

	@Test
	void relentlessEnduranceNotAvailableReturns400() throws Exception {
		given(combatService.takeDamage(any(), any(), any())).willThrow(new InvalidCharacterException(List.of(
				new InvalidField("useRelentlessEndurance", "not available"))));

		expectProblem(perform(json(post("/characters/{id}/damage", CHARACTER),
				"{ \"amount\": 5, \"damageType\": \"FIRE\", \"useRelentlessEndurance\": true }")), 400)
				.andExpect(jsonPath("$.errors[0].field").value("useRelentlessEndurance"));
	}

	// ---------- 401 ----------

	static Stream<MockHttpServletRequestBuilder> allEndpoints() {
		return Stream.concat(sheetActions().map(arguments -> (MockHttpServletRequestBuilder) arguments.get()[0]),
				Stream.of(json(post("/characters/{id}/damage", CHARACTER), "{ \"amount\": 5, \"damageType\": \"FIRE\" }")));
	}

	@ParameterizedTest
	@MethodSource("allEndpoints")
	void everyEndpointRequiresAToken(MockHttpServletRequestBuilder request) throws Exception {
		expectProblem(mockMvc.perform(request), 401);

		verifyNoInteractions(combatService);
	}

	// ---------- 403 / 404 / 422 ----------

	@Test
	void unreadableCharacterReturns404() throws Exception {
		given(combatService.heal(any(), any(Integer.class), any())).willThrow(new CharacterNotFoundException());

		expectProblem(perform(json(post("/characters/{id}/healing", CHARACTER), "{ \"amount\": 5 }")), 404)
				.andExpect(jsonPath("$.detail").value("Character not found"));
	}

	@Test
	void customFeatureOfAnotherCharacterReturns404() throws Exception {
		given(combatService.setCustomFeatureUsesSpent(any(), any(), any(Integer.class), any()))
				.willThrow(new CustomFeatureNotFoundException());

		expectProblem(perform(json(put("/characters/{id}/custom-features/{f}/uses-spent", CHARACTER, FEATURE),
				"{ \"usesSpent\": 1 }")), 404)
				.andExpect(jsonPath("$.detail").value("Custom feature not found"));
	}

	@Test
	void someoneElsesCharacterReturns403() throws Exception {
		given(combatService.stabilize(any(), any())).willThrow(new AccessDeniedException("internal detail"));

		expectProblem(perform(post("/characters/{id}/stabilize", CHARACTER)), 403)
				.andExpect(jsonPath("$.detail").value("You are not allowed to perform this action"));
	}

	@Test
	void ruleViolationReturns422WithTheReason() throws Exception {
		given(combatService.heal(any(), any(Integer.class), any()))
				.willThrow(new RuleViolationException("A dead character cannot be healed"));

		expectProblem(perform(json(post("/characters/{id}/healing", CHARACTER), "{ \"amount\": 5 }")), 422)
				.andExpect(jsonPath("$.detail").value("A dead character cannot be healed"));
	}

	// ---------- spell casts ----------

	@Test
	void spellCastReturnsTheSheetAndTheEffect() throws Exception {
		SpellEffect effect = new SpellEffect()
				.castLevel(3)
				.attack(null)
				.attackBonus(null)
				.saveAbility(it.lorenzoscarpa.dnd.api.model.AbilityKey.DEX)
				.saveDc(14)
				.damage(List.of(new SpellDamage(new DiceRoll().count(8).die(it.lorenzoscarpa.dnd.api.model.Die.D6)
						.bonus(0), it.lorenzoscarpa.dnd.api.model.DamageType.FIRE)))
				.healing(null);
		given(combatService.castSpell(eq(CHARACTER), argThat(request -> request.getSpell().equals("fireball")
				&& request.getMethod() == CastMethod.SLOT && request.getSlotLevel() == 3), eq(USER)))
				.willReturn(new SpellCastResult(SHEET, effect, null));

		perform(json(post("/characters/{id}/spell-casts", CHARACTER),
				"{ \"spell\": \"fireball\", \"method\": \"SLOT\", \"slotLevel\": 3 }"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.character.version").value(3))
				.andExpect(jsonPath("$.effect.castLevel").value(3))
				.andExpect(jsonPath("$.effect.attack").value(nullValue()))
				.andExpect(jsonPath("$.effect.attackBonus").value(nullValue()))
				.andExpect(jsonPath("$.effect.saveAbility").value("DEX"))
				.andExpect(jsonPath("$.effect.saveDc").value(14))
				.andExpect(jsonPath("$.effect.damage[0].roll.count").value(8))
				.andExpect(jsonPath("$.effect.damage[0].roll.die").value("D6"))
				.andExpect(jsonPath("$.effect.damage[0].damageType").value("FIRE"))
				.andExpect(jsonPath("$.effect.healing").value(nullValue()));
	}

	static Stream<Arguments> invalidSpellCasts() {
		return Stream.of(
				Arguments.of("{ \"method\": \"CANTRIP\" }", "spell"),
				Arguments.of("{ \"spell\": \"fire-bolt\" }", "method"),
				Arguments.of("{ \"spell\": \"fire-bolt\", \"method\": \"PRAYER\" }", "method"),
				Arguments.of("{ \"spell\": \"fireball\", \"method\": \"SLOT\", \"slotLevel\": 0 }", "slotLevel"),
				Arguments.of("{ \"spell\": \"fireball\", \"method\": \"SLOT\", \"slotLevel\": 10 }", "slotLevel"),
				Arguments.of("{ \"spell\": \"fire-bolt\", \"method\": \"CANTRIP\", \"target\": \"orc\" }", "target"));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("invalidSpellCasts")
	void invalidSpellCastReturns400OnTheField(String body, String field) throws Exception {
		expectProblem(perform(json(post("/characters/{id}/spell-casts", CHARACTER), body)), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains(field)));
		verifyNoInteractions(combatService);
	}

	@Test
	void spellCastRequiresAToken() throws Exception {
		expectProblem(mockMvc.perform(json(post("/characters/{id}/spell-casts", CHARACTER),
				"{ \"spell\": \"fire-bolt\", \"method\": \"CANTRIP\" }")), 401);
		verifyNoInteractions(combatService);
	}

	@Test
	void spellCastRuleViolationReturns422() throws Exception {
		given(combatService.castSpell(any(), any(), any()))
				.willThrow(new RuleViolationException("No level 3 spell slots left: 2 of 2 used"));

		expectProblem(perform(json(post("/characters/{id}/spell-casts", CHARACTER),
				"{ \"spell\": \"fireball\", \"method\": \"SLOT\", \"slotLevel\": 3 }")), 422)
				.andExpect(jsonPath("$.detail").value("No level 3 spell slots left: 2 of 2 used"));
	}

	// ---------- automated features (contract only, docs/api.yaml) ----------

	static Stream<MockHttpServletRequestBuilder> featureEndpoints() {
		return Stream.of(
				json(post("/characters/{id}/feature-uses", CHARACTER), "{ \"feature\": \"second-wind\", \"roll\": 7 }"),
				delete("/characters/{id}/active-effects/{effect}", CHARACTER, "RAGE"),
				json(put("/characters/{id}/resources/{resource}/uses-spent", CHARACTER, "KI"), "{ \"usesSpent\": 2 }"));
	}

	@Test
	void useFeatureReturnsTheSheetAndTheEffect() throws Exception {
		given(combatService.useFeature(CHARACTER, new FeatureUseRequest("second-wind").roll(7), USER))
				.willReturn(new FeatureUseResult(SHEET, new FeatureEffect(null, null, null, 12)));

		perform(json(post("/characters/{id}/feature-uses", CHARACTER), "{ \"feature\": \"second-wind\", \"roll\": 7 }"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.character.id").value(CHARACTER.toString()))
				.andExpect(jsonPath("$.effect.hpHealed").value(12))
				.andExpect(jsonPath("$.effect.damage").value(nullValue()));
	}

	@Test
	void featureTheCharacterDoesNotHaveReturns404() throws Exception {
		given(combatService.useFeature(CHARACTER, new FeatureUseRequest("rage"), USER))
				.willThrow(new FeatureNotFoundException("rage"));

		expectProblem(perform(json(post("/characters/{id}/feature-uses", CHARACTER), "{ \"feature\": \"rage\" }")), 404)
				.andExpect(jsonPath("$.detail").value("The character has no feature rage"));
	}

	@Test
	void featureFieldsOfTheWrongFeatureReturn400() throws Exception {
		given(combatService.useFeature(CHARACTER, new FeatureUseRequest("rage").roll(3), USER))
				.willThrow(new InvalidCharacterException(List.of(
						new InvalidField("roll", "is not used by rage: must be absent"))));

		expectProblem(perform(json(post("/characters/{id}/feature-uses", CHARACTER),
				"{ \"feature\": \"rage\", \"roll\": 3 }")), 400)
				.andExpect(jsonPath("$.errors[0].field").value("roll"))
				.andExpect(jsonPath("$.errors[0].message").value("is not used by rage: must be absent"));
	}

	@Test
	void featureRuleViolationReturns422() throws Exception {
		given(combatService.useFeature(CHARACTER, new FeatureUseRequest("rage"), USER))
				.willThrow(new RuleViolationException("RAGE is already active"));

		expectProblem(perform(json(post("/characters/{id}/feature-uses", CHARACTER), "{ \"feature\": \"rage\" }")), 422)
				.andExpect(jsonPath("$.detail").value("RAGE is already active"));
	}

	@Test
	void endActiveEffectReturnsTheSheet() throws Exception {
		given(combatService.endActiveEffect(CHARACTER, "RAGE", USER)).willReturn(SHEET);

		perform(delete("/characters/{id}/active-effects/{effect}", CHARACTER, "RAGE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(CHARACTER.toString()));
	}

	@Test
	void setResourceUsesSpentReturnsTheSheet() throws Exception {
		given(combatService.setResourceUsesSpent(CHARACTER, "KI", 2, USER)).willReturn(SHEET);

		perform(json(put("/characters/{id}/resources/{resource}/uses-spent", CHARACTER, "KI"), "{ \"usesSpent\": 2 }"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(CHARACTER.toString()));
	}

	@Test
	void resourceTheCharacterDoesNotHaveReturns404() throws Exception {
		given(combatService.setResourceUsesSpent(CHARACTER, "KI", 2, USER))
				.willThrow(new ResourceNotFoundException("KI"));

		expectProblem(perform(json(put("/characters/{id}/resources/{resource}/uses-spent", CHARACTER, "KI"),
				"{ \"usesSpent\": 2 }")), 404)
				.andExpect(jsonPath("$.detail").value("The character has no resource KI"));
	}

	@ParameterizedTest
	@MethodSource("featureEndpoints")
	void featureEndpointsRequireAToken(MockHttpServletRequestBuilder request) throws Exception {
		expectProblem(mockMvc.perform(request), 401);

		verifyNoInteractions(combatService);
	}

	static Stream<Arguments> invalidFeatureBodies() {
		return Stream.of(
				Arguments.of(post("/characters/{id}/feature-uses", CHARACTER), "{ }", "feature"),
				Arguments.of(post("/characters/{id}/feature-uses", CHARACTER), "{ \"feature\": \"Rage\" }", "feature"),
				Arguments.of(post("/characters/{id}/feature-uses", CHARACTER),
						"{ \"feature\": \"second-wind\", \"roll\": 21 }", "roll"),
				Arguments.of(post("/characters/{id}/feature-uses", CHARACTER),
						"{ \"feature\": \"divine-smite\", \"slotLevel\": 10 }", "slotLevel"),
				Arguments.of(post("/characters/{id}/feature-uses", CHARACTER),
						"{ \"feature\": \"lay-on-hands\", \"amount\": 0 }", "amount"),
				Arguments.of(post("/characters/{id}/feature-uses", CHARACTER),
						"{ \"feature\": \"rage\", \"target\": \"orc\" }", "target"),
				Arguments.of(put("/characters/{id}/resources/{resource}/uses-spent", CHARACTER, "KI"),
						"{ \"usesSpent\": -1 }", "usesSpent"),
				Arguments.of(post("/characters/{id}/damage", CHARACTER),
						"{ \"amount\": 5, \"damageType\": \"FIRE\", \"relentlessRageSave\": 51 }", "relentlessRageSave"),
				Arguments.of(post("/characters/{id}/short-rest", CHARACTER),
						"{ \"hitDiceRolls\": [], \"songOfRestRoll\": 13 }", "songOfRestRoll"),
				Arguments.of(post("/characters/{id}/short-rest", CHARACTER),
						"{ \"hitDiceRolls\": [], \"fiendishResilience\": \"HOLY\" }", "fiendishResilience"),
				Arguments.of(post("/characters/{id}/long-rest", CHARACTER), "{ \"fiendishResilience\": \"HOLY\" }",
						"fiendishResilience"),
				Arguments.of(post("/characters/{id}/long-rest", CHARACTER), "{ \"hours\": 8 }", "hours"),
				Arguments.of(post("/characters/{id}/spell-casts", CHARACTER),
						"{ \"spell\": \"fire-bolt\", \"method\": \"CANTRIP\", \"metamagic\": "
								+ java.util.stream.IntStream.rangeClosed(1, 9).mapToObj(i -> "\"option-" + i + "\"").toList()
								+ " }", "metamagic"),
				Arguments.of(post("/characters/{id}/spell-casts", CHARACTER),
						"{ \"spell\": \"fire-bolt\", \"method\": \"FEATURE\", \"feature\": \"Pact\" }", "feature"));
	}

	@ParameterizedTest(name = "{1}")
	@MethodSource("invalidFeatureBodies")
	void invalidFeatureFieldsReturn400OnTheField(MockHttpServletRequestBuilder request, String body, String field)
			throws Exception {
		expectProblem(perform(json(request, body)), 400)
				.andExpect(jsonPath("$.errors[*].field").value(contains(field)));
		verifyNoInteractions(combatService);
	}

	@Test
	void longRestWithABodyPassesTheChoiceToTheService() throws Exception {
		given(combatService.longRest(eq(CHARACTER),
				argThat(rest -> rest.getFiendishResilience() == it.lorenzoscarpa.dnd.api.model.DamageType.FIRE),
				eq(USER))).willReturn(SHEET);

		perform(json(post("/characters/{id}/long-rest", CHARACTER), "{ \"fiendishResilience\": \"FIRE\" }"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(CHARACTER.toString()));
	}

	// ---------- helpers ----------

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
