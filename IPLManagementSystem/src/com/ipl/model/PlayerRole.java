package com.ipl.model;

/**
 * Enumeration of specialized cricket roles for IPL players.
 */
public enum PlayerRole {
    BATSMAN("Batsman"),
    BOWLER("Bowler"),
    ALL_ROUNDER("All-Rounder"),
    WICKET_KEEPER("Wicket-Keeper");

    private final String displayName;

    PlayerRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static PlayerRole fromString(String value) {
        if (value == null) {
            return BATSMAN;
        }
        String normalized = value.trim().toUpperCase().replace("-", "_").replace(" ", "_");
        for (PlayerRole role : values()) {
            if (role.name().equals(normalized) || role.displayName.equalsIgnoreCase(value.trim())) {
                return role;
            }
        }
        return BATSMAN;
    }
}
