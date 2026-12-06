package com.ipl.model;

/**
 * Concrete Player subclass representing a Wicket-Keeper Batsman.
 */
public class WicketKeeper extends Player {
    public WicketKeeper(String id, String name, String nationality, String teamName) {
        super(id, name, nationality, teamName);
    }

    @Override
    public PlayerRole getRole() {
        return PlayerRole.WICKET_KEEPER;
    }

    @Override
    public double calculateImpactScore() {
        PlayerStats s = getStats();
        double battingPoints = s.getRunsScored() * 0.42 + s.getSixes() * 2.5;
        double keepingPoints = s.getCatches() * 10.0 + s.getStumpings() * 16.0 + s.getRunOuts() * 8.0;
        double awardBonus = s.getPlayerOfMatchAwards() * 25.0;
        return battingPoints + keepingPoints + awardBonus;
    }

    @Override
    public String getPerformanceSummary() {
        PlayerStats s = getStats();
        return String.format("%d runs (SR %.1f) & %d dismissals (%d ct, %d st)",
                s.getRunsScored(), s.getStrikeRate(), s.getCatches() + s.getStumpings(),
                s.getCatches(), s.getStumpings());
    }
}
