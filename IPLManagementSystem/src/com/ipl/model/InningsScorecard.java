package com.ipl.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Computes and holds a structured batting and bowling scorecard for a single innings
 * from ball-by-ball Delivery records.
 */
public class InningsScorecard {
    public static class BattingLine {
        private final String batsman;
        private int runs;
        private int balls;
        private int fours;
        private int sixes;
        private String dismissalInfo = "not out";

        BattingLine(String batsman) {
            this.batsman = batsman;
        }

        public String getBatsman() { return batsman; }
        public int getRuns() { return runs; }
        public int getBalls() { return balls; }
        public int getFours() { return fours; }
        public int getSixes() { return sixes; }
        public String getDismissalInfo() { return dismissalInfo; }
        public double getStrikeRate() { return balls == 0 ? 0.0 : (runs * 100.0) / balls; }
    }

    public static class BowlingLine {
        private final String bowler;
        private int legalBalls;
        private int runsConceded;
        private int wickets;

        BowlingLine(String bowler) {
            this.bowler = bowler;
        }

        public String getBowler() { return bowler; }
        public int getLegalBalls() { return legalBalls; }
        public int getRunsConceded() { return runsConceded; }
        public int getWickets() { return wickets; }
        public String getOvers() { return (legalBalls / 6) + "." + (legalBalls % 6); }
        public double getEconomy() { return legalBalls == 0 ? 0.0 : (runsConceded * 6.0) / legalBalls; }
    }

    private final int inningNumber;
    private final String battingTeam;
    private final String bowlingTeam;
    private final boolean superOver;
    private int totalRuns;
    private int wickets;
    private int extras;
    private int legalBalls;
    private final List<BattingLine> battingLines;
    private final List<BowlingLine> bowlingLines;

    private InningsScorecard(
            int inningNumber, String battingTeam, String bowlingTeam, boolean superOver,
            int totalRuns, int wickets, int extras, int legalBalls,
            List<BattingLine> battingLines, List<BowlingLine> bowlingLines) {
        this.inningNumber = inningNumber;
        this.battingTeam = battingTeam;
        this.bowlingTeam = bowlingTeam;
        this.superOver = superOver;
        this.totalRuns = totalRuns;
        this.wickets = wickets;
        this.extras = extras;
        this.legalBalls = legalBalls;
        this.battingLines = battingLines;
        this.bowlingLines = bowlingLines;
    }

    public static InningsScorecard buildFromDeliveries(int inningNumber, List<Delivery> deliveries) {
        if (deliveries == null || deliveries.isEmpty()) {
            return null;
        }
        String batTeam = deliveries.get(0).getBattingTeam();
        String bowlTeam = deliveries.get(0).getBowlingTeam();
        boolean isSuper = deliveries.get(0).isSuperOver();

        Map<String, BattingLine> batMap = new LinkedHashMap<>();
        Map<String, BowlingLine> bowlMap = new LinkedHashMap<>();
        int totalRuns = 0;
        int wickets = 0;
        int extras = 0;
        int legalBalls = 0;

        for (Delivery d : deliveries) {
            totalRuns += d.getTotalRuns();
            extras += d.getExtraRuns();
            if (d.isLegalDelivery()) {
                legalBalls++;
            }

            BattingLine bat = batMap.computeIfAbsent(d.getBatsman(), BattingLine::new);
            batMap.computeIfAbsent(d.getNonStriker(), BattingLine::new);
            bat.runs += d.getBatsmanRuns();
            if (d.getWideRuns() == 0) {
                bat.balls++;
            }
            if (d.getBatsmanRuns() == 4) bat.fours++;
            if (d.getBatsmanRuns() == 6) bat.sixes++;

            BowlingLine bowl = bowlMap.computeIfAbsent(d.getBowler(), BowlingLine::new);
            if (d.isLegalDelivery()) {
                bowl.legalBalls++;
            }
            bowl.runsConceded += d.getRunsConcededByBowler();
            if (d.isBowlerWicket()) {
                bowl.wickets++;
            }

            if (d.hasWicket()) {
                wickets++;
                BattingLine dismissed = batMap.computeIfAbsent(d.getPlayerDismissed(), BattingLine::new);
                dismissed.dismissalInfo = formatDismissal(d);
            }
        }

        return new InningsScorecard(
                inningNumber, batTeam, bowlTeam, isSuper,
                totalRuns, wickets, extras, legalBalls,
                new ArrayList<>(batMap.values()),
                new ArrayList<>(bowlMap.values())
        );
    }

    private static String formatDismissal(Delivery d) {
        String kind = d.getDismissalKind();
        String fielder = d.getFielder();
        String bowler = d.getBowler();
        switch (kind.toLowerCase()) {
            case "caught":
                return "c " + (fielder.isEmpty() ? "?" : fielder) + " b " + bowler;
            case "caught and bowled":
                return "c & b " + bowler;
            case "bowled":
                return "b " + bowler;
            case "lbw":
                return "lbw b " + bowler;
            case "stumped":
                return "st " + (fielder.isEmpty() ? "?" : fielder) + " b " + bowler;
            case "run out":
                return "run out" + (fielder.isEmpty() ? "" : " (" + fielder + ")");
            default:
                return kind.isEmpty() ? "out" : kind;
        }
    }

    public int getInningNumber() { return inningNumber; }
    public String getBattingTeam() { return battingTeam; }
    public String getBowlingTeam() { return bowlingTeam; }
    public boolean isSuperOver() { return superOver; }
    public int getTotalRuns() { return totalRuns; }
    public int getWickets() { return wickets; }
    public int getExtras() { return extras; }
    public String getOversFormatted() { return (legalBalls / 6) + "." + (legalBalls % 6); }
    public List<BattingLine> getBattingLines() { return battingLines; }
    public List<BowlingLine> getBowlingLines() { return bowlingLines; }

    public String renderScorecard() {
        StringBuilder sb = new StringBuilder();
        String label = superOver ? "Super Over (Inning " + inningNumber + ")" : "Innings " + inningNumber;
        sb.append(String.format("%n=== %s: %s — %d/%d (%s overs, Extras: %d) ===%n",
                label, battingTeam, totalRuns, wickets, getOversFormatted(), extras));
        sb.append(String.format("%-22s | %-28s | %4s | %4s | %3s | %3s | %6s%n",
                "Batsman", "Dismissal", "Runs", "Balls", "4s", "6s", "SR"));
        sb.append("-".repeat(86)).append(System.lineSeparator());
        for (BattingLine b : battingLines) {
            sb.append(String.format("%-22s | %-28s | %4d | %4d | %3d | %3d | %6.1f%n",
                    Player.truncate(b.getBatsman(), 22),
                    Player.truncate(b.getDismissalInfo(), 28),
                    b.getRuns(), b.getBalls(), b.getFours(), b.getSixes(), b.getStrikeRate()));
        }
        sb.append(System.lineSeparator());
        sb.append(String.format("%-22s | %6s | %4s | %4s | %6s%n",
                "Bowler", "Overs", "Runs", "Wkts", "Econ"));
        sb.append("-".repeat(54)).append(System.lineSeparator());
        for (BowlingLine bw : bowlingLines) {
            sb.append(String.format("%-22s | %6s | %4d | %4d | %6.2f%n",
                    Player.truncate(bw.getBowler(), 22),
                    bw.getOvers(), bw.getRunsConceded(), bw.getWickets(), bw.getEconomy()));
        }
        return sb.toString();
    }
}
