package it.lorenzoscarpa.dnd.character;

import static org.assertj.core.api.Assertions.assertThat;

import it.lorenzoscarpa.dnd.TestcontainersConfiguration;
import java.util.Map;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * V2__combat_sheet.sql converts the characters saved with V1 (docs/decisions.md, "Migrazione dei
 * personaggi esistenti"). Flyway runs here on a separate schema: first up to V1, then the rows of
 * the old format are inserted, then up to the last version.
 *
 * <p>NOT_SUPPORTED disables the test transaction of @DataJpaTest: Flyway uses its own
 * connections and would not see rows that are not committed.
 */
@DataJpaTest
@Import(TestcontainersConfiguration.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class CombatSheetMigrationTest {

	private static final String SCHEMA = "migration_test";

	@Autowired
	private DataSource dataSource;

	@Autowired
	private JdbcTemplate jdbc;

	@BeforeEach
	@AfterEach
	void dropSchema() {
		jdbc.execute("drop schema if exists " + SCHEMA + " cascade");
	}

	@Test
	void existingCharactersAreConverted() {
		flyway("1").migrate();
		UUID user = UUID.randomUUID();
		jdbc.update("insert into " + SCHEMA + ".users (id, email, password_hash, display_name) values (?, ?, ?, ?)",
				user, "old@example.com", "hash", "Old user");
		UUID dwarf = insertCharacter(user, "DWARF", "Battle Master");
		UUID elf = insertCharacter(user, "ELF", "   ");
		UUID halfling = insertCharacter(user, "HALFLING", null);
		UUID gnome = insertCharacter(user, "GNOME", null);
		UUID dragonborn = insertCharacter(user, "DRAGONBORN", null);
		UUID human = insertCharacter(user, "HUMAN", "Champion");

		flyway(null).migrate();

		assertThat(row(dwarf)).containsEntry("subrace", "HILL_DWARF")
				.containsEntry("subclass", "CUSTOM")
				.containsEntry("custom_subclass_name", "Battle Master");
		assertThat(row(elf)).containsEntry("subrace", "HIGH_ELF")
				.containsEntry("subclass", null) // blank text = no subclass
				.containsEntry("custom_subclass_name", null);
		assertThat(row(halfling)).containsEntry("subrace", "LIGHTFOOT_HALFLING");
		assertThat(row(gnome)).containsEntry("subrace", "ROCK_GNOME");
		assertThat(row(dragonborn)).containsEntry("subrace", null)
				.containsEntry("draconic_ancestry", null); // the user sets it at the next PUT
		// Free text is never matched to an SRD subclass: it always becomes CUSTOM.
		assertThat(row(human)).containsEntry("subrace", null)
				.containsEntry("subclass", "CUSTOM")
				.containsEntry("custom_subclass_name", "Champion");
		assertThat(row(human)).containsEntry("armor_worn", "NONE")
				.containsEntry("shield_equipped", false)
				.containsEntry("hit_dice_spent", 0)
				.containsEntry("exhaustion", 0)
				.containsEntry("death_save_successes", 0)
				.containsEntry("death_save_failures", 0)
				.containsEntry("dead", false);
	}

	/** target null = up to the last migration. */
	private Flyway flyway(String target) {
		var configuration = Flyway.configure().dataSource(dataSource).schemas(SCHEMA);
		if (target != null) {
			configuration.target(target);
		}
		return configuration.load();
	}

	private UUID insertCharacter(UUID ownerId, String race, String subclass) {
		UUID id = UUID.randomUUID();
		jdbc.update("insert into " + SCHEMA + """
				.characters (id, owner_id, name, race, character_class, subclass, alignment,
				    str_score, dex_score, con_score, int_score, wis_score, cha_score,
				    armor_class, speed, max_hp, current_hp)
				values (?, ?, 'Hero', ?, 'FIGHTER', ?, 'NEUTRAL', 10, 10, 10, 10, 10, 10, 10, 30, 10, 10)
				""", id, ownerId, race, subclass);
		return id;
	}

	private Map<String, Object> row(UUID id) {
		return jdbc.queryForMap("select * from " + SCHEMA + ".characters where id = ?", id);
	}
}
