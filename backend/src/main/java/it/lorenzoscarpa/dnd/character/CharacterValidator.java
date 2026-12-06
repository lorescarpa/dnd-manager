package it.lorenzoscarpa.dnd.character;

import it.lorenzoscarpa.dnd.common.error.InvalidField;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Rules of docs/domain.md that involve more than one field of the sheet. Pure: it reads a
 * character already filled from the request and returns the invalid fields (empty = valid).
 *
 * <p>Checking the entity instead of the request works for create and update alike. When a rule
 * fails, the service throws and the transaction rolls back, so the changed entity is never saved.
 */
final class CharacterValidator {

	private CharacterValidator() {
	}

	/**
	 * Checks what must hold before the request is applied to the character: the ids of the custom
	 * features must be of this character (and not repeated), and the lists that need the SRD
	 * catalog must be empty until it is imported.
	 */
	static List<InvalidField> checkRequestReferences(boolean hasFeatureChoices, boolean hasSpells,
			List<UUID> customFeatureIds, Set<UUID> existingFeatureIds) {
		List<InvalidField> errors = new ArrayList<>();
		if (hasFeatureChoices) {
			errors.add(new InvalidField("featureChoices", "SRD data is not available yet: must be empty"));
		}
		if (hasSpells) {
			errors.add(new InvalidField("spells", "SRD data is not available yet: must be empty"));
		}
		Set<UUID> seen = new HashSet<>();
		for (int i = 0; i < customFeatureIds.size(); i++) {
			UUID id = customFeatureIds.get(i);
			if (id == null) {
				continue;
			}
			if (!existingFeatureIds.contains(id)) {
				errors.add(new InvalidField("customFeatures[" + i + "].id", "is not a custom feature of this character"));
			} else if (!seen.add(id)) {
				errors.add(new InvalidField("customFeatures[" + i + "].id", "is repeated"));
			}
		}
		return errors;
	}

	static List<InvalidField> validate(CharacterEntity character) {
		List<InvalidField> errors = new ArrayList<>();
		checkSubrace(character, errors);
		checkDraconicAncestry(character, errors);
		checkSubclass(character, errors);
		checkExpertise(character, errors);
		checkCurrentHp(character, errors);
		checkAttacks(character.getAttacks(), errors);
		checkCustomFeatures(character.getCustomFeatures(), errors);
		errors.sort(Comparator.comparing(InvalidField::field));
		return errors;
	}

	private static void checkSubrace(CharacterEntity character, List<InvalidField> errors) {
		Race race = character.getRace();
		Optional<Subrace> expected = Subrace.of(race);
		Subrace subrace = character.getSubrace();
		if (expected.isEmpty() && subrace != null) {
			errors.add(new InvalidField("subrace", "must be absent for " + race));
		} else if (expected.isPresent() && subrace != expected.get()) {
			errors.add(new InvalidField("subrace", "must be " + expected.get() + " for " + race));
		}
	}

	private static void checkDraconicAncestry(CharacterEntity character, List<InvalidField> errors) {
		boolean dragonborn = character.getRace() == Race.DRAGONBORN;
		if (dragonborn && character.getDraconicAncestry() == null) {
			errors.add(new InvalidField("draconicAncestry", "is required for DRAGONBORN"));
		} else if (!dragonborn && character.getDraconicAncestry() != null) {
			errors.add(new InvalidField("draconicAncestry", "must be absent for " + character.getRace()));
		}
	}

	private static void checkSubclass(CharacterEntity character, List<InvalidField> errors) {
		Subclass subclass = character.getSubclass();
		CharacterClass characterClass = character.getCharacterClass();
		if (subclass != null && !subclass.belongsTo(characterClass)) {
			errors.add(new InvalidField("subclass", "is not a subclass of " + characterClass));
		} else if (subclass != null && character.getLevel() < characterClass.subclassLevel()) {
			errors.add(new InvalidField("subclass",
					"is available from level " + characterClass.subclassLevel() + " for " + characterClass));
		}
		boolean custom = subclass == Subclass.CUSTOM;
		if (custom && character.getCustomSubclassName() == null) {
			errors.add(new InvalidField("customSubclassName", "is required when subclass is CUSTOM"));
		} else if (!custom && character.getCustomSubclassName() != null) {
			errors.add(new InvalidField("customSubclassName", "must be absent unless subclass is CUSTOM"));
		}
	}

	private static void checkExpertise(CharacterEntity character, List<InvalidField> errors) {
		if (!character.getSkillProficiencies().containsAll(character.getSkillExpertise())) {
			errors.add(new InvalidField("skillExpertise", "must be a subset of skillProficiencies"));
			return;
		}
		int max = CharacterRules.maxExpertise(character.getCharacterClass(), character.getLevel());
		if (character.getSkillExpertise().size() > max) {
			errors.add(new InvalidField("skillExpertise", "allows at most " + max + " skills for "
					+ character.getCharacterClass() + " at level " + character.getLevel()));
		}
	}

	/** The message keeps the simpler wording when exhaustion does not halve the maximum. */
	private static void checkCurrentHp(CharacterEntity character, List<InvalidField> errors) {
		int effectiveMaxHp = CharacterRules.effectiveMaxHp(character.getMaxHp(), character.getExhaustion());
		if (character.getCurrentHp() > effectiveMaxHp) {
			errors.add(new InvalidField("currentHp", effectiveMaxHp == character.getMaxHp()
					? "must be less than or equal to maxHp"
					: "must be less than or equal to maxHp halved (exhaustion 4 or more): " + effectiveMaxHp));
		}
	}

	private static void checkAttacks(List<AttackEntity> attacks, List<InvalidField> errors) {
		for (int i = 0; i < attacks.size(); i++) {
			AttackEntity attack = attacks.get(i);
			String prefix = "attacks[" + i + "].";
			if (attack.getVersatileDie() != null && !attack.getProperties().contains(WeaponProperty.VERSATILE)) {
				errors.add(new InvalidField(prefix + "versatileDie", "requires the VERSATILE property"));
			}
			if (attack.getLongRange() != null
					&& (attack.getNormalRange() == null || attack.getLongRange() < attack.getNormalRange())) {
				errors.add(new InvalidField(prefix + "longRange",
						"requires normalRange and must be greater than or equal to it"));
			}
			// Temporary, until the SRD catalog is imported: there is nothing to check the key against.
			if (attack.getSrdWeapon() != null) {
				errors.add(new InvalidField(prefix + "srdWeapon", "SRD data is not available yet: must be absent"));
			}
		}
	}

	private static void checkCustomFeatures(List<CustomFeatureEntity> features, List<InvalidField> errors) {
		for (int i = 0; i < features.size(); i++) {
			CustomFeatureEntity feature = features.get(i);
			if (feature.getMaxUses() != null && feature.getRecharge() == null) {
				errors.add(new InvalidField("customFeatures[" + i + "].recharge", "is required with maxUses"));
			} else if (feature.getMaxUses() == null && feature.getRecharge() != null) {
				errors.add(new InvalidField("customFeatures[" + i + "].recharge", "must be absent without maxUses"));
			}
		}
	}
}
