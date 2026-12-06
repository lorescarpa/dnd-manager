package it.lorenzoscarpa.dnd.campaign;

import java.util.Locale;
import java.util.random.RandomGenerator;

/**
 * Campaign invite codes: 8 characters from A–Z and 0–9 (about 2.8 × 10¹² codes). Only upper case,
 * so a code typed in lower case still works once {@link #normalize normalized}.
 *
 * <p>No Spring and no uniqueness check: the caller retries if the database already has the code.
 * The random source is a parameter, so tests can make the output predictable. In production it
 * must be a {@code SecureRandom}: a predictable code would let anyone join the campaign.
 */
public final class InviteCodeGenerator {

	public static final int LENGTH = 8;

	static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

	private final RandomGenerator random;

	public InviteCodeGenerator(RandomGenerator random) {
		this.random = random;
	}

	public String next() {
		StringBuilder code = new StringBuilder(LENGTH);
		for (int i = 0; i < LENGTH; i++) {
			// nextInt(bound) has no modulo bias: every character is equally likely.
			code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
		}
		return code.toString();
	}

	/** Codes are stored in upper case; ROOT avoids locale rules (e.g. Turkish dotted i). */
	public static String normalize(String code) {
		return code.toUpperCase(Locale.ROOT);
	}
}
