package com.ipl.model;

/**
 * Abstract base class representing any person participating in the IPL ecosystem
 * (players, umpires, coaches).
 * Demonstrates Abstraction and Encapsulation.
 */
public abstract class Person {
    private final String id;
    private String name;
    private String nationality;

    protected Person(String id, String name, String nationality) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Person ID cannot be null or blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Person name cannot be null or blank.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.nationality = (nationality == null || nationality.isBlank()) ? "Unknown" : nationality.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Person name cannot be null or blank.");
        }
        this.name = name.trim();
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = (nationality == null || nationality.isBlank()) ? "Unknown" : nationality.trim();
    }

    /**
     * Returns a concise description of the person's role in the tournament.
     */
    public abstract String getRoleDescription();

    @Override
    public String toString() {
        return String.format("%s [%s] (%s)", name, id, getRoleDescription());
    }
}
