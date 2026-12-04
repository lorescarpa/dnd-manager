package it.lorenzoscarpa.dnd.common.json;

import com.fasterxml.jackson.annotation.Nulls;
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
}
