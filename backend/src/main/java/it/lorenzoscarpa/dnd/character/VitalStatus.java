package it.lorenzoscarpa.dnd.character;

/** Computed from HP, death saves and the dead flag. See VitalStatus in api.yaml. */
public enum VitalStatus {
	CONSCIOUS, UNCONSCIOUS, STABLE, DEAD
}
