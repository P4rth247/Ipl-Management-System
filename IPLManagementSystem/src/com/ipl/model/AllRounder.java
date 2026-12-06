package com.ipl.model;

/**
 * Concrete Player subclass representing a multi-dimensional All-Rounder.
 */
public class AllRounder extends Player {
    public AllRounder(String id, String name, String nationality, String teamName) {
        super(id, name, nationality, teamName);
    }

    @Override
    public PlayerRole getRole() {
        return PlayerRole.ALL_ROUNDER;
    }

    @Override
    public double calculateImpactScore() {
        PlayerStats s = getStats();
        double battingPoints = s.getRunsScored() * 0.42 + s.getSixes() * 2.5;
        double bowlingPoints = s.getWicketsTaken() * 22.0;
        double fieldingPoints = (s.getCatches() + s.getRunOuts()) * 6.0;
        double awardBonus = s.getPlayerOfMatchAwards() * 25.0;
        return battingPoints + bowlingPoints + fieldingPoints + awardBonus;
    }

    @Override
    public String getPerformanceSummary() {
        PlayerStats s = getStats();
        return String.format("%d runs (SR %.1f) & %d wkts (Econ %.2f)",
                s.getRunsScored(), s.getStrikeRate(), s.getWicketsTaken(), s.getBowlingEconomy());
    }
}
