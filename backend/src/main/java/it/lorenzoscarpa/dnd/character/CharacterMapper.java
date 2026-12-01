package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.model.AbilityValues;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.InventoryItem;
import it.lorenzoscarpa.dnd.api.model.InventoryItemRequest;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.ToIntFunction;

/**
 * Converts between API DTOs and character entities, and fills the computed fields of the sheet
 * with {@link CharacterRules}.
 *
 * <p>{@link #toSheet} reads lazy collections, so it must be called inside a transaction.
 *
 * <p>Some API types have the same simple name as the domain ones: for those, the unqualified name
 * is the domain type and the API one is written in full. Enums are converted by name
 * (DomainEnumsTest checks that the names match).
 */
final class CharacterMapper {

	/** The id makes the order stable when two items have the same name. */
	private static final Comparator<InventoryItemEntity> BY_NAME = Comparator
			.comparing(InventoryItemEntity::getName, String.CASE_INSENSITIVE_ORDER)
			.thenComparing(InventoryItemEntity::getId);

	private CharacterMapper() {
	}

	// ---------- requests ----------

	/**
	 * New character, with the defaults of api.yaml for the optional fields. Optional collections
	 * can be null: the client may send an explicit {@code null}.
	 */
	static CharacterEntity toEntity(CharacterCreateRequest request, UUID ownerId) {
		Race race = convert(request.getRace(), Race.class);
		int maxHp = request.getMaxHp();

		CharacterEntity entity = new CharacterEntity(ownerId);
		entity.setName(request.getName());
		entity.setRace(race);
		entity.setCharacterClass(convert(request.getCharacterClass(), CharacterClass.class));
		entity.setSubclass(request.getSubclass());
		entity.setLevel(Objects.requireNonNullElse(request.getLevel(), 1));
		entity.setAlignment(convert(request.getAlignment(), Alignment.class));
		entity.setAbilityScores(toDomain(request.getAbilityScores()));
		entity.replaceSavingThrowProficiencies(
				convertAll(Objects.requireNonNullElse(request.getSavingThrowProficiencies(), Set.of()), AbilityKey.class));
		entity.replaceSkillProficiencies(
				convertAll(Objects.requireNonNullElse(request.getSkillProficiencies(), Set.of()), SkillKey.class));
		entity.setArmorClass(request.getArmorClass());
		entity.setSpeed(Objects.requireNonNullElse(request.getSpeed(), race.baseSpeed()));
		entity.setMaxHp(maxHp);
		entity.setCurrentHp(Objects.requireNonNullElse(request.getCurrentHp(), maxHp));
		entity.setTemporaryHp(Objects.requireNonNullElse(request.getTemporaryHp(), 0));
		entity.replaceInventory(toItems(Objects.requireNonNullElse(request.getInventory(), List.of())));
		return entity;
	}

	/**
	 * Replaces every editable field. No defaults: all fields except subclass are required.
	 * Owner, campaign and version are never taken from the request.
	 */
	static void update(CharacterEntity entity, CharacterUpdateRequest request) {
		entity.setName(request.getName());
		entity.setRace(convert(request.getRace(), Race.class));
		entity.setCharacterClass(convert(request.getCharacterClass(), CharacterClass.class));
		entity.setSubclass(request.getSubclass());
		entity.setLevel(request.getLevel());
		entity.setAlignment(convert(request.getAlignment(), Alignment.class));
		entity.setAbilityScores(toDomain(request.getAbilityScores()));
		entity.replaceSavingThrowProficiencies(convertAll(request.getSavingThrowProficiencies(), AbilityKey.class));
		entity.replaceSkillProficiencies(convertAll(request.getSkillProficiencies(), SkillKey.class));
		entity.setArmorClass(request.getArmorClass());
		entity.setSpeed(request.getSpeed());
		entity.setMaxHp(request.getMaxHp());
		entity.setCurrentHp(request.getCurrentHp());
		entity.setTemporaryHp(request.getTemporaryHp());
		entity.replaceInventory(toItems(request.getInventory()));
	}

	// ---------- responses ----------

	static it.lorenzoscarpa.dnd.api.model.CharacterSummary toSummary(CharacterSummary summary) {
		return new it.lorenzoscarpa.dnd.api.model.CharacterSummary(
				summary.id(),
				summary.name(),
				convert(summary.race(), it.lorenzoscarpa.dnd.api.model.Race.class),
				convert(summary.characterClass(), it.lorenzoscarpa.dnd.api.model.CharacterClass.class),
				summary.level(),
				summary.campaignId());
	}

	/** The entity must already be flushed: id, version and timestamps are set by then. */
	static CharacterSheet toSheet(CharacterEntity entity) {
		AbilityScores scores = entity.getAbilityScores();
		Set<AbilityKey> savingThrows = entity.getSavingThrowProficiencies();
		Set<SkillKey> skills = entity.getSkillProficiencies();
		int proficiencyBonus = CharacterRules.proficiencyBonus(entity.getLevel());

		// Named setters: the 27-argument constructor would make it easy to swap two ints.
		return new CharacterSheet()
				.id(entity.getId())
				.ownerId(entity.getOwnerId())
				.campaignId(entity.getCampaignId())
				.name(entity.getName())
				.race(convert(entity.getRace(), it.lorenzoscarpa.dnd.api.model.Race.class))
				.characterClass(convert(entity.getCharacterClass(),
						it.lorenzoscarpa.dnd.api.model.CharacterClass.class))
				.subclass(entity.getSubclass())
				.level(entity.getLevel())
				.alignment(convert(entity.getAlignment(), it.lorenzoscarpa.dnd.api.model.Alignment.class))
				.abilityScores(toDto(scores))
				.savingThrowProficiencies(convertAll(savingThrows, it.lorenzoscarpa.dnd.api.model.AbilityKey.class))
				.skillProficiencies(convertAll(skills, it.lorenzoscarpa.dnd.api.model.SkillKey.class))
				.armorClass(entity.getArmorClass())
				.speed(entity.getSpeed())
				.maxHp(entity.getMaxHp())
				.currentHp(entity.getCurrentHp())
				.temporaryHp(entity.getTemporaryHp())
				.inventory(toDtos(entity.getInventory()))
				.version(Math.toIntExact(entity.getVersion()))
				.createdAt(entity.getCreatedAt().atOffset(ZoneOffset.UTC))
				.updatedAt(entity.getUpdatedAt().atOffset(ZoneOffset.UTC))
				.abilityModifiers(abilityValues(ability -> CharacterRules.abilityModifier(scores.score(ability))))
				.proficiencyBonus(proficiencyBonus)
				.initiative(CharacterRules.initiative(scores))
				.savingThrows(abilityValues(ability -> CharacterRules.savingThrow(
						CharacterRules.abilityModifier(scores.score(ability)),
						savingThrows.contains(ability),
						proficiencyBonus)))
				.skills(skillValues(scores, skills, proficiencyBonus))
				.passivePerception(CharacterRules.passivePerception(scores, entity.getLevel(), skills));
	}

	// ---------- helpers ----------

	private static AbilityScores toDomain(it.lorenzoscarpa.dnd.api.model.AbilityScores dto) {
		return new AbilityScores(
				dto.getSTR(), dto.getDEX(), dto.getCON(), dto.getINT(), dto.getWIS(), dto.getCHA());
	}

	private static it.lorenzoscarpa.dnd.api.model.AbilityScores toDto(AbilityScores scores) {
		return new it.lorenzoscarpa.dnd.api.model.AbilityScores(
				scores.strength(), scores.dexterity(), scores.constitution(),
				scores.intelligence(), scores.wisdom(), scores.charisma());
	}

	private static AbilityValues abilityValues(ToIntFunction<AbilityKey> value) {
		return new AbilityValues(
				value.applyAsInt(AbilityKey.STR),
				value.applyAsInt(AbilityKey.DEX),
				value.applyAsInt(AbilityKey.CON),
				value.applyAsInt(AbilityKey.INT),
				value.applyAsInt(AbilityKey.WIS),
				value.applyAsInt(AbilityKey.CHA));
	}

	private static Map<String, Integer> skillValues(AbilityScores scores, Set<SkillKey> proficiencies,
			int proficiencyBonus) {
		Map<String, Integer> values = new LinkedHashMap<>(); // keeps the enum order in the JSON
		for (SkillKey skill : SkillKey.values()) {
			values.put(skill.name(), CharacterRules.skill(
					CharacterRules.abilityModifier(scores.score(skill.ability())),
					proficiencies.contains(skill),
					proficiencyBonus));
		}
		return values;
	}

	private static List<InventoryItemEntity> toItems(List<InventoryItemRequest> items) {
		return items.stream()
				.map(item -> new InventoryItemEntity(item.getName(), item.getQuantity(), item.getNotes()))
				.toList();
	}

	/**
	 * Sorted here too: @OrderBy only applies when the list is loaded from the database, while
	 * after a create or update it is still in the order sent by the client.
	 */
	private static List<InventoryItem> toDtos(List<InventoryItemEntity> items) {
		return items.stream()
				.sorted(BY_NAME)
				.map(item -> new InventoryItem(item.getId(), item.getName(), item.getQuantity(), item.getNotes()))
				.toList();
	}

	private static <T extends Enum<T>> T convert(Enum<?> source, Class<T> target) {
		return Enum.valueOf(target, source.name());
	}

	/** Sorted in enum order: the entity stores sets, which have no order of their own. */
	private static <T extends Enum<T>> List<T> convertAll(Collection<? extends Enum<?>> source, Class<T> target) {
		return source.stream().map(value -> convert(value, target)).sorted().toList();
	}
}
