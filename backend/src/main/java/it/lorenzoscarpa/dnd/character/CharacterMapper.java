package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.api.model.AbilityValues;
import it.lorenzoscarpa.dnd.api.model.Attack;
import it.lorenzoscarpa.dnd.api.model.AttackOption;
import it.lorenzoscarpa.dnd.api.model.AttackRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterCreateRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterSheet;
import it.lorenzoscarpa.dnd.api.model.CharacterSpellRequest;
import it.lorenzoscarpa.dnd.api.model.CharacterUpdateRequest;
import it.lorenzoscarpa.dnd.api.model.Concentration;
import it.lorenzoscarpa.dnd.api.model.CustomFeature;
import it.lorenzoscarpa.dnd.api.model.CustomFeatureRequest;
import it.lorenzoscarpa.dnd.api.model.DeathSaves;
import it.lorenzoscarpa.dnd.api.model.Defenses;
import it.lorenzoscarpa.dnd.api.model.DiceRoll;
import it.lorenzoscarpa.dnd.api.model.ExtraDamage;
import it.lorenzoscarpa.dnd.api.model.FeatureEffect;
import it.lorenzoscarpa.dnd.api.model.FeatureState;
import it.lorenzoscarpa.dnd.api.model.InventoryItem;
import it.lorenzoscarpa.dnd.api.model.InventoryItemRequest;
import it.lorenzoscarpa.dnd.api.model.PactMagic;
import it.lorenzoscarpa.dnd.api.model.Resource;
import it.lorenzoscarpa.dnd.api.model.SpellDamage;
import it.lorenzoscarpa.dnd.api.model.SpellEffect;
import it.lorenzoscarpa.dnd.api.model.SpellSlotLevel;
import it.lorenzoscarpa.dnd.api.model.Spellcasting;
import it.lorenzoscarpa.dnd.srd.CatalogSpell;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

/**
 * Converts between API DTOs and character entities, and fills the computed fields of the sheet
 * with {@link CharacterRules}.
 *
 * <p>{@link #toSheet} reads lazy collections, so it must be called inside a transaction.
 *
 * <p>Many API types have the same simple name as the domain ones: for those, the unqualified name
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
	 * can be null: the client may send an explicit {@code null}. The combat state starts at rest
	 * (the entity defaults: nothing spent, no condition).
	 */
	static CharacterEntity toEntity(CharacterCreateRequest request, UUID ownerId) {
		Race race = convert(request.getRace(), Race.class);
		int maxHp = request.getMaxHp();

		CharacterEntity entity = new CharacterEntity(ownerId);
		entity.setName(request.getName());
		entity.setRace(race);
		entity.setSubrace(convertNullable(request.getSubrace(), Subrace.class));
		entity.setDraconicAncestry(convertNullable(request.getDraconicAncestry(), DraconicAncestry.class));
		entity.setCharacterClass(convert(request.getCharacterClass(), CharacterClass.class));
		entity.setSubclass(convertNullable(request.getSubclass(), Subclass.class));
		entity.setCustomSubclassName(request.getCustomSubclassName());
		entity.setLevel(Objects.requireNonNullElse(request.getLevel(), 1));
		entity.setAlignment(convert(request.getAlignment(), Alignment.class));
		entity.setAbilityScores(toDomain(request.getAbilityScores()));
		entity.replaceSavingThrowProficiencies(
				convertAll(orEmpty(request.getSavingThrowProficiencies()), AbilityKey.class));
		entity.replaceSkillProficiencies(convertAll(orEmpty(request.getSkillProficiencies()), SkillKey.class));
		entity.replaceSkillExpertise(convertAll(orEmpty(request.getSkillExpertise()), SkillKey.class));
		entity.replaceFeatureChoices(toFeatureChoices(request.getFeatureChoices()));
		entity.setArmorClass(request.getArmorClass());
		entity.setArmorWorn(request.getArmorWorn() == null
				? ArmorCategory.NONE
				: convert(request.getArmorWorn(), ArmorCategory.class));
		entity.setShieldEquipped(Boolean.TRUE.equals(request.getShieldEquipped()));
		entity.setSpeed(Objects.requireNonNullElse(request.getSpeed(), race.baseSpeed()));
		entity.setMaxHp(maxHp);
		entity.setCurrentHp(Objects.requireNonNullElse(request.getCurrentHp(), maxHp));
		entity.setTemporaryHp(Objects.requireNonNullElse(request.getTemporaryHp(), 0));
		entity.replaceInventory(toItems(orEmpty(request.getInventory())));
		entity.replaceAttacks(toAttacks(orEmpty(request.getAttacks())));
		entity.replaceCustomFeatures(toCustomFeatures(orEmpty(request.getCustomFeatures()), entity));
		return entity;
	}

	/**
	 * Replaces every editable field. No defaults: only subrace, draconic ancestry, subclass and its
	 * custom name are optional (omitted = none). Owner, campaign, version and combat state are
	 * never taken from the request; spent hit dice are only lowered to the new level.
	 */
	static void update(CharacterEntity entity, CharacterUpdateRequest request) {
		entity.setName(request.getName());
		entity.setRace(convert(request.getRace(), Race.class));
		entity.setSubrace(convertNullable(request.getSubrace(), Subrace.class));
		entity.setDraconicAncestry(convertNullable(request.getDraconicAncestry(), DraconicAncestry.class));
		entity.setCharacterClass(convert(request.getCharacterClass(), CharacterClass.class));
		entity.setSubclass(convertNullable(request.getSubclass(), Subclass.class));
		entity.setCustomSubclassName(request.getCustomSubclassName());
		entity.setLevel(request.getLevel());
		entity.setAlignment(convert(request.getAlignment(), Alignment.class));
		entity.setAbilityScores(toDomain(request.getAbilityScores()));
		entity.replaceSavingThrowProficiencies(convertAll(request.getSavingThrowProficiencies(), AbilityKey.class));
		entity.replaceSkillProficiencies(convertAll(request.getSkillProficiencies(), SkillKey.class));
		entity.replaceSkillExpertise(convertAll(request.getSkillExpertise(), SkillKey.class));
		entity.replaceFeatureChoices(toFeatureChoices(request.getFeatureChoices()));
		entity.setArmorClass(request.getArmorClass());
		entity.setArmorWorn(convert(request.getArmorWorn(), ArmorCategory.class));
		entity.setShieldEquipped(request.getShieldEquipped());
		entity.setSpeed(request.getSpeed());
		entity.setMaxHp(request.getMaxHp());
		entity.setCurrentHp(request.getCurrentHp());
		entity.setTemporaryHp(request.getTemporaryHp());
		entity.replaceInventory(toItems(request.getInventory()));
		entity.replaceAttacks(toAttacks(request.getAttacks()));
		entity.replaceCustomFeatures(toCustomFeatures(request.getCustomFeatures(), entity));
		entity.setHitDiceSpent(Math.min(entity.getHitDiceSpent(), request.getLevel()));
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

	/**
	 * The entity must already be flushed: id, version and timestamps are set by then.
	 *
	 * @param spellData   the catalog data of the spells of this character, as saved
	 * @param featureData the resources of the automated features of this character, as saved
	 */
	static CharacterSheet toSheet(CharacterEntity entity, CharacterSpellData spellData,
			CharacterFeatureData featureData) {
		AbilityScores scores = entity.getAbilityScores();
		CharacterClass characterClass = entity.getCharacterClass();
		Subclass subclass = entity.getSubclass();
		int level = entity.getLevel();
		Set<AbilityKey> savingThrows = entity.getSavingThrowProficiencies();
		Set<SkillKey> skills = entity.getSkillProficiencies();
		Set<SkillKey> expertise = entity.getSkillExpertise();
		Set<Condition> conditions = entity.getConditions();
		int proficiencyBonus = CharacterRules.proficiencyBonus(level);
		ToIntFunction<AbilityKey> modifier = ability -> CharacterRules.abilityModifier(scores.score(ability));
		ToIntFunction<AbilityKey> untrainedBonus = ability ->
				CharacterRules.untrainedCheckBonus(ability, characterClass, subclass, level);
		Map<String, Integer> skillValues = skillValues(skills, expertise, proficiencyBonus, modifier, untrainedBonus);
		VitalStatus vitalStatus = CharacterRules.vitalStatus(
				entity.isDead(), entity.getCurrentHp(), entity.getDeathSaveSuccesses());
		PassiveEffects.Owner passive = featureData.passiveOwner(entity);
		int savingThrowBonus = PassiveEffects.savingThrowBonus(passive);
		DamageDefenses defenses = PassiveEffects.defenses(passive);

		// Named setters: the constructor with every argument would make it easy to swap two ints.
		return new CharacterSheet()
				.id(entity.getId())
				.ownerId(entity.getOwnerId())
				.campaignId(entity.getCampaignId())
				.name(entity.getName())
				.race(convert(entity.getRace(), it.lorenzoscarpa.dnd.api.model.Race.class))
				.subrace(convertNullable(entity.getSubrace(), it.lorenzoscarpa.dnd.api.model.Subrace.class))
				.draconicAncestry(convertNullable(entity.getDraconicAncestry(),
						it.lorenzoscarpa.dnd.api.model.DraconicAncestry.class))
				.characterClass(convert(characterClass, it.lorenzoscarpa.dnd.api.model.CharacterClass.class))
				.subclass(convertNullable(subclass, it.lorenzoscarpa.dnd.api.model.Subclass.class))
				.customSubclassName(entity.getCustomSubclassName())
				.level(level)
				.alignment(convert(entity.getAlignment(), it.lorenzoscarpa.dnd.api.model.Alignment.class))
				.abilityScores(toDto(scores))
				.savingThrowProficiencies(convertAll(savingThrows, it.lorenzoscarpa.dnd.api.model.AbilityKey.class))
				.skillProficiencies(convertAll(skills, it.lorenzoscarpa.dnd.api.model.SkillKey.class))
				.skillExpertise(convertAll(expertise, it.lorenzoscarpa.dnd.api.model.SkillKey.class))
				.featureChoices(toChoiceDtos(entity.getFeatureChoices()))
				.armorClass(entity.getArmorClass())
				.armorWorn(convert(entity.getArmorWorn(), it.lorenzoscarpa.dnd.api.model.ArmorCategory.class))
				.shieldEquipped(entity.isShieldEquipped())
				.speed(entity.getSpeed())
				.maxHp(entity.getMaxHp())
				.currentHp(entity.getCurrentHp())
				.temporaryHp(entity.getTemporaryHp())
				.inventory(toItemDtos(entity.getInventory()))
				.attacks(entity.getAttacks().stream().map(CharacterMapper::toDto).toList())
				.spells(toSpellDtos(entity, spellData))
				.customFeatures(entity.getCustomFeatures().stream().map(CharacterMapper::toDto).toList())
				.hitDiceSpent(entity.getHitDiceSpent())
				.exhaustion(entity.getExhaustion())
				.deathSaves(new DeathSaves()
						.successes(entity.getDeathSaveSuccesses())
						.failures(entity.getDeathSaveFailures()))
				.conditions(convertAll(conditions, it.lorenzoscarpa.dnd.api.model.Condition.class))
				.concentration(spellData.concentration()
						.map(spell -> new Concentration(spell.key(), spell.name()))
						.orElse(null))
				.spellSlots(toSlotDtos(entity, spellData))
				.pactMagic(SpellSlotRules.pactSlots(characterClass, spellData.table())
						.map(pact -> new PactMagic(pact.level(), pact.max(), entity.getPactSlotsUsed()))
						.orElse(null))
				.resources(featureData.resources().stream()
						.map(resource -> new Resource(resource.key(), resource.name(), resource.max(),
								entity.resourceUsed(resource.key()),
								convert(resource.recharge(), it.lorenzoscarpa.dnd.api.model.Recharge.class)))
						.toList())
				.activeEffects(entity.getActiveEffects().stream().sorted().toList())
				.version(Math.toIntExact(entity.getVersion()))
				.createdAt(entity.getCreatedAt().atOffset(ZoneOffset.UTC))
				.updatedAt(entity.getUpdatedAt().atOffset(ZoneOffset.UTC))
				.abilityModifiers(abilityValues(modifier))
				.proficiencyBonus(proficiencyBonus)
				.initiative(CharacterRules.initiative(scores, untrainedBonus.applyAsInt(AbilityKey.DEX)))
				.savingThrows(abilityValues(ability -> CharacterRules.savingThrow(modifier.applyAsInt(ability),
						PassiveEffects.savingThrowProficient(passive, ability, savingThrows), proficiencyBonus)
						+ savingThrowBonus))
				.skills(skillValues)
				.passivePerception(CharacterRules.passivePerception(skillValues.get(SkillKey.PERCEPTION.name())))
				.effectiveMaxHp(CharacterRules.effectiveMaxHp(entity.getMaxHp(), entity.getExhaustion()))
				.hitDie(convert(characterClass.hitDie(), it.lorenzoscarpa.dnd.api.model.Die.class))
				.effectiveSpeed(CharacterRules.effectiveSpeed(entity.getSpeed() + PassiveEffects.speedBonus(passive),
						entity.getExhaustion(), conditions, vitalStatus))
				.vitalStatus(convert(vitalStatus, it.lorenzoscarpa.dnd.api.model.VitalStatus.class))
				.spellcasting(characterClass.spellcastingAbility(level)
						.map(ability -> new Spellcasting()
								.ability(convert(ability, it.lorenzoscarpa.dnd.api.model.AbilityKey.class))
								.saveDc(CharacterRules.spellSaveDc(proficiencyBonus, modifier.applyAsInt(ability)))
								.attackBonus(CharacterRules.spellAttackBonus(
										proficiencyBonus, modifier.applyAsInt(ability))))
						.orElse(null))
				.attackOptions(attackOptions(entity, passive, featureData.monkWeapons()))
				.defenses(new Defenses()
						.resistances(convertAll(sorted(defenses.resistances()), it.lorenzoscarpa.dnd.api.model.DamageType.class))
						.immunities(convertAll(sorted(defenses.immunities()), it.lorenzoscarpa.dnd.api.model.DamageType.class))
						.vulnerabilities(convertAll(sorted(defenses.vulnerabilities()),
								it.lorenzoscarpa.dnd.api.model.DamageType.class)))
				.attacksPerAction(PassiveEffects.attacksPerAction(passive))
				.features(toFeatureDtos(entity, spellData, featureData, vitalStatus));
	}

	// ---------- helpers: requests ----------

	private static AbilityScores toDomain(it.lorenzoscarpa.dnd.api.model.AbilityScores dto) {
		return new AbilityScores(
				dto.getSTR(), dto.getDEX(), dto.getCON(), dto.getINT(), dto.getWIS(), dto.getCHA());
	}

	/** In the order of the request (null on create = none), for the index in the error fields. */
	static List<FeatureChoice> toFeatureChoices(Collection<it.lorenzoscarpa.dnd.api.model.FeatureChoice> choices) {
		return choices == null
				? List.of()
				: choices.stream().map(choice -> new FeatureChoice(choice.getFeature(), choice.getOption())).toList();
	}

	/** In the order of the request (null on create = none); {@code prepared} defaults to false. */
	static List<CharacterSpell> toSpells(List<CharacterSpellRequest> spells) {
		return orEmpty(spells).stream()
				.map(spell -> new CharacterSpell(spell.getSpell(), Boolean.TRUE.equals(spell.getPrepared())))
				.toList();
	}

	private static List<InventoryItemEntity> toItems(List<InventoryItemRequest> items) {
		return items.stream()
				.map(item -> new InventoryItemEntity(item.getName(), item.getQuantity(), item.getNotes()))
				.toList();
	}

	private static List<AttackEntity> toAttacks(List<AttackRequest> attacks) {
		return attacks.stream()
				.map(attack -> AttackEntity.builder()
						.name(attack.getName())
						.kind(convert(attack.getKind(), AttackKind.class))
						.ability(convert(attack.getAbility(), AbilityKey.class))
						.proficient(attack.getProficient())
						.damageDiceCount(attack.getDamageDiceCount())
						.damageDie(convert(attack.getDamageDie(), Die.class))
						.versatileDie(convertNullable(attack.getVersatileDie(), Die.class))
						.damageType(convert(attack.getDamageType(), DamageType.class))
						.magicBonus(Objects.requireNonNullElse(attack.getMagicBonus(), 0))
						.properties(convertAll(orEmpty(attack.getProperties()), WeaponProperty.class))
						.normalRange(attack.getNormalRange())
						.longRange(attack.getLongRange())
						.srdWeapon(attack.getSrdWeapon())
						.notes(attack.getNotes())
						.build())
				.toList();
	}

	/**
	 * A request with an id edits that feature of the character (ids are checked by
	 * {@link CharacterValidator#checkRequestReferences} first); one without an id is new.
	 */
	private static List<CustomFeatureEntity> toCustomFeatures(List<CustomFeatureRequest> features,
			CharacterEntity character) {
		List<CustomFeatureEntity> result = new ArrayList<>();
		for (CustomFeatureRequest request : features) {
			String name = request.getName();
			String source = request.getSource();
			int minLevel = Objects.requireNonNullElse(request.getMinLevel(), 1);
			ActionCost actionCost = convert(request.getActionCost(), ActionCost.class);
			Integer maxUses = request.getMaxUses();
			Recharge recharge = convertNullable(request.getRecharge(), Recharge.class);
			String description = request.getDescription();
			if (request.getId() == null) {
				result.add(new CustomFeatureEntity(name, source, minLevel, actionCost, maxUses, recharge, description));
			} else {
				CustomFeatureEntity feature = character.findCustomFeature(request.getId()).orElseThrow();
				feature.edit(name, source, minLevel, actionCost, maxUses, recharge, description);
				result.add(feature);
			}
		}
		return result;
	}

	// ---------- helpers: responses ----------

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

	private static Map<String, Integer> skillValues(Set<SkillKey> proficiencies, Set<SkillKey> expertise,
			int proficiencyBonus, ToIntFunction<AbilityKey> modifier, ToIntFunction<AbilityKey> untrainedBonus) {
		Map<String, Integer> values = new LinkedHashMap<>(); // keeps the enum order in the JSON
		for (SkillKey skill : SkillKey.values()) {
			CharacterRules.Proficiency proficiency = expertise.contains(skill)
					? CharacterRules.Proficiency.EXPERTISE
					: proficiencies.contains(skill)
							? CharacterRules.Proficiency.PROFICIENT
							: CharacterRules.Proficiency.NONE;
			values.put(skill.name(), CharacterRules.skill(
					modifier.applyAsInt(skill.ability()),
					proficiency,
					proficiencyBonus,
					untrainedBonus.applyAsInt(skill.ability())));
		}
		return values;
	}

	/**
	 * Sorted here too: @OrderBy only applies when the list is loaded from the database, while
	 * after a create or update it is still in the order sent by the client.
	 */
	private static List<InventoryItem> toItemDtos(List<InventoryItemEntity> items) {
		return items.stream()
				.sorted(BY_NAME)
				.map(item -> new InventoryItem(item.getId(), item.getName(), item.getQuantity(), item.getNotes()))
				.toList();
	}

	/** Sorted by feature and option: the entity stores a set, which has no order of its own. */
	private static List<it.lorenzoscarpa.dnd.api.model.FeatureChoice> toChoiceDtos(Set<FeatureChoice> choices) {
		return choices.stream()
				.sorted(Comparator.comparing(FeatureChoice::feature).thenComparing(FeatureChoice::option))
				.map(choice -> new it.lorenzoscarpa.dnd.api.model.FeatureChoice(choice.feature(), choice.option()))
				.toList();
	}

	/** Saved spells and those always prepared by the subclass, sorted by level and name. */
	private static List<it.lorenzoscarpa.dnd.api.model.CharacterSpell> toSpellDtos(CharacterEntity entity,
			CharacterSpellData spellData) {
		List<it.lorenzoscarpa.dnd.api.model.CharacterSpell> spells = new ArrayList<>();
		for (CharacterSpell spell : entity.getSpells()) {
			CatalogSpell data = spellData.spells().get(spell.spell()); // present: foreign key to the catalog
			spells.add(spellDto(data, spell.prepared(), false));
		}
		Set<String> chosenOptions = entity.getFeatureChoices().stream()
				.map(FeatureChoice::option)
				.collect(Collectors.toSet());
		for (CatalogSpell data : SpellRules.alwaysPrepared(
				entity.getSubclass(), entity.getLevel(), spellData.subclassSpells(), chosenOptions)) {
			spells.add(spellDto(data, true, true));
		}
		spells.sort(Comparator.comparing(it.lorenzoscarpa.dnd.api.model.CharacterSpell::getLevel)
				.thenComparing(it.lorenzoscarpa.dnd.api.model.CharacterSpell::getName));
		return spells;
	}

	/** The automated features, with their availability from the saved state. */
	private static List<FeatureState> toFeatureDtos(CharacterEntity entity, CharacterSpellData spellData,
			CharacterFeatureData featureData, VitalStatus vitalStatus) {
		List<Integer> maxSlots = SpellSlotRules.maxSlots(entity.getCharacterClass(), spellData.table(),
				entity.getExtraSpellSlots());
		List<Integer> usedSlots = entity.getSpellSlotsUsed();
		boolean freeSpellSlot = false;
		for (int i = 0; i < SpellSlotRules.LEVELS; i++) {
			freeSpellSlot |= usedSlots.get(i) < maxSlots.get(i);
		}
		boolean freePactSlot = SpellSlotRules.pactSlots(entity.getCharacterClass(), spellData.table())
				.map(pact -> entity.getPactSlotsUsed() < pact.max())
				.orElse(false);
		boolean conscious = CharacterFeatureData.conscious(entity);
		FeatureRules.State state = new FeatureRules.State(featureData.resources(), entity.getResourceUses(),
				entity.getActiveEffects(), freeSpellSlot, freePactSlot, conscious);
		return FeatureRules.features(featureData.owner(), featureData.classFeatures(), featureData.traits(), state)
				.stream()
				.map(feature -> new FeatureState()
						.key(feature.key())
						.name(feature.name())
						.kind(convert(feature.kind(), it.lorenzoscarpa.dnd.api.model.FeatureKind.class))
						.cost(convertNullable(feature.cost(), it.lorenzoscarpa.dnd.api.model.ActionCost.class))
						.resource(feature.resource())
						.available(feature.available())
						.dice(feature.dice() == null ? null : toDto(feature.dice()))
						.saveDc(feature.saveDc()))
				.toList();
	}

	/** Only the levels with at least one slot, in level order. */
	private static List<SpellSlotLevel> toSlotDtos(CharacterEntity entity, CharacterSpellData spellData) {
		List<Integer> max = SpellSlotRules.maxSlots(entity.getCharacterClass(), spellData.table(),
				entity.getExtraSpellSlots());
		List<Integer> used = entity.getSpellSlotsUsed();
		List<SpellSlotLevel> slots = new ArrayList<>();
		for (int i = 0; i < SpellSlotRules.LEVELS; i++) {
			if (max.get(i) > 0) {
				slots.add(new SpellSlotLevel(i + 1, max.get(i), used.get(i)));
			}
		}
		return slots;
	}

	private static it.lorenzoscarpa.dnd.api.model.CharacterSpell spellDto(CatalogSpell data, boolean prepared,
			boolean alwaysPrepared) {
		return new it.lorenzoscarpa.dnd.api.model.CharacterSpell()
				.spell(data.key())
				.name(data.name())
				.level(data.level())
				.prepared(prepared)
				.alwaysPrepared(alwaysPrepared);
	}

	private static Attack toDto(AttackEntity attack) {
		return new Attack()
				.id(attack.getId())
				.name(attack.getName())
				.kind(convert(attack.getKind(), it.lorenzoscarpa.dnd.api.model.AttackKind.class))
				.ability(convert(attack.getAbility(), it.lorenzoscarpa.dnd.api.model.AbilityKey.class))
				.proficient(attack.isProficient())
				.damageDiceCount(attack.getDamageDiceCount())
				.damageDie(convert(attack.getDamageDie(), it.lorenzoscarpa.dnd.api.model.Die.class))
				.versatileDie(convertNullable(attack.getVersatileDie(), it.lorenzoscarpa.dnd.api.model.Die.class))
				.damageType(convert(attack.getDamageType(), it.lorenzoscarpa.dnd.api.model.DamageType.class))
				.magicBonus(attack.getMagicBonus())
				.properties(convertAll(attack.getProperties(), it.lorenzoscarpa.dnd.api.model.WeaponProperty.class))
				.normalRange(attack.getNormalRange())
				.longRange(attack.getLongRange())
				.srdWeapon(attack.getSrdWeapon())
				.notes(attack.getNotes());
	}

	private static CustomFeature toDto(CustomFeatureEntity feature) {
		return new CustomFeature()
				.id(feature.getId())
				.name(feature.getName())
				.source(feature.getSource())
				.minLevel(feature.getMinLevel())
				.actionCost(convert(feature.getActionCost(), it.lorenzoscarpa.dnd.api.model.ActionCost.class))
				.maxUses(feature.getMaxUses())
				.recharge(convertNullable(feature.getRecharge(), it.lorenzoscarpa.dnd.api.model.Recharge.class))
				.usesSpent(feature.getUsesSpent())
				.description(feature.getDescription());
	}

	/**
	 * One option per user attack, in their order, then the unarmed strike, with the passive effects
	 * of the features.
	 */
	private static List<AttackOption> attackOptions(CharacterEntity entity, PassiveEffects.Owner passive,
			Set<String> monkWeapons) {
		int criticalRange = CharacterRules.criticalRange(entity.getSubclass(), entity.getLevel());
		List<AttackOption> options = new ArrayList<>();
		for (AttackEntity attack : entity.getAttacks()) {
			PassiveEffects.AttackValues values = PassiveEffects.weaponAttack(passive, new PassiveEffects.Weapon(
					attack.getKind(), attack.getAbility(), attack.isProficient(), attack.getDamageDiceCount(),
					attack.getDamageDie(), attack.getVersatileDie(), attack.getMagicBonus(), attack.getProperties(),
					attack.getSrdWeapon() != null && monkWeapons.contains(attack.getSrdWeapon())));
			options.add(attackOption(values)
					.attackId(attack.getId())
					.name(attack.getName())
					.kind(convert(attack.getKind(), it.lorenzoscarpa.dnd.api.model.AttackKind.class))
					.damageType(convert(attack.getDamageType(), it.lorenzoscarpa.dnd.api.model.DamageType.class))
					.criticalRange(criticalRange)
					.normalRange(attack.getNormalRange())
					.longRange(attack.getLongRange()));
		}
		options.add(attackOption(PassiveEffects.unarmedStrike(passive))
				.attackId(null)
				.name(CharacterRules.UNARMED_STRIKE)
				.kind(it.lorenzoscarpa.dnd.api.model.AttackKind.MELEE)
				.damageType(it.lorenzoscarpa.dnd.api.model.DamageType.BLUDGEONING)
				.criticalRange(criticalRange)
				.normalRange(null)
				.longRange(null));
		return options;
	}

	private static AttackOption attackOption(PassiveEffects.AttackValues values) {
		return new AttackOption()
				.toHitBonus(values.toHitBonus())
				.damage(toDto(values.damage()))
				.versatileDamage(values.versatileDamage() == null ? null : toDto(values.versatileDamage()))
				.criticalExtraDice(values.criticalExtraDice())
				.oncePerTurnDamage(toExtraDtos(values.oncePerTurnDamage()))
				.extraDamage(toExtraDtos(values.extraDamage()))
				.bonusActionDamage(values.bonusActionDamage() == null ? null : toDto(values.bonusActionDamage()));
	}

	private static List<ExtraDamage> toExtraDtos(List<PassiveEffects.ExtraDamage> damage) {
		return damage.stream()
				.map(extra -> new ExtraDamage()
						.feature(extra.feature())
						.roll(toDto(extra.roll()))
						.damageType(convertNullable(extra.damageType(), it.lorenzoscarpa.dnd.api.model.DamageType.class)))
				.toList();
	}


	static SpellEffect toDto(SpellCastRules.Effect effect) {
		return new SpellEffect()
				.castLevel(effect.castLevel())
				.attack(convertNullable(effect.attack(), it.lorenzoscarpa.dnd.api.model.AttackKind.class))
				.attackBonus(effect.attackBonus())
				.saveAbility(convertNullable(effect.saveAbility(), it.lorenzoscarpa.dnd.api.model.AbilityKey.class))
				.saveDc(effect.saveDc())
				.damage(effect.damage().stream()
						.map(damage -> new SpellDamage()
								.roll(toDto(damage.roll()))
								.damageType(convertNullable(damage.damageType(),
										it.lorenzoscarpa.dnd.api.model.DamageType.class)))
						.toList())
				.healing(effect.healing() == null ? null : toDto(effect.healing()));
	}

	static FeatureEffect toDto(FeatureUseRules.Effect effect) {
		return new FeatureEffect()
				.damage(effect.damage() == null ? null : new SpellDamage()
						.roll(toDto(effect.damage().roll()))
						.damageType(convertNullable(effect.damage().damageType(),
								it.lorenzoscarpa.dnd.api.model.DamageType.class)))
				.saveAbility(convertNullable(effect.saveAbility(), it.lorenzoscarpa.dnd.api.model.AbilityKey.class))
				.saveDc(effect.saveDc())
				.hpHealed(effect.hpHealed());
	}

	/** The die is null for a fixed value (count 0). */
	private static DiceRoll toDto(SpellCastRules.Dice dice) {
		return new DiceRoll()
				.count(dice.count())
				.die(convertNullable(dice.die(), it.lorenzoscarpa.dnd.api.model.Die.class))
				.bonus(dice.bonus());
	}

	// ---------- helpers: enums and collections ----------

	/** Enum constants in declaration order: the sets of the domain have none. */
	private static <E extends Enum<E>> List<E> sorted(Set<E> values) {
		return values.stream().sorted().toList();
	}

	private static <T extends Enum<T>> T convert(Enum<?> source, Class<T> target) {
		return Enum.valueOf(target, source.name());
	}

	private static <T extends Enum<T>> T convertNullable(Enum<?> source, Class<T> target) {
		return source == null ? null : convert(source, target);
	}

	/** Sorted in enum order: the entity stores sets, which have no order of their own. */
	private static <T extends Enum<T>> List<T> convertAll(Collection<? extends Enum<?>> source, Class<T> target) {
		return source.stream().map(value -> convert(value, target)).sorted().toList();
	}

	private static <T> Collection<T> orEmpty(Set<T> values) {
		return values == null ? Set.of() : values;
	}

	private static <T> List<T> orEmpty(List<T> values) {
		return values == null ? List.of() : values;
	}
}
