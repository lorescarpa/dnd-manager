package it.lorenzoscarpa.dnd.srd;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.api.model.Weapon;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

/** The weapon category of the catalog mirrors the one in api.yaml, as DomainEnumsTest does for the others. */
class SrdEnumsTest {

	@Test
	void weaponCategoryMatchesTheApi() {
		assertThat(Arrays.stream(SrdWeaponEntity.Category.values()).map(Enum::name))
				.containsExactlyElementsOf(Arrays.stream(Weapon.CategoryEnum.values()).map(Enum::name).toList());
	}
}
