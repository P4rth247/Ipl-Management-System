package com.ipl.model;

import com.ipl.interfaces.Reportable;

/**
 * Represents a single IPL match with fixture metadata, toss, outcome,
 * winning margin, venue, and officiating umpires.
 */
public class Match implements Reportable {
    private final int matchId;
    private final int season;
    private String city;
    private String date;
    private final String team1;
    private final String team2;
    private String tossWinner;
    private String tossDecision;
    private String result;
    private boolean dlApplied;
    private String winner;
    private int winByRuns;
    private int winByWickets;
    private String playerOfMatch;
    private String venue;
    private String umpire1;
    private String umpire2;
    private String umpire3;

    public Match(
            int matchId, int season, String city, String date,
            String team1, String team2, String tossWinner, String tossDecision,
            String result, boolean dlApplied, String winner,
            int winByRuns, int winByWickets, String playerOfMatch,
            String venue, String umpire1, String umpire2, String umpire3) {
        if (matchId <= 0) {
            throw new IllegalArgumentException("Match ID must be positive.");
        }
        if (team1 == null || team1.isBlank() || team2 == null || team2.isBlank()) {
            throw new IllegalArgumentException("Both participating teams must be specified.");
        }
        this.matchId = matchId;
        this.season = season;
        this.city = safe(city, "Unknown");
        this.date = safe(date, "TBD");
        this.team1 = team1.trim();
        this.team2 = team2.trim();
        this.tossWinner = safe(tossWinner, "");
        this.tossDecision = safe(tossDecision, "");
        this.result = safe(result, "normal");
        this.dlApplied = dlApplied;
        this.winner = safe(winner, "");
        this.winByRuns = Math.max(0, winByRuns);
        this.winByWickets = Math.max(0, winByWickets);
        this.playerOfMatch = safe(playerOfMatch, "N/A");
        this.venue = safe(venue, "Unknown Venue");
        this.umpire1 = safe(umpire1, "");
        this.umpire2 = safe(umpire2, "");
        this.umpire3 = safe(umpire3, "");
    }

    private static String safe(String val, String fallback) {
        return (val == null || val.isBlank()) ? fallback : val.trim();
    }

    public int getMatchId() { return matchId; }
    public int getSeason() { return season; }
    public String getCity() { return city; }
    public String getDate() { return date; }
    public String getTeam1() { return team1; }
    public String getTeam2() { return team2; }
    public String getTossWinner() { return tossWinner; }
    public String getTossDecision() { return tossDecision; }
    public String getResult() { return result; }
    public boolean isDlApplied() { return dlApplied; }
    public String getWinner() { return winner; }
    public int getWinByRuns() { return winByRuns; }
    public int getWinByWickets() { return winByWickets; }
    public String getPlayerOfMatch() { return playerOfMatch; }
    public String getVenue() { return venue; }
    public String getUmpire1() { return umpire1; }
    public String getUmpire2() { return umpire2; }
    public String getUmpire3() { return umpire3; }

    public void updateResult(String winner, String resultType, int winByRuns, int winByWickets, String playerOfMatch) {
        this.winner = safe(winner, "");
        this.result = safe(resultType, "normal");
        this.winByRuns = Math.max(0, winByRuns);
        this.winByWickets = Math.max(0, winByWickets);
        if (playerOfMatch != null && !playerOfMatch.isBlank()) {
            this.playerOfMatch = playerOfMatch.trim();
        }
    }

    public boolean involvesTeam(String teamQuery) {
        if (teamQuery == null || teamQuery.isBlank()) {
            return false;
        }
        String q = teamQuery.trim().toLowerCase();
        return team1.toLowerCase().contains(q) || team2.toLowerCase().contains(q);
    }

    public String getFormattedMargin() {
        if ("no result".equalsIgnoreCase(result)) {
            return "No Result";
        }
        if ("tie".equalsIgnoreCase(result)) {
            return winner.isEmpty() ? "Match Tied" : winner + " won via Super Over";
        }
        if (winner.isEmpty()) {
            return "Result Pending";
        }
        String dlSuffix = dlApplied ? " (D/L)" : "";
        if (winByRuns > 0) {
            return winner + " won by " + winByRuns + " runs" + dlSuffix;
        }
        if (winByWickets > 0) {
            return winner + " won by " + winByWickets + " wickets" + dlSuffix;
        }
        return winner + " won" + dlSuffix;
    }

    @Override
    public String toFormattedRow() {
        return String.format("#%-4d | %d | %-10s | %-28s vs %-28s | %-34s",
                matchId,
                season,
                date,
                Player.truncate(team1, 28),
                Player.truncate(team2, 28),
                Player.truncate(getFormattedMargin(), 34));
    }

    @Override
    public String toDetailedReport() {
        StringBuilder umpires = new StringBuilder();
        if (!umpire1.isEmpty()) umpires.append(umpire1);
        if (!umpire2.isEmpty()) umpires.append(umpires.length() > 0 ? ", " : "").append(umpire2);
        if (!umpire3.isEmpty()) umpires.append(umpires.length() > 0 ? ", " : "").append(umpire3);
        if (umpires.length() == 0) umpires.append("Not Recorded");

        return String.format(
                "Match #%d (IPL %d) — %s%n" +
                "Teams          : %s vs %s%n" +
                "Venue          : %s (%s)%n" +
                "Toss           : %s%n" +
                "Result         : %s%n" +
                "Player of Match: %s%n" +
                "Umpires        : %s",
                matchId, season, date,
                team1, team2,
                venue, city,
                tossWinner.isEmpty() ? "N/A" : tossWinner + " chose to " + tossDecision,
                getFormattedMargin(),
                playerOfMatch,
                umpires.toString()
        );
    }
}
