package com.ipl.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Encapsulates batting, bowling, and fielding statistics for a player.
 * Aggregates ball-by-ball metrics cleanly while protecting internal invariants.
 */
public class PlayerStats {
    private final Set<Integer> matchIds = new HashSet<>();
    private final Map<Integer, Integer> runsPerMatch = new HashMap<>();

    // Batting
    private int runsScored;
    private int ballsFaced;
    private int fours;
    private int sixes;
    private int dismissals;
    private int highestScore;
    private int fifties;
    private int hundreds;

    // Bowling
    private int ballsBowled;
    private int runsConceded;
    private int wicketsTaken;

    // Fielding
    private int catches;
    private int stumpings;
    private int runOuts;

    // Awards
    private int playerOfMatchAwards;

    public void recordMatchParticipation(int matchId) {
        matchIds.add(matchId);
    }

    public void recordBattingBall(int matchId, int batsmanRuns, boolean isWide) {
        matchIds.add(matchId);
        runsScored += batsmanRuns;
        if (!isWide) {
            ballsFaced++;
        }
        if (batsmanRuns == 4) {
            fours++;
        } else if (batsmanRuns == 6) {
            sixes++;
        }
        int matchRuns = runsPerMatch.getOrDefault(matchId, 0) + batsmanRuns;
        runsPerMatch.put(matchId, matchRuns);
        if (matchRuns > highestScore) {
            highestScore = matchRuns;
        }
    }

    public void finalizeMatchMilestones() {
        fifties = 0;
        hundreds = 0;
        for (int matchRuns : runsPerMatch.values()) {
            if (matchRuns >= 100) {
                hundreds++;
            } else if (matchRuns >= 50) {
                fifties++;
            }
        }
    }

    public void recordDismissal() {
        dismissals++;
    }

    public void recordBowlingBall(int matchId, int runsConcededByBowler, boolean isLegalBall, boolean isBowlerWicket) {
        matchIds.add(matchId);
        if (isLegalBall) {
            ballsBowled++;
        }
        runsConceded += runsConcededByBowler;
        if (isBowlerWicket) {
            wicketsTaken++;
        }
    }

    public void recordCatch() {
        catches++;
    }

    public void recordStumping() {
        stumpings++;
    }

    public void recordRunOut() {
        runOuts++;
    }

    public void recordPlayerOfMatchAward() {
        playerOfMatchAwards++;
    }

    /**
     * Allows manual addition of pre-computed stats (e.g., when manually adding a player).
     */
    public void addManualBattingStats(int runs, int balls, int fours, int sixes, int dismissals) {
        this.runsScored += Math.max(0, runs);
        this.ballsFaced += Math.max(0, balls);
        this.fours += Math.max(0, fours);
        this.sixes += Math.max(0, sixes);
        this.dismissals += Math.max(0, dismissals);
        if (runs > this.highestScore) {
            this.highestScore = runs;
        }
    }

    public void addManualBowlingStats(int wickets, int balls, int conceded) {
        this.wicketsTaken += Math.max(0, wickets);
        this.ballsBowled += Math.max(0, balls);
        this.runsConceded += Math.max(0, conceded);
    }

    /**
     * Copies aggregated tournament statistics from another PlayerStats instance.
     */
    public void copyFrom(PlayerStats other) {
        if (other == null) {
            return;
        }
        other.finalizeMatchMilestones();
        this.matchIds.clear();
        this.matchIds.addAll(other.matchIds);
        this.runsPerMatch.clear();
        this.runsPerMatch.putAll(other.runsPerMatch);
        this.runsScored = other.runsScored;
        this.ballsFaced = other.ballsFaced;
        this.fours = other.fours;
        this.sixes = other.sixes;
        this.dismissals = other.dismissals;
        this.highestScore = other.highestScore;
        this.fifties = other.fifties;
        this.hundreds = other.hundreds;
        this.ballsBowled = other.ballsBowled;
        this.runsConceded = other.runsConceded;
        this.wicketsTaken = other.wicketsTaken;
        this.catches = other.catches;
        this.stumpings = other.stumpings;
        this.runOuts = other.runOuts;
        this.playerOfMatchAwards = other.playerOfMatchAwards;
    }

    public int getMatchesPlayed() {
        return matchIds.size();
    }

    public int getRunsScored() {
        return runsScored;
    }

    public int getBallsFaced() {
        return ballsFaced;
    }

    public int getFours() {
        return fours;
    }

    public int getSixes() {
        return sixes;
    }

    public int getDismissals() {
        return dismissals;
    }

    public int getHighestScore() {
        return highestScore;
    }

    public int getFifties() {
        finalizeMatchMilestones();
        return fifties;
    }

    public int getHundreds() {
        finalizeMatchMilestones();
        return hundreds;
    }

    public int getBallsBowled() {
        return ballsBowled;
    }

    public int getRunsConceded() {
        return runsConceded;
    }

    public int getWicketsTaken() {
        return wicketsTaken;
    }

    public int getCatches() {
        return catches;
    }

    public int getStumpings() {
        return stumpings;
    }

    public int getRunOuts() {
        return runOuts;
    }

    public int getPlayerOfMatchAwards() {
        return playerOfMatchAwards;
    }

    public double getBattingAverage() {
        if (dismissals == 0) {
            return runsScored;
        }
        return (double) runsScored / dismissals;
    }

    public double getStrikeRate() {
        if (ballsFaced == 0) {
            return 0.0;
        }
        return (runsScored * 100.0) / ballsFaced;
    }

    public double getBowlingEconomy() {
        if (ballsBowled == 0) {
            return 0.0;
        }
        return (runsConceded * 6.0) / ballsBowled;
    }

    public double getBowlingAverage() {
        if (wicketsTaken == 0) {
            return 0.0;
        }
        return (double) runsConceded / wicketsTaken;
    }

    public String getOversBowledFormatted() {
        return (ballsBowled / 6) + "." + (ballsBowled % 6);
    }
}
