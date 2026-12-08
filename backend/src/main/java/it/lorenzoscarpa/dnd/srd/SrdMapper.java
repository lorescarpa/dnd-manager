package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.api.model.Feature;
import it.lorenzoscarpa.dnd.api.model.FeatureChoiceRule;
import it.lorenzoscarpa.dnd.api.model.FeatureChoiceRuleCountByLevelInner;
import it.lorenzoscarpa.dnd.api.model.FeatureOption;
import it.lorenzoscarpa.dnd.api.model.Spell;
import it.lorenzoscarpa.dnd.api.model.SpellSummary;
import it.lorenzoscarpa.dnd.api.model.Weapon;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Catalog entities → API DTOs. Enum constants have the same names on both sides (checked by
 * DomainEnumsTest), so they are converted by name. Sets come out in enum order, so the response
 * does not depend on the order of a hash set.
 */
final class SrdMapper {

	private SrdMapper() {
	}

	static SpellSummary toSummary(SrdSpellEntity spell) {
		return new SpellSummary()
				.key(spell.getKey())
				.name(spell.getName())
				.level(spell.getLevel())
				.school(spell.getSchool())
				.castingTime(spell.getCastingTime())
				.ritual(spell.isRitual())
				.concentration(spell.isConcentration())
				.classes(convertAll(spell.getClasses(), it.lorenzoscarpa.dnd.api.model.CharacterClass.class))
				.subclasses(convertAll(spell.getSubclasses(), it.lorenzoscarpa.dnd.api.model.Subclass.class));
	}

	static Spell toSpell(SrdSpellEntity spell) {
		List<Spell.ComponentsEnum> components = new ArrayList<>();
		if (spell.isVerbal()) {
			components.add(Spell.ComponentsEnum.V);
		}
		if (spell.isSomatic()) {
			components.add(Spell.ComponentsEnum.S);
		}
		if (spell.isMaterial()) {
			components.add(Spell.ComponentsEnum.M);
		}
		return new Spell()
				.key(spell.getKey())
				.name(spell.getName())
				.level(spell.getLevel())
				.school(spell.getSchool())
				.castingTime(spell.getCastingTime())
				.ritual(spell.isRitual())
				.concentration(spell.isConcentration())
				.classes(convertAll(spell.getClasses(), it.lorenzoscarpa.dnd.api.model.CharacterClass.class))
				.subclasses(convertAll(spell.getSubclasses(), it.lorenzoscarpa.dnd.api.model.Subclass.class))
				.range(spell.getRange())
				.components(components)
				.material(spell.getMaterialDescription())
				.duration(spell.getDuration())
				.description(spell.getDescription())
				.higherLevel(spell.getHigherLevel());
	}

	static Weapon toWeapon(SrdWeaponEntity weapon) {
		return new Weapon()
				.key(weapon.getKey())
				.name(weapon.getName())
				.category(Weapon.CategoryEnum.valueOf(weapon.getCategory().name()))
				.kind(convert(weapon.getKind(), it.lorenzoscarpa.dnd.api.model.AttackKind.class))
				.damageDiceCount(weapon.getDamageDiceCount())
				.damageDie(convert(weapon.getDamageDie(), it.lorenzoscarpa.dnd.api.model.Die.class))
				.versatileDie(weapon.getVersatileDie() == null
						? null
						: convert(weapon.getVersatileDie(), it.lorenzoscarpa.dnd.api.model.Die.class))
				.damageType(convert(weapon.getDamageType(), it.lorenzoscarpa.dnd.api.model.DamageType.class))
				.properties(convertAll(weapon.getProperties(), it.lorenzoscarpa.dnd.api.model.WeaponProperty.class))
				.normalRange(weapon.getNormalRange())
				.longRange(weapon.getLongRange());
	}

	static Feature toFeature(SrdFeatureEntity feature) {
		FeatureChoiceRule choice = null;
		if (!feature.getChoiceCounts().isEmpty()) {
			choice = new FeatureChoiceRule()
					.countByLevel(feature.getChoiceCounts().stream()
							.map(count -> new FeatureChoiceRuleCountByLevelInner(count.getLevel(), count.getCount()))
							.toList())
					.options(feature.getOptions().stream()
							.map(option -> new FeatureOption(option.getKey(), option.getName(), option.getDescription()))
							.toList());
		}
		return new Feature()
				.key(feature.getKey())
				.name(feature.getName())
				.characterClass(convert(feature.getCharacterClass(), it.lorenzoscarpa.dnd.api.model.CharacterClass.class))
				.subclass(feature.getSubclass() == null
						? null
						: convert(feature.getSubclass(), it.lorenzoscarpa.dnd.api.model.Subclass.class))
				.level(feature.getLevel())
				.description(feature.getDescription())
				.choice(choice);
	}

	private static <T extends Enum<T>> T convert(Enum<?> source, Class<T> target) {
		return Enum.valueOf(target, source.name());
	}

	private static <E extends Enum<E>, T extends Enum<T>> List<T> convertAll(Collection<E> source, Class<T> target) {
		return source.stream().sorted().map(value -> convert(value, target)).toList();
	}
}
