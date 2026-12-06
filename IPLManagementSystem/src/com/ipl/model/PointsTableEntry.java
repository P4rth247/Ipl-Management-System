package com.ipl.model;

/**
 * Represents a row in a season's IPL Points Table, including Net Run Rate (NRR).
 * Implements Comparable for standard IPL standings sorting.
 */
public class PointsTableEntry implements Comparable<PointsTableEntry> {
    private final String teamName;
    private int played;
    private int won;
    private int lost;
    private int tied;
    private int noResult;
    private int points;
    private int runsFor;
    private int ballsFaced;
    private int runsAgainst;
    private int ballsBowled;

    public PointsTableEntry(String teamName) {
        this.teamName = teamName;
    }

    public void addMatchResult(boolean isWinner, boolean isTie, boolean isNoResult) {
        played++;
        if (isNoResult) {
            noResult++;
            points += 1;
        } else if (isTie) {
            tied++;
            if (isWinner) {
                won++;
                points += 2;
            } else {
                lost++;
            }
        } else if (isWinner) {
            won++;
            points += 2;
        } else {
            lost++;
        }
    }

    public void addNetRunRateContribution(int runsScored, int ballsFacedForNRR, int runsConceded, int ballsBowledForNRR) {
        this.runsFor += runsScored;
        this.ballsFaced += ballsFacedForNRR;
        this.runsAgainst += runsConceded;
        this.ballsBowled += ballsBowledForNRR;
    }

    public String getTeamName() { return teamName; }
    public int getPlayed() { return played; }
    public int getWon() { return won; }
    public int getLost() { return lost; }
    public int getTied() { return tied; }
    public int getNoResult() { return noResult; }
    public int getPoints() { return points; }

    public double getNetRunRate() {
        if (ballsFaced == 0 || ballsBowled == 0) {
            return 0.0;
        }
        double runRateFor = (runsFor * 6.0) / ballsFaced;
        double runRateAgainst = (runsAgainst * 6.0) / ballsBowled;
        return runRateFor - runRateAgainst;
    }

    @Override
    public int compareTo(PointsTableEntry other) {
        int cmp = Integer.compare(other.points, this.points);
        if (cmp != 0) return cmp;
        cmp = Double.compare(other.getNetRunRate(), this.getNetRunRate());
        if (cmp != 0) return cmp;
        return Integer.compare(other.won, this.won);
    }

    public String toFormattedRow(int rank) {
        return String.format("%-3d | %-30s | %3d | %3d | %3d | %3d | %4d | %+6.3f",
                rank, Player.truncate(teamName, 30), played, won, lost, noResult, points, getNetRunRate());
    }
}
