package it.lorenzoscarpa.dnd.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The mapper converts between domain and generated API enums by name, so both must define the
 * same constants. This test fails when api.yaml and the domain enums drift apart.
 */
class DomainEnumsTest {

	static Stream<Arguments> enumPairs() {
		return Stream.of(
				Arguments.of(Race.class, it.lorenzoscarpa.dnd.api.model.Race.class),
				Arguments.of(CharacterClass.class, it.lorenzoscarpa.dnd.api.model.CharacterClass.class),
				Arguments.of(Alignment.class, it.lorenzoscarpa.dnd.api.model.Alignment.class),
				Arguments.of(AbilityKey.class, it.lorenzoscarpa.dnd.api.model.AbilityKey.class),
				Arguments.of(SkillKey.class, it.lorenzoscarpa.dnd.api.model.SkillKey.class),
				Arguments.of(Subrace.class, it.lorenzoscarpa.dnd.api.model.Subrace.class),
				Arguments.of(DraconicAncestry.class, it.lorenzoscarpa.dnd.api.model.DraconicAncestry.class),
				Arguments.of(Subclass.class, it.lorenzoscarpa.dnd.api.model.Subclass.class),
				Arguments.of(ArmorCategory.class, it.lorenzoscarpa.dnd.api.model.ArmorCategory.class),
				Arguments.of(DamageType.class, it.lorenzoscarpa.dnd.api.model.DamageType.class),
				Arguments.of(Die.class, it.lorenzoscarpa.dnd.api.model.Die.class),
				Arguments.of(AttackKind.class, it.lorenzoscarpa.dnd.api.model.AttackKind.class),
				Arguments.of(WeaponProperty.class, it.lorenzoscarpa.dnd.api.model.WeaponProperty.class),
				Arguments.of(ActionCost.class, it.lorenzoscarpa.dnd.api.model.ActionCost.class),
				Arguments.of(Recharge.class, it.lorenzoscarpa.dnd.api.model.Recharge.class),
				Arguments.of(Condition.class, it.lorenzoscarpa.dnd.api.model.Condition.class),
				Arguments.of(VitalStatus.class, it.lorenzoscarpa.dnd.api.model.VitalStatus.class),
				Arguments.of(CastMethod.class, it.lorenzoscarpa.dnd.api.model.CastMethod.class),
				Arguments.of(FeatureKind.class, it.lorenzoscarpa.dnd.api.model.FeatureKind.class));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("enumPairs")
	void domainEnumMatchesApiEnum(Class<? extends Enum<?>> domain, Class<? extends Enum<?>> api) {
		assertEquals(names(api), names(domain));
	}

	@Test
	void baseSpeedIs25ForSmallRacesAnd30ForOthers() {
		List<Race> slow = List.of(Race.DWARF, Race.GNOME, Race.HALFLING);
		for (Race race : Race.values()) {
			assertEquals(slow.contains(race) ? 25 : 30, race.baseSpeed(), race.name());
		}
	}

	@Test
	void eachRaceHasAtMostOneSubrace() {
		assertEquals(Optional.of(Subrace.HILL_DWARF), Subrace.of(Race.DWARF));
		assertEquals(Optional.of(Subrace.HIGH_ELF), Subrace.of(Race.ELF));
		assertEquals(Optional.of(Subrace.LIGHTFOOT_HALFLING), Subrace.of(Race.HALFLING));
		assertEquals(Optional.of(Subrace.ROCK_GNOME), Subrace.of(Race.GNOME));
		assertEquals(Optional.empty(), Subrace.of(Race.HUMAN));
	}

	/** One SRD subclass per class, plus CUSTOM that belongs to all of them. */
	@Test
	void everyClassHasExactlyOneSrdSubclass() {
		for (CharacterClass characterClass : CharacterClass.values()) {
			long srd = Arrays.stream(Subclass.values())
					.filter(subclass -> subclass != Subclass.CUSTOM && subclass.belongsTo(characterClass))
					.count();
			assertEquals(1, srd, characterClass.name());
			assertTrue(Subclass.CUSTOM.belongsTo(characterClass));
		}
	}

	private static List<String> names(Class<? extends Enum<?>> type) {
		return Arrays.stream(type.getEnumConstants()).map(Enum::name).sorted().toList();
	}
}
