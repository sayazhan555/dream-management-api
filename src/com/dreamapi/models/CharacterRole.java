package com.dreamapi.models;
/**
 * Enum representing the role of a character in a dream
 * Matches the database CHECK constraint
 */
public enum CharacterRole {
    PROTAGONIST,    // Main.java character (often the dreamer)
    ANTAGONIST,     // Opposing force/villain
    GUIDE,          // Helpful character providing guidance
    OBSERVER,       // Passive character just watching
    OTHER;          // Any other role

    /**
     * Get human-readable description of the role
     */
    public String getDescription() {
        switch (this) {
            case PROTAGONIST:
                return "Main.java character in the dream";
            case ANTAGONIST:
                return "Opposing force or villain";
            case GUIDE:
                return "Helpful guide providing direction";
            case OBSERVER:
                return "Passive observer in the dream";
            case OTHER:
            default:
                return "Supporting character";
        }
    }

    /**
     * Convert string to CharacterRole enum
     * @param role String representation
     * @return CharacterRole enum value
     */
    public static CharacterRole fromString(String role) {
        if (role == null) {
            return OTHER;
        }

        try {
            return CharacterRole.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            return OTHER;
        }
    }

    @Override
    public String toString() {
        return this.name();
    }
}
