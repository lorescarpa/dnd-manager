package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import it.lorenzoscarpa.dnd.character.DraconicAncestry;
import it.lorenzoscarpa.dnd.character.Race;
import it.lorenzoscarpa.dnd.character.Subclass;
import it.lorenzoscarpa.dnd.character.Subrace;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The catalog as seen by the other packages: plain values for the character rules, instead of the
 * API DTOs of {@link SrdService}.
 *
 * <p>Called inside the transaction of the character service: readOnly does not start a new one,
 * it joins the one already open (the default propagation, REQUIRED).
 */
@Service
public class SrdCatalog {

	private final SrdFeatureRepository featureRepository;
	private final SrdWeaponRepository weaponRepository;
	private final SrdSpellRepository spellRepository;
	private final SrdClassSpellcastingRepository spellcastingRepository;
	private final SrdClassLevelValueRepository levelValueRepository;
	private final SrdTraitRepository traitRepository;
	private final SrdDraconicAncestryRepository ancestryRepository;
	private final SrdBreathWeaponDamageRepository breathWeaponRepository;

	SrdCatalog(SrdFeatureRepository featureRepository, SrdWeaponRepository weaponRepository,
			SrdSpellRepository spellRepository, SrdClassSpellcastingRepository spellcastingRepository,
			SrdClassLevelValueRepository levelValueRepository, SrdTraitRepository traitRepository,
			SrdDraconicAncestryRepository ancestryRepository, SrdBreathWeaponDamageRepository breathWeaponRepository) {
		this.featureRepository = featureRepository;
		this.weaponRepository = weaponRepository;
		this.spellRepository = spellRepository;
		this.spellcastingRepository = spellcastingRepository;
		this.levelValueRepository = levelValueRepository;
		this.traitRepository = traitRepository;
		this.ancestryRepository = ancestryRepository;
		this.breathWeaponRepository = breathWeaponRepository;
	}

	/**
	 * Every feature of the class and of its subclasses, options included, sorted by level and name
	 * (the order of the sheet, as in the SRD listing of the features).
	 */
	@Transactional(readOnly = true)
	public List<CatalogClassFeature> classFeatures(CharacterClass characterClass) {
		return featureRepository.findByCharacterClass(characterClass).stream()
				.sorted(Comparator.comparingInt(SrdFeatureEntity::getLevel).thenComparing(SrdFeatureEntity::getName))
				.map(feature -> new CatalogClassFeature(feature.getKey(), feature.getName(), feature.getSubclass(),
						feature.getLevel(), feature.getParentKey(),
						feature.getOptions().stream().map(SrdFeatureEntity.Option::getKey).toList()))
				.toList();
	}

	/** Every feature of the class and of its subclasses, options included, by key. */
	@Transactional(readOnly = true)
	public Map<String, CatalogFeature> features(CharacterClass characterClass) {
		return featureRepository.findByCharacterClass(characterClass).stream()
				.map(SrdCatalog::toCatalogFeature)
				.collect(Collectors.toMap(CatalogFeature::key, Function.identity()));
	}

	/** The given keys that are SRD weapons. */
	@Transactional(readOnly = true)
	public Set<String> existingWeapons(Collection<String> keys) {
		if (keys.isEmpty()) {
			return Set.of(); // no query: "in ()" with an empty list is not valid SQL everywhere
		}
		return weaponRepository.findByKeyIn(keys).stream().map(SrdWeaponEntity::getKey).collect(Collectors.toSet());
	}

	/** Empty for the classes without spells (barbarian, fighter, monk, rogue). */
	@Transactional(readOnly = true)
	public Optional<CatalogSpellcasting> spellcasting(CharacterClass characterClass, int level) {
		return spellcastingRepository.findById(new SrdClassSpellcastingEntity.Key(characterClass, level))
				.map(row -> new CatalogSpellcasting(row.getCantripsKnown(), row.getSpellsKnown(), row.slots()));
	}

	/** The given keys that are SRD spells, by key. */
	@Transactional(readOnly = true)
	public Map<String, CatalogSpell> spells(Collection<String> keys) {
		if (keys.isEmpty()) {
			return Map.of();
		}
		return spellRepository.findByKeyIn(keys).stream()
				.map(SrdCatalog::toCatalogSpell)
				.collect(Collectors.toMap(CatalogSpell::key, Function.identity()));
	}

	/** The given keys that are SRD rituals. */
	@Transactional(readOnly = true)
	public Set<String> rituals(Collection<String> keys) {
		if (keys.isEmpty()) {
			return Set.of();
		}
		return spellRepository.findByKeyIn(keys).stream()
				.filter(SrdSpellEntity::isRitual)
				.map(SrdSpellEntity::getKey)
				.collect(Collectors.toSet());
	}

	/** The spell with its dice, for casting it; empty if the key is not an SRD spell. */
	@Transactional(readOnly = true)
	public Optional<CatalogSpellDetails> spellDetails(String key) {
		return spellRepository.findById(key).map(spell -> new CatalogSpellDetails(toCatalogSpell(spell),
				spell.getSchool(), spell.isRitual(), spell.isConcentration(), spell.getAttackKind(), spell.getSaveAbility(),
				spell.getDice().stream()
						.map(dice -> new CatalogSpellDice(dice.getEffect(), dice.getPosition(), dice.getDamageType(),
								dice.getScaling(), dice.getLevel(), dice.getDiceCount(), dice.getDie(),
								dice.getBonus(), dice.isAddsModifier()))
						.toList()));
	}

	/** Spells given by the subclass (none for most), sorted by spell key. */
	@Transactional(readOnly = true)
	public List<CatalogSubclassSpell> subclassSpells(Subclass subclass) {
		List<CatalogSubclassSpell> result = new ArrayList<>();
		for (SrdSpellEntity spell : spellRepository.findDistinctBySubclassGrantsSubclass(subclass)) {
			for (SrdSpellEntity.SubclassGrant grant : spell.getSubclassGrants()) {
				if (grant.getSubclass() == subclass) {
					result.add(new CatalogSubclassSpell(toCatalogSpell(spell), grant.getMinLevel(),
							grant.getRequiredFeature()));
				}
			}
		}
		result.sort(Comparator.comparing(granted -> granted.spell().key()));
		return result;
	}

	/**
	 * The values of the class table at the level: for each key, the row of the highest level not
	 * above it. Only the subclass of the character counts.
	 *
	 * @param subclass null without subclass (or with a custom one)
	 */
	@Transactional(readOnly = true)
	public CatalogLevelValues levelValues(CharacterClass characterClass, Subclass subclass, int level) {
		Map<ClassLevelValue, OptionalInt> ofClass = new EnumMap<>(ClassLevelValue.class);
		Map<ClassLevelValue, OptionalInt> ofSubclass = new EnumMap<>(ClassLevelValue.class);
		// Ordered by level: a later row replaces the value of an earlier one.
		for (SrdClassLevelValueEntity row : levelValueRepository
				.findByCharacterClassAndLevelLessThanEqualOrderByLevelAsc(characterClass, level)) {
			OptionalInt value = row.getValue() == null ? OptionalInt.empty() : OptionalInt.of(row.getValue());
			if (row.getSubclass() == null) {
				ofClass.put(ClassLevelValue.fromKey(row.getValueKey()), value);
			} else if (row.getSubclass() == subclass) {
				ofSubclass.put(ClassLevelValue.fromKey(row.getValueKey()), value);
			}
		}
		return new CatalogLevelValues(ofClass, ofSubclass);
	}

	/**
	 * The traits of the race and of the subrace, sorted by key.
	 *
	 * @param subrace null for the races without subrace
	 */
	@Transactional(readOnly = true)
	public List<CatalogTrait> traits(Race race, Subrace subrace) {
		return traitRepository.findAllByOrderByKeyAsc().stream()
				.filter(trait -> trait.getOwners().stream()
						.anyMatch(owner -> owner.race() == race || (subrace != null && owner.subrace() == subrace)))
				.map(trait -> new CatalogTrait(trait.getKey(), trait.getName(),
						trait.getSpellOptions().stream().map(SrdTraitEntity.SpellOption::spellKey).toList()))
				.toList();
	}

	/** The breath weapon of the ancestry with the dice of the character level. */
	@Transactional(readOnly = true)
	public CatalogBreathWeapon breathWeapon(DraconicAncestry ancestry, int level) {
		SrdDraconicAncestryEntity row = ancestryRepository.findById(ancestry)
				.orElseThrow(() -> new IllegalStateException("No SRD data for the ancestry " + ancestry));
		SrdBreathWeaponDamageEntity dice = breathWeaponRepository.findFirstByMinLevelLessThanEqualOrderByMinLevelDesc(level)
				.orElseThrow(() -> new IllegalStateException("No breath weapon dice at level " + level));
		return new CatalogBreathWeapon(row.getDamageType(), row.getAreaShape(), row.getAreaSize(),
				row.getSaveAbility(), dice.getDiceCount(), dice.getDie());
	}

	/** The given keys that are monk weapons (Martial Arts). */
	@Transactional(readOnly = true)
	public Set<String> monkWeapons(Collection<String> keys) {
		if (keys.isEmpty()) {
			return Set.of();
		}
		return weaponRepository.findByKeyIn(keys).stream()
				.filter(SrdWeaponEntity::isMonk)
				.map(SrdWeaponEntity::getKey)
				.collect(Collectors.toSet());
	}

	private static CatalogSpell toCatalogSpell(SrdSpellEntity spell) {
		return new CatalogSpell(spell.getKey(), spell.getName(), spell.getLevel(), Set.copyOf(spell.getClasses()));
	}

	private static CatalogFeature toCatalogFeature(SrdFeatureEntity feature) {
		Map<String, CatalogFeature.Option> options = new LinkedHashMap<>();
		for (SrdFeatureEntity.Option option : feature.getOptions()) {
			options.put(option.getKey(), new CatalogFeature.Option(option.getKey(), option.getMinLevel(),
					option.getRequiredFeature(), option.getRequiredSpell()));
		}
		return new CatalogFeature(feature.getKey(), feature.getCharacterClass(), feature.getSubclass(),
				feature.getLevel(),
				feature.getChoiceCounts().stream()
						.map(count -> new CatalogFeature.ChoiceCount(count.getLevel(), count.getCount()))
						.toList(),
				options);
	}
}
