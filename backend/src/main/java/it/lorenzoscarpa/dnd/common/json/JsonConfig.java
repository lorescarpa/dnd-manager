package it.lorenzoscarpa.dnd.common.json;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.Nulls;
import it.lorenzoscarpa.dnd.api.model.Campaign;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * JSON settings that application.yaml cannot express. Spring Boot applies every customizer to
 * its own JsonMapper, so the spring.jackson.* properties still work.
 */
@Configuration
public class JsonConfig {

	/**
	 * Rejects null inside collections and maps, e.g. {@code "inventory": [null]}: the contract does
	 * not allow it, but the generated validation does not check it. A null in place of the whole
	 * collection is not affected: @NotNull handles it on required fields.
	 */
	@Bean
	JsonMapperBuilderCustomizer rejectNullElements() {
		return builder -> builder.changeDefaultNullHandling(nulls -> nulls.withContentNulls(Nulls.FAIL));
	}

	/**
	 * Leaves Campaign.inviteCode out of the JSON when it is null: api.yaml says the field is present
	 * only for the DM, and does not allow null. Only this field: other nulls (e.g. description,
	 * campaignId) are required by the contract and must be written.
	 *
	 * <p>A mix-in adds Jackson annotations to a class we cannot edit (the generated DTO): Jackson
	 * reads them as if they were on Campaign itself.
	 */
	@Bean
	JsonMapperBuilderCustomizer omitNullInviteCode() {
		return builder -> builder.addMixIn(Campaign.class, CampaignMixIn.class);
	}

	private abstract static class CampaignMixIn {

		@JsonInclude(JsonInclude.Include.NON_NULL)
		abstract String getInviteCode();
	}
}
