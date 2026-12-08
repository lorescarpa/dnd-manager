package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * PUT replaces the whole sheet, so an omitted field must be rejected, never read as "empty":
 * omitting the inventory would otherwise delete it.
 *
 * <p>@NotNull alone is not enough: the generated DTO initializes its collections as empty.
 * Jackson builds it through the constructor with the required fields, which sets omitted
 * collections to null. So this test starts from JSON and uses the application's own mapper
 * ({@code @JsonTest} loads Spring Boot's Jackson configuration, without web layer or database).
 */
@JsonTest
class CharacterUpdateRequestTest {

	private static final String VALID_REQUEST = """
			{
			  "name": "Thorin",
			  "race": "DWARF",
			  "subrace": "HILL_DWARF",
			  "characterClass": "FIGHTER",
			  "level": 1,
			  "alignment": "LAWFUL_GOOD",
			  "abilityScores": { "STR": 16, "DEX": 12, "CON": 15, "INT": 10, "WIS": 13, "CHA": 8 },
			  "savingThrowProficiencies": [],
			  "skillProficiencies": [],
			  "skillExpertise": [],
			  "featureChoices": [],
			  "armorClass": 16,
			  "armorWorn": "NONE",
			  "shieldEquipped": false,
			  "speed": 25,
			  "maxHp": 12,
			  "currentHp": 12,
			  "temporaryHp": 0,
			  "inventory": [],
			  "attacks": [],
			  "spells": [],
			  "customFeatures": [],
			  "version": 0
			}
			""";

	@Autowired
	private JsonMapper jsonMapper;

	private static ValidatorFactory validatorFactory;
	private static Validator validator;

	@BeforeAll
	static void createValidator() {
		validatorFactory = Validation.buildDefaultValidatorFactory();
		validator = validatorFactory.getValidator();
	}

	@AfterAll
	static void closeValidator() {
		validatorFactory.close();
	}

	/** Also proves that explicitly empty collections and a missing subclass are accepted. */
	@Test
	void completeRequestIsValid() {
		assertThat(validator.validate(read(validRequest()))).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"name", "race", "characterClass", "level", "alignment", "abilityScores",
			"savingThrowProficiencies", "skillProficiencies", "skillExpertise", "featureChoices", "armorClass",
			"armorWorn", "shieldEquipped", "speed", "maxHp", "currentHp", "temporaryHp", "inventory", "attacks",
			"spells", "customFeatures", "version" })
	void omittedRequiredFieldIsInvalid(String field) {
		ObjectNode request = validRequest();
		request.remove(field);

		assertThat(validator.validate(read(request))).singleElement().satisfies(violation -> {
			assertThat(violation.getPropertyPath()).hasToString(field);
			assertThat(violation.getConstraintDescriptor().getAnnotation()).isInstanceOf(NotNull.class);
		});
	}

	private ObjectNode validRequest() {
		return (ObjectNode) jsonMapper.readTree(VALID_REQUEST);
	}

	private CharacterUpdateRequest read(ObjectNode request) {
		return jsonMapper.treeToValue(request, CharacterUpdateRequest.class);
	}
}
