package com.ipl.service;

import com.ipl.data.CsvUtils;
import com.ipl.model.Match;
import com.ipl.model.Player;
import com.ipl.model.PointsTableEntry;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Exports structured tournament reports (Points Table, Player Stats, Matches) to CSV files.
 */
public class ReportExporter {

    public Path exportPointsTable(Path exportDir, int season, List<PointsTableEntry> entries) throws IOException {
        Files.createDirectories(exportDir);
        Path out = exportDir.resolve("points_table_" + season + ".csv");
        try (BufferedWriter w = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            w.write("Rank,Team,Played,Won,Lost,NoResult,Points,NRR");
            w.newLine();
            for (int i = 0; i < entries.size(); i++) {
                PointsTableEntry e = entries.get(i);
                w.write(String.format("%d,%s,%d,%d,%d,%d,%d,%.3f",
                        i + 1, CsvUtils.escapeField(e.getTeamName()),
                        e.getPlayed(), e.getWon(), e.getLost(), e.getNoResult(),
                        e.getPoints(), e.getNetRunRate()));
                w.newLine();
            }
        }
        return out;
    }

    public Path exportPlayersSummary(Path exportDir, List<Player> players) throws IOException {
        Files.createDirectories(exportDir);
        Path out = exportDir.resolve("players_summary.csv");
        try (BufferedWriter w = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            w.write("ID,Name,Role,Team,Matches,Runs,BallsFaced,StrikeRate,Wickets,BallsBowled,Economy,Catches,Stumpings,POTM,ImpactScore");
            w.newLine();
            for (Player p : players) {
                w.write(String.format("%s,%s,%s,%s,%d,%d,%d,%.2f,%d,%d,%.2f,%d,%d,%d,%.2f",
                        CsvUtils.escapeField(p.getId()),
                        CsvUtils.escapeField(p.getName()),
                        CsvUtils.escapeField(p.getRole().getDisplayName()),
                        CsvUtils.escapeField(p.getTeamName()),
                        p.getStats().getMatchesPlayed(),
                        p.getStats().getRunsScored(),
                        p.getStats().getBallsFaced(),
                        p.getStats().getStrikeRate(),
                        p.getStats().getWicketsTaken(),
                        p.getStats().getBallsBowled(),
                        p.getStats().getBowlingEconomy(),
                        p.getStats().getCatches(),
                        p.getStats().getStumpings(),
                        p.getStats().getPlayerOfMatchAwards(),
                        p.calculateImpactScore()));
                w.newLine();
            }
        }
        return out;
    }

    public Path exportMatches(Path exportDir, List<Match> matches) throws IOException {
        Files.createDirectories(exportDir);
        Path out = exportDir.resolve("matches_export.csv");
        try (BufferedWriter w = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            w.write("id,season,city,date,team1,team2,toss_winner,toss_decision,result,dl_applied,winner,win_by_runs,win_by_wickets,player_of_match,venue,umpire1,umpire2,umpire3");
            w.newLine();
            for (Match m : matches) {
                w.write(String.join(",",
                        String.valueOf(m.getMatchId()),
                        String.valueOf(m.getSeason()),
                        CsvUtils.escapeField(m.getCity()),
                        CsvUtils.escapeField(m.getDate()),
                        CsvUtils.escapeField(m.getTeam1()),
                        CsvUtils.escapeField(m.getTeam2()),
                        CsvUtils.escapeField(m.getTossWinner()),
                        CsvUtils.escapeField(m.getTossDecision()),
                        CsvUtils.escapeField(m.getResult()),
                        m.isDlApplied() ? "1" : "0",
                        CsvUtils.escapeField(m.getWinner()),
                        String.valueOf(m.getWinByRuns()),
                        String.valueOf(m.getWinByWickets()),
                        CsvUtils.escapeField(m.getPlayerOfMatch()),
                        CsvUtils.escapeField(m.getVenue()),
                        CsvUtils.escapeField(m.getUmpire1()),
                        CsvUtils.escapeField(m.getUmpire2()),
                        CsvUtils.escapeField(m.getUmpire3())));
                w.newLine();
            }
        }
        return out;
    }
}
