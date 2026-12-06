package com.ipl.model;

/**
 * Concrete Player subclass representing a specialist Batsman.
 */
public class Batsman extends Player {
    private String battingStyle;

    public Batsman(String id, String name, String nationality, String teamName) {
        this(id, name, nationality, teamName, "Right-Handed");
    }

    public Batsman(String id, String name, String nationality, String teamName, String battingStyle) {
        super(id, name, nationality, teamName);
        this.battingStyle = (battingStyle == null || battingStyle.isBlank()) ? "Right-Handed" : battingStyle.trim();
    }

    public String getBattingStyle() {
        return battingStyle;
    }

    public void setBattingStyle(String battingStyle) {
        this.battingStyle = battingStyle;
    }

    @Override
    public PlayerRole getRole() {
        return PlayerRole.BATSMAN;
    }

    @Override
    public double calculateImpactScore() {
        PlayerStats s = getStats();
        double baseScore = s.getRunsScored() * 0.45 + s.getFours() * 1.5 + s.getSixes() * 3.0;
        double strikeRateBonus = (s.getBallsFaced() >= 50) ? Math.max(0, s.getStrikeRate() - 115.0) * 1.2 : 0.0;
        double awardBonus = s.getPlayerOfMatchAwards() * 25.0;
        return baseScore + strikeRateBonus + awardBonus;
    }

    @Override
    public String getPerformanceSummary() {
        PlayerStats s = getStats();
        return String.format("%d runs @ SR %.1f (%d fours, %d sixes)",
                s.getRunsScored(), s.getStrikeRate(), s.getFours(), s.getSixes());
    }
}
