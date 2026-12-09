package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import it.lorenzoscarpa.dnd.srd.ClassLevelValue;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Using an automated feature ({@code useFeature}, docs/domain.md "Privilegi automatizzati"): the
 * fields each feature needs, the common rules and what each feature does. Pure: it returns the
 * outcome, CombatService applies it to the character.
 */
final class FeatureUseRules {

	// ---------- rules written only in the SRD texts ----------

	/** Fighter, Second Wind: the d10 roll. */
	static final int SECOND_WIND_MAX_ROLL = 10;
	/** Paladin, Divine Smite: 2d8 + 1d8 per slot level above 1st, at most 5d8; + 1d8 against undead and fiends. */
	static final int DIVINE_SMITE_BASE_DICE = 2;
	static final int DIVINE_SMITE_MAX_DICE = 5;
	static final int DIVINE_SMITE_UNDEAD_OR_FIEND_DICE = 1;
	static final Die DIVINE_SMITE_DIE = Die.D8;
	/** Sorcerer, Flexible Casting: slots up to 5th level can be created. */
	static final int MAX_CREATED_SLOT_LEVEL = 5;
	/** Life Domain, Preserve Life: 5 × cleric level hit points; the cleric only up to half its maximum. */
	static final int PRESERVE_LIFE_PER_LEVEL = 5;
	/** Monk, Stillness of Mind: ends these conditions. */
	static final Set<Condition> STILLNESS_OF_MIND = EnumSet.of(Condition.CHARMED, Condition.FRIGHTENED);

	/** The fields of {@code FeatureUseRequest} besides {@code feature}. */
	enum Field {
		ROLL("roll", Request::roll),
		SLOT_LEVEL("slotLevel", Request::slotLevel),
		AMOUNT("amount", Request::amount),
		SELF("self", Request::self),
		UNDEAD_OR_FIEND("undeadOrFiend", Request::undeadOrFiend),
		FRENZY("frenzy", Request::frenzy);

		/** The name in the JSON request. */
		private final String json;
		private final Function<Request, Object> value;

		Field(String json, Function<Request, Object> value) {
			this.json = json;
			this.value = value;
		}
	}

	/** The fields each feature needs (by feature or group of variants); the others need none. */
	private static final Map<String, Set<Field>> FIELDS = Map.of(
			"second-wind", EnumSet.of(Field.ROLL),
			"divine-smite", EnumSet.of(Field.SLOT_LEVEL, Field.UNDEAD_OR_FIEND),
			"primeval-awareness", EnumSet.of(Field.SLOT_LEVEL),
			"flexible-casting-creating-spell-slots", EnumSet.of(Field.SLOT_LEVEL),
			"flexible-casting-converting-spell-slot", EnumSet.of(Field.SLOT_LEVEL),
			"lay-on-hands", EnumSet.of(Field.AMOUNT, Field.SELF),
			"channel-divinity-preserve-life", EnumSet.of(Field.AMOUNT));

	/** Features used with another action: where, for the 422 message. */
	private static final Map<String, String> USED_ELSEWHERE = Map.of(
			"relentless-rage", "is used with the damage taken (relentlessRageSave)",
			"relentless-endurance", "is used with the damage taken (useRelentlessEndurance)",
			"natural-recovery", "is used in the short rest (slotRecovery)",
			"arcane-recovery", "is used in the short rest (slotRecovery)",
			"overchannel", "is used when casting a spell (overchannel)",
			"fiendish-resilience", "is chosen in the rests (fiendishResilience)",
			"frenzy", "is chosen when Rage starts (frenzy)",
			"high-elf-cantrip", "casts its spell with castSpell and the method FEATURE",
			"infernal-legacy", "casts its spells with castSpell and the method FEATURE");

	/** Features of this step; the others answer 501 until they are implemented. */
	private static final Set<String> SUPPORTED = Set.of("rage", "second-wind", "action-surge", "indomitable",
			"flurry-of-blows", "patient-defense", "step-of-the-wind", "deflect-missiles", "stunning-strike",
			"wholeness-of-body", "stillness-of-mind", "diamond-soul", "quivering-palm", "empty-body", "stroke-of-luck",
			"divine-sense", "lay-on-hands", "divine-smite", "channel-divinity-sacred-weapon",
			"channel-divinity-turn-the-unholy", "cleansing-touch", "holy-nimbus", "primeval-awareness",
			// casters
			"bardic-inspiration", "cutting-words", "peerless-skill", "channel-divinity-turn-undead",
			"channel-divinity-preserve-life", "wild-shape", "flexible-casting-creating-spell-slots",
			"flexible-casting-converting-spell-slot", "elemental-affinity", "draconic-presence", "dark-ones-own-luck",
			"hurl-through-hell", "eldritch-master");

	private static final Set<ActionCost> NEEDS_CONSCIOUS = EnumSet.of(ActionCost.ACTION, ActionCost.BONUS_ACTION,
			ActionCost.REACTION);

	private FeatureUseRules() {
	}

	/** The fields of the request; null when absent. */
	record Request(String feature, Integer roll, Integer slotLevel, Integer amount, Boolean self,
			Boolean undeadOrFiend, Boolean frenzy) {
	}

	/**
	 * The character using the feature.
	 *
	 * @param resources the resources the character has (ResourceRules)
	 * @param maxSlots  9 values, see {@link SpellSlotRules#maxSlots}
	 */
	record User(FeatureRules.Owner owner, VitalState state, Set<Condition> conditions, int effectiveMaxHp,
			List<ResourceDefinition> resources, Map<String, Integer> resourceUses, Set<String> activeEffects,
			List<Integer> maxSlots, List<Integer> slotsUsed) {
	}

	/**
	 * The values to roll or applied; null when not needed.
	 *
	 * @param hpHealed the hit points the character got back
	 */
	record Effect(SpellCastRules.Damage damage, AbilityKey saveAbility, Integer saveDc, Integer hpHealed) {

		static final Effect NONE = new Effect(null, null, null, null);
	}

	/**
	 * What changes in the character.
	 *
	 * @param resourceUses      the new uses spent of the resources the feature spent
	 * @param slotsUsed         the spell slots used after the use (9 values)
	 * @param startedEffects    the effects to start
	 * @param removedConditions the conditions to remove
	 * @param state             the vital state after the use (healing)
	 * @param createdSlotLevel  the level of the spell slot created (extraSpellSlots); null without
	 * @param pactSlotsRecovered the pact slots used go back to 0
	 */
	record Outcome(Map<String, Integer> resourceUses, List<Integer> slotsUsed, Set<String> startedEffects,
			Set<Condition> removedConditions, VitalState state, boolean endsConcentration, Integer createdSlotLevel,
			boolean pactSlotsRecovered, Effect effect) {
	}

	// ---------- request ----------

	/**
	 * The fields the feature needs must be there, the others absent (400). Rage needs
	 * {@code frenzy} only for the Berserker.
	 */
	static List<InvalidField> checkRequest(FeatureDefinition definition, Subclass subclass, Request request) {
		Set<Field> expected = EnumSet.noneOf(Field.class);
		expected.addAll(FIELDS.getOrDefault(definition.id(), Set.of()));
		if (definition.id().equals("rage") && subclass == Subclass.BERSERKER) {
			expected.add(Field.FRENZY);
		}
		List<InvalidField> errors = new ArrayList<>();
		for (Field field : Field.values()) {
			boolean present = field.value.apply(request) != null;
			if (expected.contains(field) && !present) {
				errors.add(new InvalidField(field.json, "is required by " + definition.key()));
			} else if (!expected.contains(field) && present) {
				errors.add(new InvalidField(field.json, "is not used by " + definition.key() + ": must be absent"));
			}
		}
		if (definition.id().equals("second-wind") && request.roll() != null && request.roll() > SECOND_WIND_MAX_ROLL) {
			errors.add(new InvalidField("roll", "must be between 1 and " + SECOND_WIND_MAX_ROLL));
		}
		if (definition.id().equals("flexible-casting-creating-spell-slots") && request.slotLevel() != null
				&& request.slotLevel() > MAX_CREATED_SLOT_LEVEL) {
			errors.add(new InvalidField("slotLevel", "must be between 1 and " + MAX_CREATED_SLOT_LEVEL));
		}
		return errors;
	}

	/** Implemented in this step; the service answers 501 for the others. */
	static boolean supported(FeatureDefinition definition) {
		return SUPPORTED.contains(definition.id()) || usedElsewhere(definition) != null
				|| (definition.kind() != FeatureKind.USE && definition.kind() != FeatureKind.EFFECT);
	}

	// ---------- use ----------

	/**
	 * Checks the common rules, in this order, then the rule of the feature (422): used with another
	 * action, not a USE or EFFECT, dead, not conscious for an action, bonus action or reaction,
	 * effect already active, not enough of the resource, no free slot.
	 */
	static Outcome use(FeatureDefinition definition, User user, Request request) {
		String elsewhere = usedElsewhere(definition);
		if (elsewhere != null) {
			throw new RuleViolationException(definition.key() + " " + elsewhere);
		}
		if (definition.kind() != FeatureKind.USE && definition.kind() != FeatureKind.EFFECT) {
			throw new RuleViolationException(definition.key() + " is a "
					+ definition.kind().name().toLowerCase(Locale.ROOT) + " feature: there is nothing to use");
		}
		if (user.state().dead()) {
			throw new RuleViolationException("A dead character cannot use features");
		}
		if (definition.cost() != null && NEEDS_CONSCIOUS.contains(definition.cost()) && !conscious(user)) {
			throw new RuleViolationException("An unconscious character cannot use " + definition.key());
		}
		for (String effect : definition.blockingEffects()) {
			if (user.activeEffects().contains(effect)) {
				throw new RuleViolationException(effect + " is already active");
			}
		}

		Change change = new Change(user);
		String id = definition.id();
		change.spendResource(definition, resourceCost(definition, user, request));
		if (definition.slot() == FeatureDefinition.Slot.SPELL) {
			change.spendSlot(request.slotLevel());
		}
		int level = user.owner().level();
		switch (id) {
			case "rage" -> {
				change.start(PassiveEffects.RAGE);
				if (Boolean.TRUE.equals(request.frenzy())) {
					change.start(PassiveEffects.FRENZY);
				}
				change.endsConcentration = true;
			}
			case "second-wind" -> change.heal(request.roll() + level);
			case "wholeness-of-body" -> change.heal(FeatureRules.WHOLENESS_OF_BODY_PER_LEVEL * level);
			case "lay-on-hands" -> {
				if (request.self()) {
					change.heal(request.amount());
				}
			}
			case "stillness-of-mind" -> change.removedConditions.addAll(STILLNESS_OF_MIND);
			case "empty-body" -> change.start(PassiveEffects.EMPTY_BODY);
			case "channel-divinity-sacred-weapon" -> change.start(PassiveEffects.SACRED_WEAPON);
			case "stunning-strike", "quivering-palm" -> change.save(AbilityKey.CON, saveDc("ki", user));
			case "channel-divinity-turn-the-unholy" -> change.save(AbilityKey.WIS, saveDc(id, user));
			case "divine-smite" -> {
				int dice = Math.min(DIVINE_SMITE_BASE_DICE + request.slotLevel() - 1, DIVINE_SMITE_MAX_DICE)
						+ (request.undeadOrFiend() ? DIVINE_SMITE_UNDEAD_OR_FIEND_DICE : 0);
				change.damage = new SpellCastRules.Damage(new SpellCastRules.Dice(dice, DIVINE_SMITE_DIE, 0),
						DamageType.RADIANT);
			}
			case "channel-divinity-turn-undead", "draconic-presence" -> {
				change.save(AbilityKey.WIS, saveDc(id, user));
				change.endsConcentration = id.equals("draconic-presence");
			}
			case "channel-divinity-preserve-life" -> {
				int max = PRESERVE_LIFE_PER_LEVEL * level;
				if (request.amount() > max) {
					throw new RuleViolationException("%s restores at most %d hit points: %d is too many"
							.formatted(definition.key(), max, request.amount()));
				}
				int upToHalf = Math.max(0, user.effectiveMaxHp() / 2 - user.state().currentHp());
				change.heal(Math.min(request.amount(), upToHalf));
			}
			case "wild-shape" -> change.start(FeatureDefinitions.WILD_SHAPE);
			case "flexible-casting-creating-spell-slots" -> change.createdSlotLevel = request.slotLevel();
			case "flexible-casting-converting-spell-slot" -> change.recover("SORCERY_POINTS", request.slotLevel());
			case "elemental-affinity" -> {
				if (PassiveEffects.dragonAncestorDamageType(user.owner().featureChoices()).isEmpty()) {
					throw new RuleViolationException(
							"elemental-affinity needs a dragon ancestor: choose it in featureChoices (dragon-ancestor)");
				}
				change.start(PassiveEffects.ELEMENTAL_AFFINITY);
			}
			case "eldritch-master" -> change.pactSlotsRecovered = true;
			default -> {
				// only the resource or the slot: the effects on the turn are up to the frontend
			}
		}
		return change.outcome();
	}

	/**
	 * Lay on Hands spends the points asked; creating a spell slot costs the sorcery points of the
	 * class table for that level; the others their fixed cost.
	 */
	private static int resourceCost(FeatureDefinition definition, User user, Request request) {
		return switch (definition.id()) {
			case "lay-on-hands" -> request.amount();
			case "flexible-casting-creating-spell-slots" -> {
				ClassLevelValue cost = ClassLevelValue.valueOf("CREATING_SPELL_SLOT_COST_" + request.slotLevel());
				int points = user.owner().values().classValue(cost).orElse(0);
				if (points == 0) {
					throw new IllegalStateException("No cost for a level " + request.slotLevel() + " spell slot");
				}
				yield points;
			}
			default -> definition.resourceCost();
		};
	}

	private static String usedElsewhere(FeatureDefinition definition) {
		String key = definition.key();
		if (key.startsWith("metamagic-")) {
			return "is used when casting a spell (metamagic)";
		}
		if (key.startsWith("mystic-arcanum-")) {
			return "is used when casting a spell (method MYSTIC_ARCANUM)";
		}
		if (key.startsWith("eldritch-invocation-") && definition.kind() == FeatureKind.USE) {
			return "casts its spell with castSpell and the method FEATURE";
		}
		return USED_ELSEWHERE.get(definition.id());
	}

	private static boolean conscious(User user) {
		return user.state().status() == VitalStatus.CONSCIOUS && !user.conditions().contains(Condition.UNCONSCIOUS);
	}

	private static int saveDc(String id, User user) {
		return FeatureRules.saveDc(id, user.owner(), new FeatureRules.State(user.resources(), user.resourceUses(),
				user.activeEffects(), false, false, true));
	}

	/** The outcome being built. */
	private static final class Change {

		private final User user;
		private final Map<String, Integer> resourceUses = new HashMap<>();
		private List<Integer> slotsUsed;
		private final Set<String> startedEffects = new LinkedHashSet<>();
		private final Set<Condition> removedConditions = EnumSet.noneOf(Condition.class);
		private VitalState state;
		private boolean endsConcentration;
		private Integer createdSlotLevel;
		private boolean pactSlotsRecovered;
		private SpellCastRules.Damage damage;
		private AbilityKey saveAbility;
		private Integer saveDc;
		private Integer hpHealed;

		Change(User user) {
			this.user = user;
			this.slotsUsed = user.slotsUsed();
			this.state = user.state();
		}

		/** A resource without limit at this level (not among the resources) is not spent. */
		void spendResource(FeatureDefinition definition, int cost) {
			if (definition.resource() == null) {
				return;
			}
			ResourceDefinition resource = user.resources().stream()
					.filter(candidate -> candidate.key().equals(definition.resource()))
					.findFirst()
					.orElse(null);
			if (resource == null) {
				return;
			}
			int used = user.resourceUses().getOrDefault(resource.key(), 0);
			if (!resource.isCounter()) {
				int left = resource.max() - used;
				if (left < cost) {
					throw new RuleViolationException(cost == 1
							? "No %s left: %d of %d used".formatted(resource.key(), used, resource.max())
							: "%s needs %d %s: %d left".formatted(definition.key(), cost, resource.key(), left));
				}
			}
			resourceUses.put(resource.key(), used + cost);
		}

		/** A free spell slot of that level (not a pact slot), as for casting a spell. */
		void spendSlot(int level) {
			int max = user.maxSlots().get(level - 1);
			int used = user.slotsUsed().get(level - 1);
			if (max == 0) {
				throw new RuleViolationException("The character has no level " + level + " spell slots");
			}
			if (used >= max) {
				throw new RuleViolationException(
						"No level " + level + " spell slots left: " + used + " of " + max + " used");
			}
			slotsUsed = SpellSlotRules.spend(user.slotsUsed(), level);
		}

		/** Uses spent go back by the amount, down to 0 (the points above the maximum are lost). */
		void recover(String resourceKey, int amount) {
			int used = resourceUses.getOrDefault(resourceKey, user.resourceUses().getOrDefault(resourceKey, 0));
			resourceUses.put(resourceKey, Math.max(0, used - amount));
		}

		void start(String effect) {
			startedEffects.add(effect);
		}

		/** With the rules of healing: up to the effective maximum. */
		void heal(int amount) {
			VitalState healed = CombatRules.heal(state, amount, user.effectiveMaxHp());
			hpHealed = healed.currentHp() - user.state().currentHp();
			state = healed;
		}

		void save(AbilityKey ability, int dc) {
			saveAbility = ability;
			saveDc = dc;
		}

		Outcome outcome() {
			Effect effect = damage == null && saveAbility == null && hpHealed == null ? Effect.NONE
					: new Effect(damage, saveAbility, saveDc, hpHealed);
			return new Outcome(Map.copyOf(resourceUses), slotsUsed, Set.copyOf(startedEffects),
					Set.copyOf(removedConditions), state, endsConcentration, createdSlotLevel, pactSlotsRecovered, effect);
		}
	}
}
