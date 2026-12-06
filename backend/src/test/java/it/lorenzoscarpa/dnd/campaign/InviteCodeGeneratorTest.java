package it.lorenzoscarpa.dnd.campaign;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class InviteCodeGeneratorTest {

	/** The pattern of InviteCode in api.yaml, restricted to what the backend generates. */
	private static final String GENERATED_FORMAT = "^[A-Z0-9]{8}$";

	@Test
	void codesHaveTheContractFormat() {
		InviteCodeGenerator generator = new InviteCodeGenerator(new SecureRandom());

		IntStream.range(0, 1_000).forEach(i -> assertThat(generator.next()).matches(GENERATED_FORMAT));
	}

	/** Seeded Random: the same sequence at every run, so the test cannot fail by chance. */
	@Test
	void everyCharacterOfTheAlphabetCanAppear() {
		InviteCodeGenerator generator = new InviteCodeGenerator(new Random(42));
		Set<Character> seen = new HashSet<>();

		for (int i = 0; i < 1_000; i++) {
			generator.next().chars().forEach(c -> seen.add((char) c));
		}

		assertThat(seen).hasSize(InviteCodeGenerator.ALPHABET.length());
	}

	@Test
	void sameSeedGivesTheSameCodes() {
		assertThat(new InviteCodeGenerator(new Random(7)).next())
				.isEqualTo(new InviteCodeGenerator(new Random(7)).next());
	}

	@Test
	void normalizeConvertsToUpperCase() {
		assertThat(InviteCodeGenerator.normalize("ab12Cd34")).isEqualTo("AB12CD34");
	}
}
