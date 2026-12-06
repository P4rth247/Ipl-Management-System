package com.ipl.model;

/**
 * Concrete Player subclass representing a specialist Bowler.
 */
public class Bowler extends Player {
    private String bowlingStyle;

    public Bowler(String id, String name, String nationality, String teamName) {
        this(id, name, nationality, teamName, "Right-Arm Pace/Spin");
    }

    public Bowler(String id, String name, String nationality, String teamName, String bowlingStyle) {
        super(id, name, nationality, teamName);
        this.bowlingStyle = (bowlingStyle == null || bowlingStyle.isBlank()) ? "Right-Arm Pace/Spin" : bowlingStyle.trim();
    }

    public String getBowlingStyle() {
        return bowlingStyle;
    }

    public void setBowlingStyle(String bowlingStyle) {
        this.bowlingStyle = bowlingStyle;
    }

    @Override
    public PlayerRole getRole() {
        return PlayerRole.BOWLER;
    }

    @Override
    public double calculateImpactScore() {
        PlayerStats s = getStats();
        double wicketPoints = s.getWicketsTaken() * 24.0;
        double economyBonus = (s.getBallsBowled() >= 60) ? Math.max(0, 8.5 - s.getBowlingEconomy()) * 35.0 : 0.0;
        double awardBonus = s.getPlayerOfMatchAwards() * 25.0;
        return wicketPoints + economyBonus + s.getCatches() * 5.0 + awardBonus;
    }

    @Override
    public String getPerformanceSummary() {
        PlayerStats s = getStats();
        return String.format("%d wickets in %s overs (Econ %.2f)",
                s.getWicketsTaken(), s.getOversBowledFormatted(), s.getBowlingEconomy());
    }
}
