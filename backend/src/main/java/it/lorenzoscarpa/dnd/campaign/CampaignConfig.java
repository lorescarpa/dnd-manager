package it.lorenzoscarpa.dnd.campaign;

import java.security.SecureRandom;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class CampaignConfig {

	/**
	 * A bean (not created inside the service) so tests can replace its output. SecureRandom is
	 * thread-safe, so one instance serves all requests.
	 */
	@Bean
	InviteCodeGenerator inviteCodeGenerator() {
		return new InviteCodeGenerator(new SecureRandom());
	}
}
