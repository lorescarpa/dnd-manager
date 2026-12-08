package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

/**
 * Character sheet. Maps the {@code characters} table and its child tables (V1__init.sql).
 *
 * <p>The collections are lazy and never fetched together in one query: joining them would
 * multiply rows (skills × saving throws × items × …). Lists use the {@link CharacterSummary}
 * projection and never touch them.
 *
 * <p>The combat state (hit dice, exhaustion, death saves, conditions, slots, concentration) is not
 * replaced by the PUT: it changes through combat actions and rests.
 *
 * <p>Collections are replaced through the {@code replace…} methods, which clear and refill the
 * same instance. Assigning a new collection would break Hibernate: it tracks changes on the
 * instance it loaded, and with orphanRemoval it refuses a collection that is "no longer
 * referenced".
 */
@Entity
@Table(name = "characters")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA, not meant for application code
public class CharacterEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	/** Set once from the authenticated user; ownership is not transferable. */
	@Column(name = "owner_id", nullable = false, updatable = false)
	private UUID ownerId;

	/** Changed only by joining or leaving a campaign, never by the character endpoints. */
	@Setter
	@Column(name = "campaign_id")
	private UUID campaignId;

	@Setter
	@Column(nullable = false)
	private String name;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Race race;

	@Setter
	@Enumerated(EnumType.STRING)
	private Subrace subrace;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(name = "draconic_ancestry")
	private DraconicAncestry draconicAncestry;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(name = "character_class", nullable = false)
	private CharacterClass characterClass;

	@Setter
	@Enumerated(EnumType.STRING)
	private Subclass subclass;

	@Setter
	@Column(name = "custom_subclass_name")
	private String customSubclassName;

	@Setter
	@Column(nullable = false)
	private int level;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Alignment alignment;

	@Setter
	@Embedded
	@AttributeOverride(name = "strength", column = @Column(name = "str_score", nullable = false))
	@AttributeOverride(name = "dexterity", column = @Column(name = "dex_score", nullable = false))
	@AttributeOverride(name = "constitution", column = @Column(name = "con_score", nullable = false))
	@AttributeOverride(name = "intelligence", column = @Column(name = "int_score", nullable = false))
	@AttributeOverride(name = "wisdom", column = @Column(name = "wis_score", nullable = false))
	@AttributeOverride(name = "charisma", column = @Column(name = "cha_score", nullable = false))
	private AbilityScores abilityScores;

	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_saving_throw_proficiencies",
			joinColumns = @JoinColumn(name = "character_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "ability", nullable = false)
	private Set<AbilityKey> savingThrowProficiencies = new HashSet<>();

	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_skill_proficiencies",
			joinColumns = @JoinColumn(name = "character_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "skill", nullable = false)
	private Set<SkillKey> skillProficiencies = new HashSet<>();

	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_skill_expertise", joinColumns = @JoinColumn(name = "character_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "skill", nullable = false)
	private Set<SkillKey> skillExpertise = new HashSet<>();

	/** Options chosen for the SRD features; validated against the catalog by the service. */
	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_feature_choices", joinColumns = @JoinColumn(name = "character_id"))
	private Set<FeatureChoice> featureChoices = new HashSet<>();

	@Setter
	@Column(name = "armor_class", nullable = false)
	private int armorClass;

	@Setter
	@Enumerated(EnumType.STRING)
	@Column(name = "armor_worn", nullable = false)
	private ArmorCategory armorWorn = ArmorCategory.NONE;

	@Setter
	@Column(name = "shield_equipped", nullable = false)
	private boolean shieldEquipped;

	@Setter
	@Column(nullable = false)
	private int speed;

	@Setter
	@Column(name = "max_hp", nullable = false)
	private int maxHp;

	@Setter
	@Column(name = "current_hp", nullable = false)
	private int currentHp;

	@Setter
	@Column(name = "temporary_hp", nullable = false)
	private int temporaryHp;

	/** Items are saved and deleted with the character; ordered by name in every read. */
	@Getter(AccessLevel.NONE)
	@OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("name")
	private List<InventoryItemEntity> inventory = new ArrayList<>();

	/** Saved and deleted with the character, in the order sent by the client. */
	@Getter(AccessLevel.NONE)
	@OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("position")
	private List<AttackEntity> attacks = new ArrayList<>();

	/** Spells saved by the user; those always prepared by the subclass are computed, not saved. */
	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_spells", joinColumns = @JoinColumn(name = "character_id"))
	private Set<CharacterSpell> spells = new HashSet<>();

	/** Saved and deleted with the character, in the order sent by the client. */
	@Getter(AccessLevel.NONE)
	@OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("position")
	private List<CustomFeatureEntity> customFeatures = new ArrayList<>();

	// ---------- combat state ----------

	/** 0 ≤ hitDiceSpent ≤ level: lowered to the new level when the level goes down. */
	@Setter
	@Column(name = "hit_dice_spent", nullable = false)
	private int hitDiceSpent;

	@Setter
	@Column(nullable = false)
	private int exhaustion;

	@Setter
	@Column(name = "death_save_successes", nullable = false)
	private int deathSaveSuccesses;

	@Setter
	@Column(name = "death_save_failures", nullable = false)
	private int deathSaveFailures;

	@Setter
	@Column(nullable = false)
	private boolean dead;

	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_conditions", joinColumns = @JoinColumn(name = "character_id"))
	@Enumerated(EnumType.STRING)
	@Column(name = "condition", nullable = false)
	private Set<Condition> conditions = new HashSet<>();

	/** Catalog key of the spell the character is concentrating on; null if none. */
	@Column(name = "concentration_spell")
	private String concentrationSpell;

	/**
	 * Slots spent, one per level (index 0 = 1st level). Hibernate maps int[] to a PostgreSQL
	 * integer[] by itself; JdbcTypeCode only makes the choice explicit. Arrays are mutable, so
	 * Hibernate keeps a copy to compare at flush: an array with the same values is not dirty.
	 * Outside the entity they are lists, so nobody can change them without a setter.
	 */
	@Getter(AccessLevel.NONE)
	@JdbcTypeCode(SqlTypes.ARRAY)
	@Column(name = "spell_slots_used", nullable = false)
	private int[] spellSlotsUsed = new int[SpellSlotRules.LEVELS];

	/** Slots created with Flexible Casting (sorcerer), one per level; they go away with a long rest. */
	@Getter(AccessLevel.NONE)
	@JdbcTypeCode(SqlTypes.ARRAY)
	@Column(name = "extra_spell_slots", nullable = false)
	private int[] extraSpellSlots = new int[SpellSlotRules.LEVELS];

	@Setter
	@Column(name = "pact_slots_used", nullable = false)
	private int pactSlotsUsed;

	/**
	 * Uses spent of the resources of the automated features, by key; a resource without entry has
	 * none spent (V9: no rows with 0). Which resources the character has is computed, not saved.
	 * A Map element collection: @MapKeyColumn is the column of the key, @Column the one of the value.
	 */
	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_resource_uses", joinColumns = @JoinColumn(name = "character_id"))
	@MapKeyColumn(name = "resource_key")
	@Column(name = "used", nullable = false)
	private Map<String, Integer> resourceUses = new HashMap<>();

	/** Keys of the active effects of the automated features (e.g. RAGE). */
	@Getter(AccessLevel.NONE)
	@ElementCollection
	@CollectionTable(name = "character_active_effects", joinColumns = @JoinColumn(name = "character_id"))
	@Column(name = "effect_key", nullable = false)
	private Set<String> activeEffects = new HashSet<>();

	/**
	 * Optimistic lock: Hibernate adds "where version = ?" to every UPDATE and increments it.
	 * This alone only protects the current transaction; the service also compares the version
	 * the client sent.
	 */
	@Version
	@Column(nullable = false)
	private Long version;

	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	public CharacterEntity(UUID ownerId) {
		this.ownerId = ownerId;
	}

	public Set<AbilityKey> getSavingThrowProficiencies() {
		return Collections.unmodifiableSet(savingThrowProficiencies);
	}

	public void replaceSavingThrowProficiencies(Collection<AbilityKey> abilities) {
		savingThrowProficiencies.clear();
		savingThrowProficiencies.addAll(abilities);
	}

	public Set<SkillKey> getSkillProficiencies() {
		return Collections.unmodifiableSet(skillProficiencies);
	}

	public void replaceSkillProficiencies(Collection<SkillKey> skills) {
		skillProficiencies.clear();
		skillProficiencies.addAll(skills);
	}

	public Set<SkillKey> getSkillExpertise() {
		return Collections.unmodifiableSet(skillExpertise);
	}

	public void replaceSkillExpertise(Collection<SkillKey> skills) {
		skillExpertise.clear();
		skillExpertise.addAll(skills);
	}

	public Set<FeatureChoice> getFeatureChoices() {
		return Collections.unmodifiableSet(featureChoices);
	}

	public void replaceFeatureChoices(Collection<FeatureChoice> choices) {
		featureChoices.clear();
		featureChoices.addAll(choices);
	}

	public Set<CharacterSpell> getSpells() {
		return Collections.unmodifiableSet(spells);
	}

	public void replaceSpells(Collection<CharacterSpell> newSpells) {
		spells.clear();
		spells.addAll(newSpells);
	}

	public Set<Condition> getConditions() {
		return Collections.unmodifiableSet(conditions);
	}

	/** Idempotent: adding a condition already active changes nothing. */
	public void addCondition(Condition condition) {
		conditions.add(condition);
	}

	/** Idempotent: removing a condition not active changes nothing. */
	public void removeCondition(Condition condition) {
		conditions.remove(condition);
	}

	public void startConcentration(String spellKey) {
		concentrationSpell = spellKey;
	}

	public void endConcentration() {
		concentrationSpell = null;
	}

	public List<Integer> getSpellSlotsUsed() {
		return toList(spellSlotsUsed);
	}

	public void setSpellSlotsUsed(List<Integer> used) {
		spellSlotsUsed = toArray(used);
	}

	public List<Integer> getExtraSpellSlots() {
		return toList(extraSpellSlots);
	}

	public void setExtraSpellSlots(List<Integer> extra) {
		extraSpellSlots = toArray(extra);
	}

	public Map<String, Integer> getResourceUses() {
		return Collections.unmodifiableMap(resourceUses);
	}

	public int resourceUsed(String key) {
		return resourceUses.getOrDefault(key, 0);
	}

	/**
	 * 0 removes the entry. The map is changed only when the value differs: Hibernate compares the
	 * old and the new value of a put by reference, so an equal Integer above 127 (not cached) would
	 * mark the collection dirty, and a dirty collection increments the version.
	 */
	public void setResourceUsed(String key, int used) {
		if (used == 0) {
			resourceUses.remove(key);
		} else if (!Objects.equals(resourceUses.get(key), used)) {
			resourceUses.put(key, used);
		}
	}

	/** Replaces every entry, changing only those that differ (see {@link #setResourceUsed}). */
	public void replaceResourceUses(Map<String, Integer> uses) {
		resourceUses.keySet().removeIf(key -> !uses.containsKey(key));
		uses.forEach(this::setResourceUsed);
	}

	/** Spent uses back to 0 for the matching keys (a rest). */
	public void rechargeResources(Predicate<String> keys) {
		resourceUses.keySet().removeIf(keys);
	}

	public Set<String> getActiveEffects() {
		return Collections.unmodifiableSet(activeEffects);
	}

	/** Idempotent. */
	public void startEffect(String key) {
		activeEffects.add(key);
	}

	/** Idempotent: ending an effect not active changes nothing. */
	public void endEffect(String key) {
		activeEffects.remove(key);
	}

	/** Ends every effect but the kept ones (the long rest keeps Fiendish Resilience). */
	public void endEffectsExcept(Predicate<String> kept) {
		activeEffects.removeIf(kept.negate());
	}

	private static List<Integer> toList(int[] values) {
		return Arrays.stream(values).boxed().toList();
	}

	private static int[] toArray(List<Integer> values) {
		if (values.size() != SpellSlotRules.LEVELS) {
			throw new IllegalArgumentException("Expected one value per spell level, got " + values.size());
		}
		return values.stream().mapToInt(Integer::intValue).toArray();
	}

	/** The fields that the combat rules read and change, as one value. */
	public VitalState vitalState() {
		return new VitalState(currentHp, temporaryHp, deathSaveSuccesses, deathSaveFailures, dead);
	}

	/**
	 * Copies the state back. Hibernate compares each field with the value loaded: fields set to
	 * the same value are not dirty, so an action that changes nothing does not increment the version.
	 */
	public void applyVitalState(VitalState state) {
		currentHp = state.currentHp();
		temporaryHp = state.temporaryHp();
		deathSaveSuccesses = state.deathSaveSuccesses();
		deathSaveFailures = state.deathSaveFailures();
		dead = state.dead();
	}

	public List<AttackEntity> getAttacks() {
		return Collections.unmodifiableList(attacks);
	}

	/** Removed attacks are deleted (orphanRemoval); positions follow the order of the list. */
	public void replaceAttacks(List<AttackEntity> newAttacks) {
		attacks.clear();
		for (int i = 0; i < newAttacks.size(); i++) {
			AttackEntity attack = newAttacks.get(i);
			attack.setCharacter(this);
			attack.setPosition(i);
			attacks.add(attack);
		}
	}

	public List<CustomFeatureEntity> getCustomFeatures() {
		return Collections.unmodifiableList(customFeatures);
	}

	/** Recharges the features with one of the given rests (spent uses back to 0); true if any changed. */
	public boolean rechargeCustomFeatures(Set<Recharge> rests) {
		boolean changed = false;
		for (CustomFeatureEntity feature : customFeatures) {
			changed |= feature.recharge(rests);
		}
		return changed;
	}

	/**
	 * Marks the character as changed when only a child entity changed (e.g. the spent uses of a
	 * custom feature). Hibernate checks the version of the character only for its own columns:
	 * without this the character would not be updated, and version and updatedAt would stay the
	 * same. Setting updatedAt makes it dirty; @UpdateTimestamp then writes the real time.
	 */
	public void touch() {
		updatedAt = Instant.now();
	}

	public Optional<CustomFeatureEntity> findCustomFeature(UUID featureId) {
		return customFeatures.stream().filter(feature -> featureId.equals(feature.getId())).findFirst();
	}

	/**
	 * The list may contain features already in this character (edited in place, so they keep id
	 * and spent uses) and new ones; features left out are deleted (orphanRemoval).
	 */
	public void replaceCustomFeatures(List<CustomFeatureEntity> features) {
		customFeatures.clear();
		for (int i = 0; i < features.size(); i++) {
			CustomFeatureEntity feature = features.get(i);
			feature.setCharacter(this);
			feature.setPosition(i);
			customFeatures.add(feature);
		}
	}

	public List<InventoryItemEntity> getInventory() {
		return Collections.unmodifiableList(inventory);
	}

	/** Removed items are deleted (orphanRemoval); new ones are inserted with the character. */
	public void replaceInventory(Collection<InventoryItemEntity> items) {
		inventory.clear();
		items.forEach(this::addInventoryItem);
	}

	private void addInventoryItem(InventoryItemEntity item) {
		item.setCharacter(this); // owning side of the relation: sets character_id
		inventory.add(item);
	}
}
