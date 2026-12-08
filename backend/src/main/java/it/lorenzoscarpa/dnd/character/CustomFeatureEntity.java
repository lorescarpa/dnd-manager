package it.lorenzoscarpa.dnd.character;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Non-SRD feature written by the user (custom subclass, feat, house rule). Maps
 * {@code custom_features}. Unlike attacks, a feature keeps its id across updates when the client
 * sends it back, so its spent uses are not lost.
 */
@Entity
@Table(name = "custom_features")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA, not meant for application code
public class CustomFeatureEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Getter(AccessLevel.NONE)
	@Setter(AccessLevel.PACKAGE) // set by CharacterEntity.replaceCustomFeatures
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "character_id", nullable = false, updatable = false)
	private CharacterEntity character;

	/** Order sent by the client; set by CharacterEntity.replaceCustomFeatures. */
	@Setter(AccessLevel.PACKAGE)
	@Column(nullable = false)
	private int position;

	@Column(nullable = false)
	private String name;

	private String source;

	@Column(name = "min_level", nullable = false)
	private int minLevel;

	@Enumerated(EnumType.STRING)
	@Column(name = "action_cost", nullable = false)
	private ActionCost actionCost;

	/** Null = unlimited uses. */
	@Column(name = "max_uses")
	private Integer maxUses;

	/** Present exactly when maxUses is (checked by CharacterValidator and by the database). */
	@Enumerated(EnumType.STRING)
	private Recharge recharge;

	/** Changed by combat actions and rests; an edit only lowers it to the new maximum. */
	@Column(name = "uses_spent", nullable = false)
	private int usesSpent;

	private String description;

	public CustomFeatureEntity(String name, String source, int minLevel, ActionCost actionCost, Integer maxUses,
			Recharge recharge, String description) {
		edit(name, source, minLevel, actionCost, maxUses, recharge, description);
	}

	/**
	 * Replaces the fields written by the user. Spent uses above the new maximum are lowered to it;
	 * without a maximum nothing can be spent.
	 */
	public void edit(String name, String source, int minLevel, ActionCost actionCost, Integer maxUses,
			Recharge recharge, String description) {
		this.name = name;
		this.source = source;
		this.minLevel = minLevel;
		this.actionCost = actionCost;
		this.maxUses = maxUses;
		this.recharge = recharge;
		this.description = description;
		this.usesSpent = maxUses == null ? 0 : Math.min(usesSpent, maxUses);
	}

	/** Sets the spent uses (using the feature, or resetting it by hand); 0 ≤ value ≤ maxUses. */
	public void setUsesSpent(int value) {
		if (maxUses == null) {
			throw new RuleViolationException("The custom feature has unlimited uses: nothing to spend");
		}
		if (value > maxUses) {
			throw new RuleViolationException("usesSpent must be at most maxUses (" + maxUses + ")");
		}
		this.usesSpent = value;
	}

	/** Back to 0 spent uses if the feature recharges with one of the given rests; true if changed. */
	boolean recharge(Set<Recharge> rests) {
		if (recharge == null || !rests.contains(recharge) || usesSpent == 0) {
			return false;
		}
		usesSpent = 0;
		return true;
	}
}
