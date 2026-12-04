package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.user.UserNotFoundException;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Character use cases and their permissions (see the table in docs/domain.md).
 *
 * <p>{@code userId} is always the authenticated user. Users who cannot read a character get
 * {@link CharacterNotFoundException} (404); users who can read it but do not own it get
 * {@link AccessDeniedException} (403) when they try to change it.
 */
@Service
public class CharacterService {

	private final CharacterRepository characterRepository;
	private final UserRepository userRepository;

	CharacterService(CharacterRepository characterRepository, UserRepository userRepository) {
		this.characterRepository = characterRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public List<it.lorenzoscarpa.dnd.api.model.CharacterSummary> listOwnedBy(UUID userId) {
		return characterRepository.findSummariesByOwnerId(userId).stream()
				.map(CharacterMapper::toSummary)
				.toList();
	}

	@Transactional
	public CharacterSheet create(CharacterCreateRequest request, UUID userId) {
		// The token can outlive its user: without this check the foreign key would fail (500).
		if (!userRepository.existsById(userId)) {
			throw new UserNotFoundException(userId);
		}
		CharacterEntity character = CharacterMapper.toEntity(request, userId);
		requireValidHp(character.getCurrentHp(), character.getMaxHp()); // after the defaults
		return CharacterMapper.toSheet(characterRepository.saveAndFlush(character));
	}

	@Transactional(readOnly = true)
	public CharacterSheet get(UUID characterId, UUID userId) {
		return CharacterMapper.toSheet(findReadable(characterId, userId));
	}

	@Transactional
	public CharacterSheet update(UUID characterId, CharacterUpdateRequest request, UUID userId) {
		CharacterEntity character = findOwned(characterId, userId);
		requireValidHp(request.getCurrentHp(), request.getMaxHp());

		// Change made before this transaction: we have just loaded the latest version, so @Version
		// alone would not notice that the client started from an older one.
		if (character.getVersion() != request.getVersion().longValue()) {
			throw new CharacterVersionConflictException();
		}
		CharacterMapper.update(character, request);
		try {
			// Change made during this transaction: @Version detects it when the UPDATE runs.
			// Flushing now (not at commit) lets us catch it here, and gives the response the new
			// version and updatedAt.
			characterRepository.saveAndFlush(character);
		} catch (OptimisticLockingFailureException e) {
			throw new CharacterVersionConflictException();
		}
		return CharacterMapper.toSheet(character);
	}

	/** Child rows are deleted too; the campaign link is a column of the character itself. */
	@Transactional
	public void delete(UUID characterId, UUID userId) {
		characterRepository.delete(findOwned(characterId, userId));
		try {
			// @Version also protects the DELETE: it fails if another transaction has changed or
			// deleted the character since we loaded it. Flush now to catch it here, as in update.
			characterRepository.flush();
		} catch (OptimisticLockingFailureException e) {
			throw new CharacterVersionConflictException();
		}
	}

	private CharacterEntity findReadable(UUID characterId, UUID userId) {
		if (!characterRepository.isReadableBy(characterId, userId)) {
			throw new CharacterNotFoundException();
		}
		return characterRepository.findById(characterId).orElseThrow(CharacterNotFoundException::new);
	}

	/** Checks read access first, so a 403 is only given to users who can already see the character. */
	private CharacterEntity findOwned(UUID characterId, UUID userId) {
		CharacterEntity character = findReadable(characterId, userId);
		if (!character.getOwnerId().equals(userId)) {
			throw new AccessDeniedException("Only the owner can change a character");
		}
		return character;
	}

	private static void requireValidHp(int currentHp, int maxHp) {
		if (currentHp > maxHp) {
			throw new CurrentHpExceedsMaxHpException();
		}
	}
}
