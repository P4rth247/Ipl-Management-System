package com.ipl.model;

import com.ipl.interfaces.Reportable;

/**
 * Abstract base class for all IPL players.
 * Extends Person (Inheritance) and defines abstract role-specific behaviors (Abstraction & Polymorphism).
 */
public abstract class Player extends Person implements Reportable {
    private String teamName;
    private final PlayerStats stats;

    protected Player(String id, String name, String nationality, String teamName) {
        super(id, name, nationality);
        this.teamName = (teamName == null || teamName.isBlank()) ? "Unassigned" : teamName.trim();
        this.stats = new PlayerStats();
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = (teamName == null || teamName.isBlank()) ? "Unassigned" : teamName.trim();
    }

    public PlayerStats getStats() {
        return stats;
    }

    public abstract PlayerRole getRole();

    /**
     * Calculates a role-weighted tournament impact score.
     * Each concrete subclass overrides this with its own domain formula (Runtime Polymorphism).
     */
    public abstract double calculateImpactScore();

    /**
     * Returns a concise role-specific performance summary.
     */
    public abstract String getPerformanceSummary();

    @Override
    public String getRoleDescription() {
        return getRole().getDisplayName();
    }

    @Override
    public String toFormattedRow() {
        return String.format("%-22s | %-13s | %-26s | Mat:%3d | Runs:%5d | Wkts:%3d | Impact:%6.1f",
                truncate(getName(), 22),
                getRole().getDisplayName(),
                truncate(teamName, 26),
                stats.getMatchesPlayed(),
                stats.getRunsScored(),
                stats.getWicketsTaken(),
                calculateImpactScore());
    }

    @Override
    public String toDetailedReport() {
        return String.format(
                "Player ID       : %s%n" +
                "Name            : %s%n" +
                "Role            : %s%n" +
                "Current Team    : %s%n" +
                "Nationality     : %s%n" +
                "Matches Played  : %d%n" +
                "Batting         : %d runs (%d balls, SR: %.2f, Avg: %.2f, HS: %d, 4s: %d, 6s: %d, 50s/100s: %d/%d)%n" +
                "Bowling         : %d wkts (%s overs, Runs: %d, Econ: %.2f)%n" +
                "Fielding        : %d catches, %d stumpings, %d run-outs%n" +
                "POTM Awards     : %d%n" +
                "Impact Score    : %.2f%n" +
                "Summary         : %s",
                getId(), getName(), getRole().getDisplayName(), teamName, getNationality(),
                stats.getMatchesPlayed(),
                stats.getRunsScored(), stats.getBallsFaced(), stats.getStrikeRate(), stats.getBattingAverage(),
                stats.getHighestScore(), stats.getFours(), stats.getSixes(), stats.getFifties(), stats.getHundreds(),
                stats.getWicketsTaken(), stats.getOversBowledFormatted(), stats.getRunsConceded(), stats.getBowlingEconomy(),
                stats.getCatches(), stats.getStumpings(), stats.getRunOuts(),
                stats.getPlayerOfMatchAwards(),
                calculateImpactScore(),
                getPerformanceSummary()
        );
    }

    public static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }
}
