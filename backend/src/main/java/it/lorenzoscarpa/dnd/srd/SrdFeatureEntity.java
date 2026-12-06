package it.lorenzoscarpa.dnd.srd;

import it.lorenzoscarpa.dnd.character.CharacterClass;
import it.lorenzoscarpa.dnd.character.Subclass;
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
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Immutable;

/**
 * SRD class or subclass feature (table {@code srd_features}); read-only as {@link SrdSpellEntity}.
 * A feature with a parent is an option of another one (e.g. a fighting style): only features
 * without a parent are listed, their options are in {@link #getOptions()}.
 */
@Entity
@Immutable
@Table(name = "srd_features")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SrdFeatureEntity {

	@Id
	private String key;

	private String name;

	@Enumerated(EnumType.STRING)
	@Column(name = "character_class")
	private CharacterClass characterClass;

	@Enumerated(EnumType.STRING)
	private Subclass subclass;

	private int level;

	private String description;

	@Column(name = "parent_key")
	private String parentKey;

	/** Number of choices allowed from each level; empty for features without choices. */
	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_feature_choice_counts", joinColumns = @JoinColumn(name = "feature_key"))
	@OrderBy("level")
	private List<ChoiceCount> choiceCounts = new ArrayList<>();

	@ElementCollection
	@Fetch(FetchMode.SUBSELECT)
	@CollectionTable(name = "srd_feature_options", joinColumns = @JoinColumn(name = "feature_key"))
	@OrderBy("position")
	private List<Option> options = new ArrayList<>();

	/**
	 * @Embeddable: a value with several fields stored in the rows of the collection table, without
	 * an id of its own (unlike an entity).
	 */
	@Embeddable
	@Getter
	@NoArgsConstructor(access = AccessLevel.PROTECTED)
	public static class ChoiceCount {

		private int level;

		private int count;
	}

	/** An option and the prerequisites it has (e.g. an eldritch invocation that needs a level). */
	@Embeddable
	@Getter
	@NoArgsConstructor(access = AccessLevel.PROTECTED)
	public static class Option {

		@Column(name = "option_key")
		private String key;

		private int position;

		private String name;

		private String description;

		@Column(name = "min_level")
		private Integer minLevel;

		@Column(name = "required_feature")
		private String requiredFeature;

		@Column(name = "required_spell")
		private String requiredSpell;
	}
}
