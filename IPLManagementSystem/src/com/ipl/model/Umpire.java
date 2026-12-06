package com.ipl.model;

/**
 * Concrete Person subclass representing an IPL Match Umpire.
 */
public class Umpire extends Person {
    private int matchesOfficiated;

    public Umpire(String id, String name, String nationality) {
        super(id, name, nationality);
    }

    public int getMatchesOfficiated() {
        return matchesOfficiated;
    }

    public void incrementMatchesOfficiated() {
        this.matchesOfficiated++;
    }

    @Override
    public String getRoleDescription() {
        return "Match Umpire";
    }
}
