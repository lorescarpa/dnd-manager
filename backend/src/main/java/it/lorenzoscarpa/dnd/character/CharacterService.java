package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.CustomFeatureRequest;
import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import it.lorenzoscarpa.dnd.srd.SrdCatalog;
import it.lorenzoscarpa.dnd.user.UserNotFoundException;
import it.lorenzoscarpa.dnd.user.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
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
	private final SrdCatalog srdCatalog;
	private final CharacterSpellDataLoader spellDataLoader;
	private final CharacterFeatureDataLoader featureDataLoader;

	CharacterService(CharacterRepository characterRepository, UserRepository userRepository, SrdCatalog srdCatalog,
			CharacterSpellDataLoader spellDataLoader, CharacterFeatureDataLoader featureDataLoader) {
		this.characterRepository = characterRepository;
		this.userRepository = userRepository;
		this.srdCatalog = srdCatalog;
		this.spellDataLoader = spellDataLoader;
		this.featureDataLoader = featureDataLoader;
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
		requireValid(CharacterValidator.checkRequestReferences(customFeatureIds(request.getCustomFeatures()), Set.of()));
		CharacterEntity character = CharacterMapper.toEntity(request, userId);
		// After the defaults: the rules check the character as it will be saved.
		CharacterSpellData spellData = replaceSpellsAndValidate(character,
				CharacterMapper.toFeatureChoices(request.getFeatureChoices()), CharacterMapper.toSpells(request.getSpells()));
		return CharacterMapper.toSheet(characterRepository.saveAndFlush(character), spellData,
				featureDataLoader.load(character));
	}

	@Transactional(readOnly = true)
	public CharacterSheet get(UUID characterId, UUID userId) {
		CharacterEntity character = findReadable(characterId, userId);
		return CharacterMapper.toSheet(character, spellDataLoader.load(character), featureDataLoader.load(character));
	}

	@Transactional
	public CharacterSheet update(UUID characterId, CharacterUpdateRequest request, UUID userId) {
		CharacterEntity character = findOwned(characterId, userId);

		// Change made before this transaction: we have just loaded the latest version, so @Version
		// alone would not notice that the client started from an older one.
		if (character.getVersion() != request.getVersion().longValue()) {
			throw new CharacterVersionConflictException();
		}
		requireValid(CharacterValidator.checkRequestReferences(customFeatureIds(request.getCustomFeatures()),
				character.getCustomFeatures().stream().map(CustomFeatureEntity::getId).collect(Collectors.toSet())));
		CharacterMapper.update(character, request);
		// If this throws, the transaction rolls back and the changes made by update are not saved.
		CharacterSpellData spellData = replaceSpellsAndValidate(character,
				CharacterMapper.toFeatureChoices(request.getFeatureChoices()), CharacterMapper.toSpells(request.getSpells()));
		clampSlots(character, spellData);
		CharacterFeatureData featureData = featureDataLoader.load(character);
		// As the slots: uses spent are counters, so a lower maximum does not make the PUT fail.
		character.replaceResourceUses(ResourceRules.clampUses(character.getResourceUses(), featureData.resources()));
		try {
			// Change made during this transaction: @Version detects it when the UPDATE runs.
			// Flushing now (not at commit) lets us catch it here, and gives the response the new
			// version and updatedAt.
			characterRepository.saveAndFlush(character);
		} catch (OptimisticLockingFailureException e) {
			throw new CharacterVersionConflictException();
		}
		return CharacterMapper.toSheet(character, spellData, featureData);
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

	/**
	 * Sets the spells of the request (with {@code prepared} kept only where it means something),
	 * then checks every rule of the sheet, in one 400: those on the character alone and those that
	 * need the SRD catalog. The feature choices are already in the character, set by the mapper.
	 *
	 * @param featureChoices the choices of the request, in its order (the entity keeps a set)
	 * @param spells         the spells of the request, in its order
	 * @return the catalog data of the spells, for the response
	 */
	private CharacterSpellData replaceSpellsAndValidate(CharacterEntity character, List<FeatureChoice> featureChoices,
			List<CharacterSpell> spells) {
		CharacterClass characterClass = character.getCharacterClass();
		Subclass subclass = character.getSubclass();
		int level = character.getLevel();
		// The catalog says which spells are cantrips, needed to normalize prepared before saving.
		CharacterSpellData spellData = spellDataLoader.load(character, spells.stream().map(CharacterSpell::spell).toList());
		List<CharacterSpell> normalized = SpellRules.normalize(spells, characterClass, spellData.spells());
		character.replaceSpells(normalized);

		List<InvalidField> errors = new ArrayList<>(CharacterValidator.validate(character));
		List<String> weaponKeys = character.getAttacks().stream()
				.map(AttackEntity::getSrdWeapon)
				.filter(Objects::nonNull)
				.toList();
		errors.addAll(CharacterValidator.checkSrdWeapons(character.getAttacks(), srdCatalog.existingWeapons(weaponKeys)));

		Set<String> chosenOptions = featureChoices.stream().map(FeatureChoice::option).collect(Collectors.toSet());
		Set<String> alwaysPrepared = SpellRules.alwaysPrepared(subclass, level, spellData.subclassSpells(), chosenOptions)
				.stream().map(CatalogSpell::key).collect(Collectors.toSet());
		if (!featureChoices.isEmpty()) {
			Set<String> knownSpells = new HashSet<>(alwaysPrepared);
			normalized.forEach(spell -> knownSpells.add(spell.spell()));
			errors.addAll(FeatureChoiceRules.check(featureChoices, characterClass, subclass, level,
					srdCatalog.features(characterClass), knownSpells));
		}
		int spellcastingModifier = characterClass.spellcastingAbility(level)
				.map(ability -> CharacterRules.abilityModifier(character.getAbilityScores().score(ability)))
				.orElse(0);
		// the rituals matter only with Book of Ancient Secrets: no query without it
		Set<String> rituals = chosenOptions.contains(SpellCastRules.BOOK_OF_ANCIENT_SECRETS)
				? srdCatalog.rituals(spellData.spells().keySet())
				: Set.of();
		SpellRules.Extras extras = SpellRules.extras(subclass, level, chosenOptions,
				srdCatalog.levelValues(characterClass, subclass, level), rituals);
		errors.addAll(SpellRules.check(normalized, characterClass, subclass, level, spellcastingModifier,
				spellData.table(), spellData.spells(), spellData.subclassSpells(), alwaysPrepared, extras));
		errors.sort(Comparator.comparing(InvalidField::field));
		requireValid(errors);
		return spellData;
	}

	/**
	 * Slots used above the maximum of the new class and level go back to it (docs/decisions.md):
	 * they are counters, not choices, so they do not make the PUT fail.
	 */
	private static void clampSlots(CharacterEntity character, CharacterSpellData spellData) {
		CharacterClass characterClass = character.getCharacterClass();
		character.setSpellSlotsUsed(SpellSlotRules.clampUsed(character.getSpellSlotsUsed(),
				SpellSlotRules.maxSlots(characterClass, spellData.table(), character.getExtraSpellSlots())));
		character.setPactSlotsUsed(SpellSlotRules.clampPactUsed(character.getPactSlotsUsed(),
				SpellSlotRules.pactSlots(characterClass, spellData.table())));
	}

	private static void requireValid(List<InvalidField> errors) {
		if (!errors.isEmpty()) {
			throw new InvalidCharacterException(errors);
		}
	}

	/** Ids sent for the custom features, null for new ones; the list may be null on create. */
	private static List<UUID> customFeatureIds(List<CustomFeatureRequest> features) {
		return features == null
				? List.of()
				: features.stream().map(CustomFeatureRequest::getId).collect(Collectors.toCollection(ArrayList::new));
	}
}
