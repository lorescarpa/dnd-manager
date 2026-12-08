package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.Race;
import it.lorenzoscarpa.dnd.character.Subrace;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Immutable;

/** Racial trait (table {@code srd_traits}); read-only as {@link SrdSpellEntity}. */
@Entity
@Immutable
@Table(name = "srd_traits")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SrdTraitEntity {

	@Id
	private String key;

	private String name;

	private String description;

	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_trait_races", joinColumns = @JoinColumn(name = "trait_key"))
	private Set<Owner> owners = new HashSet<>();

	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_trait_spell_options", joinColumns = @JoinColumn(name = "trait_key"))
	@OrderBy("position")
	private List<SpellOption> spellOptions = new ArrayList<>();

	/** A race or a subrace with the trait (one of the two is null). */
	@Embeddable
	public record Owner(@Enumerated(EnumType.STRING) Race race, @Enumerated(EnumType.STRING) Subrace subrace) {
	}

	@Embeddable
	public record SpellOption(@Column(name = "spell_key") String spellKey, int position) {
	}
}
