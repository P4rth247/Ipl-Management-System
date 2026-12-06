package com.ipl.service;

import com.ipl.model.Delivery;
import com.ipl.model.Match;
import com.ipl.model.Player;
import com.ipl.model.PointsTableEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides tournament analytics: Points Table with NRR, Orange/Purple Cap leaders,
 * Impact Score leaderboards, Head-to-Head records, and Venue statistics.
 */
public class StatsAnalyzer {
    private final IPLManager manager;

    public StatsAnalyzer(IPLManager manager) {
        this.manager = manager;
    }

    public static class PlayerSeasonRank {
        private final String playerName;
        private final String teamName;
        private final int primaryValue;
        private final String secondaryMetric;

        public PlayerSeasonRank(String playerName, String teamName, int primaryValue, String secondaryMetric) {
            this.playerName = playerName;
            this.teamName = teamName;
            this.primaryValue = primaryValue;
            this.secondaryMetric = secondaryMetric;
        }

        public String getPlayerName() { return playerName; }
        public String getTeamName() { return teamName; }
        public int getPrimaryValue() { return primaryValue; }
        public String getSecondaryMetric() { return secondaryMetric; }
    }

    public static class HeadToHeadSummary {
        private final String teamA;
        private final String teamB;
        private int totalMatches;
        private int teamAWins;
        private int teamBWins;
        private int ties;
        private int noResults;

        public HeadToHeadSummary(String teamA, String teamB) {
            this.teamA = teamA;
            this.teamB = teamB;
        }

        public String getTeamA() { return teamA; }
        public String getTeamB() { return teamB; }
        public int getTotalMatches() { return totalMatches; }
        public int getTeamAWins() { return teamAWins; }
        public int getTeamBWins() { return teamBWins; }
        public int getTies() { return ties; }
        public int getNoResults() { return noResults; }
    }

    public List<PointsTableEntry> computePointsTable(int season) {
        List<Match> seasonMatches = manager.getMatchesBySeason(season);
        Map<String, PointsTableEntry> table = new LinkedHashMap<>();

        for (Match m : seasonMatches) {
            PointsTableEntry e1 = table.computeIfAbsent(m.getTeam1(), PointsTableEntry::new);
            PointsTableEntry e2 = table.computeIfAbsent(m.getTeam2(), PointsTableEntry::new);

            boolean isNoResult = "no result".equalsIgnoreCase(m.getResult()) || m.getWinner().isEmpty();
            boolean isTie = "tie".equalsIgnoreCase(m.getResult());

            e1.addMatchResult(!isNoResult && m.getWinner().equalsIgnoreCase(m.getTeam1()), isTie, isNoResult);
            e2.addMatchResult(!isNoResult && m.getWinner().equalsIgnoreCase(m.getTeam2()), isTie, isNoResult);

            if (!isNoResult) {
                addMatchNRR(m, e1, e2);
            }
        }

        List<PointsTableEntry> sorted = new ArrayList<>(table.values());
        Collections.sort(sorted);
        return sorted;
    }

    private void addMatchNRR(Match m, PointsTableEntry e1, PointsTableEntry e2) {
        List<Delivery> deliveries = manager.getDeliveriesForMatch(m.getMatchId());
        if (deliveries.isEmpty()) {
            return;
        }
        int t1Runs = 0, t1LegalBalls = 0, t1Wickets = 0;
        int t2Runs = 0, t2LegalBalls = 0, t2Wickets = 0;

        for (Delivery d : deliveries) {
            if (d.isSuperOver()) continue;
            if (d.getBattingTeam().equalsIgnoreCase(m.getTeam1())) {
                t1Runs += d.getTotalRuns();
                if (d.isLegalDelivery()) t1LegalBalls++;
                if (d.hasWicket()) t1Wickets++;
            } else if (d.getBattingTeam().equalsIgnoreCase(m.getTeam2())) {
                t2Runs += d.getTotalRuns();
                if (d.isLegalDelivery()) t2LegalBalls++;
                if (d.hasWicket()) t2Wickets++;
            }
        }

        // Standard T20 NRR rule: an all-out side is deemed to have faced full 20 overs (120 balls)
        int t1BallsEff = (!m.isDlApplied() && t1Wickets >= 10) ? 120 : t1LegalBalls;
        int t2BallsEff = (!m.isDlApplied() && t2Wickets >= 10) ? 120 : t2LegalBalls;

        e1.addNetRunRateContribution(t1Runs, t1BallsEff, t2Runs, t2BallsEff);
        e2.addNetRunRateContribution(t2Runs, t2BallsEff, t1Runs, t1BallsEff);
    }

    public List<Player> getTopRunScorersAllTime(int limit) {
        List<Player> players = new ArrayList<>(manager.getAllPlayers());
        players.sort((a, b) -> Integer.compare(b.getStats().getRunsScored(), a.getStats().getRunsScored()));
        return players.subList(0, Math.min(limit, players.size()));
    }

    public List<Player> getTopWicketTakersAllTime(int limit) {
        List<Player> players = new ArrayList<>(manager.getAllPlayers());
        players.sort((a, b) -> Integer.compare(b.getStats().getWicketsTaken(), a.getStats().getWicketsTaken()));
        return players.subList(0, Math.min(limit, players.size()));
    }

    /**
     * Polymorphic leaderboard: calls overridden calculateImpactScore() on each Player subclass.
     */
    public List<Player> getTopImpactPlayers(int limit) {
        List<Player> players = new ArrayList<>(manager.getAllPlayers());
        players.sort((a, b) -> Double.compare(b.calculateImpactScore(), a.calculateImpactScore()));
        return players.subList(0, Math.min(limit, players.size()));
    }

    public List<PlayerSeasonRank> getSeasonOrangeCapLeaders(int season, int limit) {
        Map<String, int[]> runsBalls = new HashMap<>();
        Map<String, String> teamMap = new HashMap<>();

        for (Match m : manager.getMatchesBySeason(season)) {
            for (Delivery d : manager.getDeliveriesForMatch(m.getMatchId())) {
                if (d.isSuperOver()) continue;
                int[] rb = runsBalls.computeIfAbsent(d.getBatsman(), k -> new int[2]);
                rb[0] += d.getBatsmanRuns();
                if (d.getWideRuns() == 0) rb[1]++;
                teamMap.put(d.getBatsman(), d.getBattingTeam());
            }
        }

        List<PlayerSeasonRank> ranks = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : runsBalls.entrySet()) {
            int runs = entry.getValue()[0];
            int balls = entry.getValue()[1];
            double sr = balls == 0 ? 0.0 : (runs * 100.0) / balls;
            ranks.add(new PlayerSeasonRank(
                    entry.getKey(),
                    teamMap.getOrDefault(entry.getKey(), "Unknown"),
                    runs,
                    String.format("%d balls, SR: %.1f", balls, sr)
            ));
        }
        ranks.sort((a, b) -> Integer.compare(b.getPrimaryValue(), a.getPrimaryValue()));
        return ranks.subList(0, Math.min(limit, ranks.size()));
    }

    public List<PlayerSeasonRank> getSeasonPurpleCapLeaders(int season, int limit) {
        Map<String, int[]> wktsRunsBalls = new HashMap<>();
        Map<String, String> teamMap = new HashMap<>();

        for (Match m : manager.getMatchesBySeason(season)) {
            for (Delivery d : manager.getDeliveriesForMatch(m.getMatchId())) {
                if (d.isSuperOver()) continue;
                int[] wrb = wktsRunsBalls.computeIfAbsent(d.getBowler(), k -> new int[3]);
                if (d.isBowlerWicket()) wrb[0]++;
                wrb[1] += d.getRunsConcededByBowler();
                if (d.isLegalDelivery()) wrb[2]++;
                teamMap.put(d.getBowler(), d.getBowlingTeam());
            }
        }

        List<PlayerSeasonRank> ranks = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : wktsRunsBalls.entrySet()) {
            int wkts = entry.getValue()[0];
            int runs = entry.getValue()[1];
            int balls = entry.getValue()[2];
            double econ = balls == 0 ? 0.0 : (runs * 6.0) / balls;
            ranks.add(new PlayerSeasonRank(
                    entry.getKey(),
                    teamMap.getOrDefault(entry.getKey(), "Unknown"),
                    wkts,
                    String.format("%d.%d ov, Econ: %.2f", balls / 6, balls % 6, econ)
            ));
        }
        ranks.sort((a, b) -> Integer.compare(b.getPrimaryValue(), a.getPrimaryValue()));
        return ranks.subList(0, Math.min(limit, ranks.size()));
    }

    public HeadToHeadSummary getHeadToHead(String teamA, String teamB) {
        HeadToHeadSummary summary = new HeadToHeadSummary(teamA, teamB);
        for (Match m : manager.getAllMatches()) {
            boolean pairMatch = (m.getTeam1().equalsIgnoreCase(teamA) && m.getTeam2().equalsIgnoreCase(teamB))
                    || (m.getTeam1().equalsIgnoreCase(teamB) && m.getTeam2().equalsIgnoreCase(teamA));
            if (!pairMatch) continue;

            summary.totalMatches++;
            if ("no result".equalsIgnoreCase(m.getResult()) || m.getWinner().isEmpty()) {
                summary.noResults++;
            } else {
                if ("tie".equalsIgnoreCase(m.getResult())) {
                    summary.ties++;
                }
                if (m.getWinner().equalsIgnoreCase(teamA)) {
                    summary.teamAWins++;
                } else if (m.getWinner().equalsIgnoreCase(teamB)) {
                    summary.teamBWins++;
                }
            }
        }
        return summary;
    }

    public List<Map.Entry<String, Integer>> getTopPlayerOfMatchWinners(int limit) {
        Map<String, Integer> counts = new HashMap<>();
        for (Match m : manager.getAllMatches()) {
            String potm = m.getPlayerOfMatch();
            if (!potm.isEmpty() && !"N/A".equalsIgnoreCase(potm)) {
                counts.merge(potm, 1, Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()));
        return list.subList(0, Math.min(limit, list.size()));
    }

    public List<Map.Entry<String, Integer>> getMostActiveVenues(int limit) {
        Map<String, Integer> counts = new HashMap<>();
        for (Match m : manager.getAllMatches()) {
            counts.merge(m.getVenue(), 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()));
        return list.subList(0, Math.min(limit, list.size()));
    }
}
