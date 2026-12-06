package com.ipl.data;

import com.ipl.exception.DataLoadException;
import com.ipl.model.AllRounder;
import com.ipl.model.Batsman;
import com.ipl.model.Bowler;
import com.ipl.model.Delivery;
import com.ipl.model.Match;
import com.ipl.model.Player;
import com.ipl.model.PlayerRole;
import com.ipl.model.PlayerStats;
import com.ipl.model.Team;
import com.ipl.model.Umpire;
import com.ipl.model.WicketKeeper;
import com.ipl.service.IPLManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads matches.csv and deliveries.csv into the centralized IPLManager.
 * Automatically infers Player subclasses (Batsman, Bowler, AllRounder, WicketKeeper)
 * from ball-by-ball participation metrics.
 */
public class IPLDataLoader {

    private static class PlayerAccumulator {
        final String name;
        String latestTeam = "Unassigned";
        int latestMatchId = -1;
        final PlayerStats tempStats = new PlayerStats();

        PlayerAccumulator(String name) {
            this.name = name;
        }

        void updateTeam(int matchId, String teamName) {
            if (teamName != null && !teamName.isBlank() && matchId >= latestMatchId) {
                latestMatchId = matchId;
                latestTeam = teamName.trim();
            }
        }
    }

    public void loadAll(IPLManager manager, Path matchesPath, Path deliveriesPath) throws DataLoadException {
        if (matchesPath != null && Files.exists(matchesPath)) {
            loadMatches(manager, matchesPath);
        }
        if (deliveriesPath != null && Files.exists(deliveriesPath)) {
            loadDeliveriesAndBuildPlayers(manager, deliveriesPath);
        } else if (matchesPath == null || !Files.exists(matchesPath)) {
            throw new DataLoadException("Neither matches.csv nor deliveries.csv could be found.");
        }
        manager.recalculateTeamRecords();
    }

    public void loadMatches(IPLManager manager, Path matchesPath) throws DataLoadException {
        try (BufferedReader reader = Files.newBufferedReader(matchesPath, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                throw new DataLoadException("Matches CSV is empty: " + matchesPath);
            }
            int teamCounter = 1;
            int umpireCounter = 1;
            Map<String, String> teamHomeCities = new HashMap<>();

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = CsvUtils.parseLine(line);
                if (cols.size() < 15) {
                    continue;
                }
                int id = CsvUtils.parseIntOrZero(getCol(cols, 0));
                int season = CsvUtils.parseIntOrZero(getCol(cols, 1));
                String city = getCol(cols, 2);
                String date = getCol(cols, 3);
                String team1 = getCol(cols, 4);
                // Note: column 5 is team2 (even if header has a legacy team name)
                String team2 = getCol(cols, 5);
                String tossWinner = getCol(cols, 6);
                String tossDecision = getCol(cols, 7);
                String result = getCol(cols, 8);
                boolean dlApplied = CsvUtils.parseIntOrZero(getCol(cols, 9)) == 1;
                String winner = getCol(cols, 10);
                int winByRuns = CsvUtils.parseIntOrZero(getCol(cols, 11));
                int winByWickets = CsvUtils.parseIntOrZero(getCol(cols, 12));
                String playerOfMatch = getCol(cols, 13);
                String venue = getCol(cols, 14);
                String umpire1 = getCol(cols, 15);
                String umpire2 = getCol(cols, 16);
                String umpire3 = getCol(cols, 17);

                if (id <= 0 || team1.isEmpty() || team2.isEmpty()) {
                    continue;
                }

                Match match = new Match(
                        id, season, city, date, team1, team2,
                        tossWinner, tossDecision, result, dlApplied, winner,
                        winByRuns, winByWickets, playerOfMatch, venue,
                        umpire1, umpire2, umpire3
                );
                manager.putLoadedMatch(match);

                if (!city.isEmpty()) {
                    teamHomeCities.putIfAbsent(team1, city);
                }
                if (!manager.hasTeam(team1)) {
                    String tid = String.format("TM%03d", teamCounter++);
                    manager.putLoadedTeam(new Team(tid, team1, Team.generateShortCode(team1),
                            teamHomeCities.getOrDefault(team1, "India"), "TBD", "TBD"));
                }
                if (!manager.hasTeam(team2)) {
                    String tid = String.format("TM%03d", teamCounter++);
                    manager.putLoadedTeam(new Team(tid, team2, Team.generateShortCode(team2),
                            teamHomeCities.getOrDefault(team2, "India"), "TBD", "TBD"));
                }

                for (String umpName : new String[]{umpire1, umpire2, umpire3}) {
                    if (!umpName.isEmpty()) {
                        Umpire u = manager.getOrCreateUmpire(umpName, String.format("UMP%03d", umpireCounter++));
                        u.incrementMatchesOfficiated();
                    }
                }
            }
        } catch (IOException e) {
            throw new DataLoadException("Failed to read matches CSV: " + matchesPath, e);
        }
    }

    public void loadDeliveriesAndBuildPlayers(IPLManager manager, Path deliveriesPath) throws DataLoadException {
        Map<String, PlayerAccumulator> accumulators = new LinkedHashMap<>();
        int teamCounter = manager.getAllTeams().size() + 1;

        try (BufferedReader reader = Files.newBufferedReader(deliveriesPath, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                throw new DataLoadException("Deliveries CSV is empty: " + deliveriesPath);
            }

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                List<String> cols = CsvUtils.parseLine(line);
                if (cols.size() < 18) {
                    continue;
                }
                int matchId = CsvUtils.parseIntOrZero(getCol(cols, 0));
                int inning = CsvUtils.parseIntOrZero(getCol(cols, 1));
                String battingTeam = getCol(cols, 2);
                String bowlingTeam = getCol(cols, 3);
                int over = CsvUtils.parseIntOrZero(getCol(cols, 4));
                int ball = CsvUtils.parseIntOrZero(getCol(cols, 5));
                String batsman = getCol(cols, 6);
                String nonStriker = getCol(cols, 7);
                String bowler = getCol(cols, 8);
                boolean superOver = CsvUtils.parseIntOrZero(getCol(cols, 9)) == 1;
                int wideRuns = CsvUtils.parseIntOrZero(getCol(cols, 10));
                int byeRuns = CsvUtils.parseIntOrZero(getCol(cols, 11));
                int legbyeRuns = CsvUtils.parseIntOrZero(getCol(cols, 12));
                int noballRuns = CsvUtils.parseIntOrZero(getCol(cols, 13));
                int penaltyRuns = CsvUtils.parseIntOrZero(getCol(cols, 14));
                int batsmanRuns = CsvUtils.parseIntOrZero(getCol(cols, 15));
                int extraRuns = CsvUtils.parseIntOrZero(getCol(cols, 16));
                int totalRuns = CsvUtils.parseIntOrZero(getCol(cols, 17));
                String playerDismissed = getCol(cols, 18);
                String dismissalKind = getCol(cols, 19);
                String fielder = getCol(cols, 20);

                Delivery d = new Delivery(
                        matchId, inning, battingTeam, bowlingTeam, over, ball,
                        batsman, nonStriker, bowler, superOver,
                        wideRuns, byeRuns, legbyeRuns, noballRuns, penaltyRuns,
                        batsmanRuns, extraRuns, totalRuns,
                        playerDismissed, dismissalKind, fielder
                );
                manager.addLoadedDelivery(d);

                // Ensure teams exist even if matches.csv was absent
                if (!battingTeam.isEmpty() && !manager.hasTeam(battingTeam)) {
                    manager.putLoadedTeam(new Team(String.format("TM%03d", teamCounter++),
                            battingTeam, Team.generateShortCode(battingTeam), "India", "TBD", "TBD"));
                }
                if (!bowlingTeam.isEmpty() && !manager.hasTeam(bowlingTeam)) {
                    manager.putLoadedTeam(new Team(String.format("TM%03d", teamCounter++),
                            bowlingTeam, Team.generateShortCode(bowlingTeam), "India", "TBD", "TBD"));
                }

                // Skip Super Over balls for career batting/bowling aggregates
                if (superOver) {
                    continue;
                }

                if (!batsman.isEmpty()) {
                    PlayerAccumulator batAcc = accumulators.computeIfAbsent(batsman, PlayerAccumulator::new);
                    batAcc.updateTeam(matchId, battingTeam);
                    batAcc.tempStats.recordBattingBall(matchId, batsmanRuns, wideRuns > 0);
                }
                if (!nonStriker.isEmpty()) {
                    PlayerAccumulator nsAcc = accumulators.computeIfAbsent(nonStriker, PlayerAccumulator::new);
                    nsAcc.updateTeam(matchId, battingTeam);
                    nsAcc.tempStats.recordMatchParticipation(matchId);
                }
                if (!bowler.isEmpty()) {
                    PlayerAccumulator bowlAcc = accumulators.computeIfAbsent(bowler, PlayerAccumulator::new);
                    bowlAcc.updateTeam(matchId, bowlingTeam);
                    bowlAcc.tempStats.recordBowlingBall(
                            matchId, d.getRunsConcededByBowler(), d.isLegalDelivery(), d.isBowlerWicket());
                }
                if (!playerDismissed.isEmpty()) {
                    PlayerAccumulator disAcc = accumulators.computeIfAbsent(playerDismissed, PlayerAccumulator::new);
                    disAcc.tempStats.recordDismissal();

                    String kind = dismissalKind.toLowerCase();
                    if (kind.equals("caught") && !fielder.isEmpty()) {
                        PlayerAccumulator fAcc = accumulators.computeIfAbsent(fielder, PlayerAccumulator::new);
                        fAcc.updateTeam(matchId, bowlingTeam);
                        fAcc.tempStats.recordCatch();
                    } else if (kind.equals("caught and bowled") && !bowler.isEmpty()) {
                        PlayerAccumulator bAcc = accumulators.computeIfAbsent(bowler, PlayerAccumulator::new);
                        bAcc.tempStats.recordCatch();
                    } else if (kind.equals("stumped") && !fielder.isEmpty()) {
                        PlayerAccumulator fAcc = accumulators.computeIfAbsent(fielder, PlayerAccumulator::new);
                        fAcc.updateTeam(matchId, bowlingTeam);
                        fAcc.tempStats.recordStumping();
                    } else if (kind.equals("run out") && !fielder.isEmpty()) {
                        PlayerAccumulator fAcc = accumulators.computeIfAbsent(fielder, PlayerAccumulator::new);
                        fAcc.updateTeam(matchId, bowlingTeam);
                        fAcc.tempStats.recordRunOut();
                    }
                }
            }
        } catch (IOException e) {
            throw new DataLoadException("Failed to read deliveries CSV: " + deliveriesPath, e);
        }

        // Count Player of the Match awards from loaded matches
        Map<String, Integer> potmCounts = new HashMap<>();
        for (Match m : manager.getAllMatches()) {
            String potm = m.getPlayerOfMatch();
            if (!potm.isEmpty() && !"N/A".equalsIgnoreCase(potm)) {
                potmCounts.merge(potm, 1, Integer::sum);
            }
        }

        // Instantiate concrete Player subclasses (Polymorphism!)
        int playerCounter = 1;
        for (PlayerAccumulator acc : accumulators.values()) {
            acc.tempStats.finalizeMatchMilestones();
            int potm = potmCounts.getOrDefault(acc.name, 0);
            for (int i = 0; i < potm; i++) {
                acc.tempStats.recordPlayerOfMatchAward();
            }
            PlayerRole inferredRole = inferRole(acc.tempStats);
            String pid = String.format("PL%04d", playerCounter++);
            Player player = createPlayerInstance(pid, acc.name, "Unknown", acc.latestTeam, inferredRole);
            copyStats(acc.tempStats, player.getStats());
            manager.putLoadedPlayer(player);
        }
    }

    public static Player createPlayerInstance(String id, String name, String nationality, String teamName, PlayerRole role) {
        switch (role) {
            case BOWLER:
                return new Bowler(id, name, nationality, teamName);
            case ALL_ROUNDER:
                return new AllRounder(id, name, nationality, teamName);
            case WICKET_KEEPER:
                return new WicketKeeper(id, name, nationality, teamName);
            case BATSMAN:
            default:
                return new Batsman(id, name, nationality, teamName);
        }
    }

    private static PlayerRole inferRole(PlayerStats s) {
        if (s.getStumpings() > 0) {
            return PlayerRole.WICKET_KEEPER;
        }
        if ((s.getBallsBowled() >= 60 && s.getBallsFaced() >= 60)
                || (s.getWicketsTaken() >= 5 && s.getRunsScored() >= 150)) {
            return PlayerRole.ALL_ROUNDER;
        }
        if (s.getBallsBowled() > s.getBallsFaced() || (s.getWicketsTaken() > 0 && s.getRunsScored() < 100)) {
            return PlayerRole.BOWLER;
        }
        return PlayerRole.BATSMAN;
    }

    private static void copyStats(PlayerStats src, PlayerStats dest) {
        dest.copyFrom(src);
    }

    private static String getCol(List<String> cols, int idx) {
        return idx < cols.size() ? cols.get(idx) : "";
    }
}
