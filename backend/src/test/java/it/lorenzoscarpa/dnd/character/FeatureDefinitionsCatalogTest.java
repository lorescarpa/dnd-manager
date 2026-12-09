package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import it.lorenzoscarpa.dnd.srd.CatalogClassFeature;
import it.lorenzoscarpa.dnd.srd.SrdCatalog;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * The feature tables of docs/domain.md ({@link FeatureDefinitions}) against the SRD data: no
 * definition without its catalog row, no SRD feature or trait left out without a reason.
 */
@DataJpaTest
@Import({ TestcontainersConfiguration.class, SrdCatalog.class })
class FeatureDefinitionsCatalogTest {

	@Autowired
	private SrdCatalog catalog;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void everyDefinitionIsAFeatureOrATrait() {
		Set<String> keys = new HashSet<>(jdbc.queryForList("select key from srd_features", String.class));
		keys.addAll(jdbc.queryForList("select key from srd_traits", String.class));

		assertThat(keys).containsAll(FeatureDefinitions.keys());
	}

	@Test
	void everyFeatureIsDefinedAContainerOrExcluded() {
		List<String> features = jdbc.queryForList("select key from srd_features", String.class);

		assertThat(features).allSatisfy(key -> assertThat(
				FeatureDefinitions.keys().contains(key) || FeatureDefinitions.CONTAINERS.contains(key)
						|| FeatureDefinitions.isExcluded(key))
				.as(key)
				.isTrue());
	}

	@Test
	void noFeatureIsDefinedAndExcludedOrAContainer() {
		assertThat(FeatureDefinitions.keys())
				.noneMatch(FeatureDefinitions::isExcluded)
				.noneMatch(FeatureDefinitions.CONTAINERS::contains);
	}

	@Test
	void everyTraitIsDefined() {
		assertThat(FeatureDefinitions.keys())
				.containsAll(jdbc.queryForList("select key from srd_traits", String.class));
	}

	@Test
	void containersHaveFeatureOptionsAndEveryOptionIsDefined() {
		List<CatalogClassFeature> features = Arrays.stream(CharacterClass.values())
				.flatMap(characterClass -> catalog.classFeatures(characterClass).stream())
				.toList();

		assertThat(features.stream().map(CatalogClassFeature::key)).containsAll(FeatureDefinitions.CONTAINERS);
		assertThat(features)
				.filteredOn(feature -> FeatureDefinitions.CONTAINERS.contains(feature.key()))
				.allSatisfy(container -> assertThat(container.optionKeys())
						.isNotEmpty()
						.allSatisfy(option -> assertThat(FeatureDefinitions.find(option)).as(option).isPresent()));
	}

	@Test
	void theOtherFeaturesWithOptionsHaveValuesNotFeatures() {
		// favored enemies, terrains: plain values, shown as the feature itself
		Set<String> featureKeys = new HashSet<>(jdbc.queryForList("select key from srd_features", String.class));
		List<CatalogClassFeature> withValues = Arrays.stream(CharacterClass.values())
				.flatMap(characterClass -> catalog.classFeatures(characterClass).stream())
				.filter(feature -> !feature.optionKeys().isEmpty())
				.filter(feature -> !FeatureDefinitions.CONTAINERS.contains(feature.key()))
				.filter(feature -> !FeatureDefinitions.isExcluded(feature.key()))
				.toList();

		assertThat(withValues).extracting(CatalogClassFeature::key).containsExactlyInAnyOrder(
				"favored-enemy-1-type", "favored-enemy-2-types", "favored-enemy-3-enemies",
				"natural-explorer-1-terrain-type", "natural-explorer-2-terrain-types", "natural-explorer-3-terrain-types");
		assertThat(withValues).allSatisfy(feature -> assertThat(featureKeys).doesNotContainAnyElementsOf(feature.optionKeys()));
	}

	@Test
	void classFeaturesAreSortedByLevelAndName() {
		List<CatalogClassFeature> features = catalog.classFeatures(CharacterClass.BARD);

		assertThat(features).isSortedAccordingTo((a, b) -> a.level() != b.level()
				? Integer.compare(a.level(), b.level()) : a.name().compareTo(b.name()));
		assertThat(features).filteredOn(feature -> feature.key().equals("bardic-inspiration-d6"))
				.singleElement()
				.satisfies(feature -> {
					assertThat(feature.name()).isEqualTo("Bardic Inspiration (d6)");
					assertThat(feature.level()).isEqualTo(1);
					assertThat(feature.subclass()).isNull();
				});
	}
}
