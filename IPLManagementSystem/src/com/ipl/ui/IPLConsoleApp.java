package com.ipl.ui;

import com.ipl.exception.IPLException;
import com.ipl.model.InningsScorecard;
import com.ipl.model.Match;
import com.ipl.model.Player;
import com.ipl.model.PlayerRole;
import com.ipl.model.PointsTableEntry;
import com.ipl.model.Team;
import com.ipl.service.IPLManager;
import com.ipl.service.ReportExporter;
import com.ipl.service.StatsAnalyzer;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Menu-driven interactive Console UI for the IPL Management System.
 */
public class IPLConsoleApp {
    private final IPLManager manager;
    private final StatsAnalyzer analyzer;
    private final ReportExporter exporter;
    private final ConsoleHelper ui;
    private final OOPDemoRunner demoRunner;

    public IPLConsoleApp(IPLManager manager) {
        this.manager = manager;
        this.analyzer = new StatsAnalyzer(manager);
        this.exporter = new ReportExporter();
        this.ui = new ConsoleHelper(new Scanner(System.in));
        this.demoRunner = new OOPDemoRunner(manager, ui);
    }

    public void start() {
        boolean running = true;
        while (running) {
            ui.printHeader("IPL MANAGEMENT SYSTEM (JAVA OOP)");
            System.out.printf("  Loaded: %d Teams | %d Players | %d Matches | %,d Deliveries%n",
                    manager.getAllTeams().size(),
                    manager.getAllPlayers().size(),
                    manager.getAllMatches().size(),
                    manager.getTotalDeliveriesCount());
            System.out.println("-".repeat(82));
            System.out.println("  1. Tournament Dashboard & Seasons");
            System.out.println("  2. Team Management & Points Table");
            System.out.println("  3. Player Management & Leaderboards");
            System.out.println("  4. Match Management & Scorecards");
            System.out.println("  5. Analytics & Tournament Records");
            System.out.println("  6. Export Reports to CSV");
            System.out.println("  7. Run OOP Concepts Live Demo");
            System.out.println("  0. Exit");

            int choice = ui.readInt("\nEnter your choice: ", 0, 7);
            switch (choice) {
                case 1 -> showDashboard();
                case 2 -> teamMenu();
                case 3 -> playerMenu();
                case 4 -> matchMenu();
                case 5 -> analyticsMenu();
                case 6 -> exportMenu();
                case 7 -> demoRunner.runDemo();
                case 0 -> {
                    running = false;
                    System.out.println("\nThank you for using the IPL Management System!");
                }
            }
        }
    }

    private void showDashboard() {
        ui.printHeader("TOURNAMENT DASHBOARD");
        List<Integer> seasons = manager.getAvailableSeasons();
        System.out.println("  Available Seasons : " + (seasons.isEmpty() ? "None" : seasons));
        System.out.println("  Total Franchises  : " + manager.getAllTeams().size());
        System.out.println("  Total Players     : " + manager.getAllPlayers().size());
        System.out.println("  Total Matches     : " + manager.getAllMatches().size());
        System.out.println("  Total Umpires     : " + manager.getAllUmpires().size());
        System.out.printf("  Ball-by-Ball Rows : %,d%n", manager.getTotalDeliveriesCount());

        int batsmen = 0, bowlers = 0, allRounders = 0, keepers = 0;
        for (Player p : manager.getAllPlayers()) {
            switch (p.getRole()) {
                case BATSMAN -> batsmen++;
                case BOWLER -> bowlers++;
                case ALL_ROUNDER -> allRounders++;
                case WICKET_KEEPER -> keepers++;
            }
        }
        System.out.printf("  Player Breakdown  : Batsmen=%d, Bowlers=%d, All-Rounders=%d, Wicket-Keepers=%d%n",
                batsmen, bowlers, allRounders, keepers);

        ui.printSubHeader("All-Time Top 5 Run Scorers");
        List<Player> topRuns = analyzer.getTopRunScorersAllTime(5);
        for (int i = 0; i < topRuns.size(); i++) {
            Player p = topRuns.get(i);
            System.out.printf("  %d. %-22s (%-25s) - %d runs (SR %.1f)%n",
                    i + 1, p.getName(), p.getTeamName(),
                    p.getStats().getRunsScored(), p.getStats().getStrikeRate());
        }

        ui.printSubHeader("All-Time Top 5 Wicket Takers");
        List<Player> topWkts = analyzer.getTopWicketTakersAllTime(5);
        for (int i = 0; i < topWkts.size(); i++) {
            Player p = topWkts.get(i);
            System.out.printf("  %d. %-22s (%-25s) - %d wickets (Econ %.2f)%n",
                    i + 1, p.getName(), p.getTeamName(),
                    p.getStats().getWicketsTaken(), p.getStats().getBowlingEconomy());
        }
        ui.pause();
    }

    private void teamMenu() {
        while (true) {
            ui.printHeader("TEAM MANAGEMENT");
            System.out.println("  1. List All Teams");
            System.out.println("  2. View Team Details & Squad Roster");
            System.out.println("  3. View Season Points Table (with NRR)");
            System.out.println("  4. Add New Team");
            System.out.println("  5. Update Team Captain & Coach");
            System.out.println("  0. Back to Main Menu");

            int choice = ui.readInt("\nSelect option: ", 0, 5);
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1 -> {
                        ui.printSubHeader("Registered IPL Teams");
                        for (Team t : manager.getAllTeams()) {
                            System.out.println("  " + t.toFormattedRow());
                        }
                        ui.pause();
                    }
                    case 2 -> {
                        String query = ui.readNonEmptyLine("Enter team name or short code (e.g., CSK, Mumbai): ");
                        Team team = manager.getTeam(query);
                        ui.printSubHeader("Team Profile");
                        System.out.println(team.toDetailedReport());
                        ui.printSubHeader("Squad Roster (" + team.getRosterSize() + " players)");
                        printPlayersPaginated(team.getRoster());
                        ui.pause();
                    }
                    case 3 -> showPointsTable();
                    case 4 -> {
                        String name = ui.readNonEmptyLine("Enter new team name: ");
                        String code = ui.readLine("Enter short code (or leave blank to auto-generate): ");
                        String city = ui.readNonEmptyLine("Enter home city: ");
                        String captain = ui.readLine("Enter captain name (optional): ");
                        String coach = ui.readLine("Enter coach name (optional): ");
                        String id = String.format("TM%03d", manager.getAllTeams().size() + 1);
                        Team newTeam = new Team(id, name, code, city, captain, coach);
                        manager.addTeam(newTeam);
                        System.out.println("  [+] Team added successfully: " + newTeam.getName() + " (" + newTeam.getShortCode() + ")");
                        ui.pause();
                    }
                    case 5 -> {
                        String query = ui.readNonEmptyLine("Enter team name or short code: ");
                        String captain = ui.readLine("New Captain (leave blank to keep unchanged): ");
                        String coach = ui.readLine("New Coach (leave blank to keep unchanged): ");
                        manager.updateTeamLeadership(query, captain, coach);
                        System.out.println("  [+] Team leadership updated for " + manager.getTeam(query).getName());
                        ui.pause();
                    }
                }
            } catch (IPLException e) {
                System.out.println("  [!] Error: " + e.getMessage());
                ui.pause();
            }
        }
    }

    private void showPointsTable() {
        List<Integer> seasons = manager.getAvailableSeasons();
        if (seasons.isEmpty()) {
            System.out.println("  [!] No season match data available.");
            ui.pause();
            return;
        }
        System.out.println("  Available Seasons: " + seasons);
        int season = ui.readInt("Enter season year: ", 2008, 2100);
        List<PointsTableEntry> table = analyzer.computePointsTable(season);
        if (table.isEmpty()) {
            System.out.println("  [!] No matches found for season " + season);
        } else {
            ui.printSubHeader("IPL " + season + " POINTS TABLE");
            System.out.printf("  %-3s | %-30s | %3s | %3s | %3s | %3s | %4s | %s%n",
                    "#", "Team", "Mat", "Won", "Lst", "N/R", "Pts", "NRR");
            System.out.println("  " + "-".repeat(74));
            for (int i = 0; i < table.size(); i++) {
                System.out.println("  " + table.get(i).toFormattedRow(i + 1));
            }
        }
        ui.pause();
    }

    private void playerMenu() {
        while (true) {
            ui.printHeader("PLAYER MANAGEMENT");
            System.out.println("  1. Search Players (by Name, Team, or ID)");
            System.out.println("  2. View Detailed Player Profile");
            System.out.println("  3. Top Run Scorers (All-Time / Season Orange Cap)");
            System.out.println("  4. Top Wicket Takers (All-Time / Season Purple Cap)");
            System.out.println("  5. Top Impact Players (Polymorphic Role Scoring)");
            System.out.println("  6. Add New Player");
            System.out.println("  7. Transfer Player to Another Team");
            System.out.println("  8. Compare Two Players");
            System.out.println("  0. Back to Main Menu");

            int choice = ui.readInt("\nSelect option: ", 0, 8);
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1 -> {
                        String q = ui.readLine("Enter search text (leave blank for all): ");
                        String roleFilter = ui.readLine("Filter by role (BATSMAN/BOWLER/ALL_ROUNDER/WICKET_KEEPER or blank): ");
                        List<Player> results = roleFilter.isBlank()
                                ? manager.search(q)
                                : manager.search(q, PlayerRole.fromString(roleFilter));
                        ui.printSubHeader("Matching Players (" + results.size() + ")");
                        printPlayersPaginated(results);
                        ui.pause();
                    }
                    case 2 -> {
                        String name = ui.readNonEmptyLine("Enter player name (partial or exact, e.g., V Kohli): ");
                        List<Player> matches = manager.search(name);
                        if (matches.isEmpty()) {
                            System.out.println("  [!] No player found matching: " + name);
                        } else {
                            Player target = selectPlayerFromMatches(matches, name);
                            if (target != null) {
                                ui.printSubHeader("Player Profile: " + target.getName());
                                System.out.println(target.toDetailedReport());
                            }
                        }
                        ui.pause();
                    }
                    case 3 -> showRunLeaderboard();
                    case 4 -> showWicketLeaderboard();
                    case 5 -> {
                        int n = ui.readInt("How many top impact players to show (e.g., 15)? ", 1, 100);
                        List<Player> top = analyzer.getTopImpactPlayers(n);
                        ui.printSubHeader("Top " + top.size() + " Impact Players (Polymorphic Formula)");
                        for (int i = 0; i < top.size(); i++) {
                            System.out.printf("  %2d. %s%n", i + 1, top.get(i).toFormattedRow());
                        }
                        ui.pause();
                    }
                    case 6 -> {
                        String name = ui.readNonEmptyLine("Enter player name: ");
                        String nat = ui.readNonEmptyLine("Enter nationality: ");
                        String team = ui.readNonEmptyLine("Enter team name or code: ");
                        System.out.println("  Roles: 1=Batsman, 2=Bowler, 3=All-Rounder, 4=Wicket-Keeper");
                        int r = ui.readInt("Choose role (1-4): ", 1, 4);
                        PlayerRole role = switch (r) {
                            case 2 -> PlayerRole.BOWLER;
                            case 3 -> PlayerRole.ALL_ROUNDER;
                            case 4 -> PlayerRole.WICKET_KEEPER;
                            default -> PlayerRole.BATSMAN;
                        };
                        Player created = manager.addPlayer(name, nat, team, role);
                        int runs = ui.readIntOrDefault("Initial career runs (default 0): ", 0);
                        int balls = ui.readIntOrDefault("Initial balls faced (default 0): ", 0);
                        int wkts = ui.readIntOrDefault("Initial wickets (default 0): ", 0);
                        created.getStats().addManualBattingStats(runs, balls, 0, 0, 0);
                        created.getStats().addManualBowlingStats(wkts, 0, 0);
                        System.out.println("  [+] Player added: " + created.getId() + " - " + created.getName()
                                + " (" + created.getRole().getDisplayName() + ", " + created.getTeamName() + ")");
                        ui.pause();
                    }
                    case 7 -> {
                        String pName = ui.readNonEmptyLine("Enter player name to transfer: ");
                        String newTeam = ui.readNonEmptyLine("Enter destination team name or code: ");
                        manager.transferPlayer(pName, newTeam);
                        System.out.println("  [+] Player transferred to " + manager.getTeam(newTeam).getName());
                        ui.pause();
                    }
                    case 8 -> compareTwoPlayers();
                }
            } catch (IPLException e) {
                System.out.println("  [!] Error: " + e.getMessage());
                ui.pause();
            }
        }
    }

    private void showRunLeaderboard() {
        int season = ui.readIntOrDefault("Enter season year (or press Enter for All-Time): ", 0);
        int n = ui.readInt("Top how many players? ", 1, 50);
        if (season == 0) {
            List<Player> list = analyzer.getTopRunScorersAllTime(n);
            ui.printSubHeader("All-Time Top " + list.size() + " Run Scorers");
            for (int i = 0; i < list.size(); i++) {
                Player p = list.get(i);
                System.out.printf("  %2d. %-22s | %-26s | %5d runs | SR: %6.2f | 4s/6s: %3d/%3d%n",
                        i + 1, p.getName(), Player.truncate(p.getTeamName(), 26),
                        p.getStats().getRunsScored(), p.getStats().getStrikeRate(),
                        p.getStats().getFours(), p.getStats().getSixes());
            }
        } else {
            List<StatsAnalyzer.PlayerSeasonRank> list = analyzer.getSeasonOrangeCapLeaders(season, n);
            ui.printSubHeader("IPL " + season + " Orange Cap Standings");
            for (int i = 0; i < list.size(); i++) {
                var r = list.get(i);
                System.out.printf("  %2d. %-22s | %-26s | %4d runs (%s)%n",
                        i + 1, r.getPlayerName(), Player.truncate(r.getTeamName(), 26),
                        r.getPrimaryValue(), r.getSecondaryMetric());
            }
        }
        ui.pause();
    }

    private void showWicketLeaderboard() {
        int season = ui.readIntOrDefault("Enter season year (or press Enter for All-Time): ", 0);
        int n = ui.readInt("Top how many players? ", 1, 50);
        if (season == 0) {
            List<Player> list = analyzer.getTopWicketTakersAllTime(n);
            ui.printSubHeader("All-Time Top " + list.size() + " Wicket Takers");
            for (int i = 0; i < list.size(); i++) {
                Player p = list.get(i);
                System.out.printf("  %2d. %-22s | %-26s | %3d wkts | Overs: %6s | Econ: %5.2f%n",
                        i + 1, p.getName(), Player.truncate(p.getTeamName(), 26),
                        p.getStats().getWicketsTaken(), p.getStats().getOversBowledFormatted(),
                        p.getStats().getBowlingEconomy());
            }
        } else {
            List<StatsAnalyzer.PlayerSeasonRank> list = analyzer.getSeasonPurpleCapLeaders(season, n);
            ui.printSubHeader("IPL " + season + " Purple Cap Standings");
            for (int i = 0; i < list.size(); i++) {
                var r = list.get(i);
                System.out.printf("  %2d. %-22s | %-26s | %3d wkts (%s)%n",
                        i + 1, r.getPlayerName(), Player.truncate(r.getTeamName(), 26),
                        r.getPrimaryValue(), r.getSecondaryMetric());
            }
        }
        ui.pause();
    }

    private void compareTwoPlayers() {
        String n1 = ui.readNonEmptyLine("Enter first player name: ");
        String n2 = ui.readNonEmptyLine("Enter second player name: ");
        List<Player> m1 = manager.search(n1);
        List<Player> m2 = manager.search(n2);
        if (m1.isEmpty() || m2.isEmpty()) {
            System.out.println("  [!] Could not find one or both players.");
            ui.pause();
            return;
        }
        Player p1 = selectPlayerFromMatches(m1, n1);
        Player p2 = selectPlayerFromMatches(m2, n2);
        if (p1 == null || p2 == null) {
            ui.pause();
            return;
        }

        ui.printSubHeader("PLAYER COMPARISON");
        System.out.printf("  %-18s | %-28s | %-28s%n", "Metric", p1.getName(), p2.getName());
        System.out.println("  " + "-".repeat(79));
        System.out.printf("  %-18s | %-28s | %-28s%n", "Role", p1.getRole().getDisplayName(), p2.getRole().getDisplayName());
        System.out.printf("  %-18s | %-28s | %-28s%n", "Team", Player.truncate(p1.getTeamName(), 28), Player.truncate(p2.getTeamName(), 28));
        System.out.printf("  %-18s | %-28d | %-28d%n", "Matches", p1.getStats().getMatchesPlayed(), p2.getStats().getMatchesPlayed());
        System.out.printf("  %-18s | %-28d | %-28d%n", "Runs", p1.getStats().getRunsScored(), p2.getStats().getRunsScored());
        System.out.printf("  %-18s | %-28.2f | %-28.2f%n", "Strike Rate", p1.getStats().getStrikeRate(), p2.getStats().getStrikeRate());
        System.out.printf("  %-18s | %-28d | %-28d%n", "Highest Score", p1.getStats().getHighestScore(), p2.getStats().getHighestScore());
        System.out.printf("  %-18s | %-28d | %-28d%n", "Wickets", p1.getStats().getWicketsTaken(), p2.getStats().getWicketsTaken());
        System.out.printf("  %-18s | %-28.2f | %-28.2f%n", "Economy", p1.getStats().getBowlingEconomy(), p2.getStats().getBowlingEconomy());
        System.out.printf("  %-18s | %-28d | %-28d%n", "POTM Awards", p1.getStats().getPlayerOfMatchAwards(), p2.getStats().getPlayerOfMatchAwards());
        System.out.printf("  %-18s | %-28.1f | %-28.1f%n", "Impact Score", p1.calculateImpactScore(), p2.calculateImpactScore());
        ui.pause();
    }

    private void matchMenu() {
        while (true) {
            ui.printHeader("MATCH MANAGEMENT");
            System.out.println("  1. Browse Matches by Season");
            System.out.println("  2. Search Matches (Team, Venue, City, or POTM)");
            System.out.println("  3. View Match Details & Full Innings Scorecard");
            System.out.println("  4. Schedule / Add New Match");
            System.out.println("  5. Update / Record Match Result");
            System.out.println("  6. Delete Match");
            System.out.println("  0. Back to Main Menu");

            int choice = ui.readInt("\nSelect option: ", 0, 6);
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1 -> {
                        System.out.println("  Available Seasons: " + manager.getAvailableSeasons());
                        int season = ui.readInt("Enter season year: ", 2008, 2100);
                        List<Match> matches = manager.getMatchesBySeason(season);
                        ui.printSubHeader("IPL " + season + " Matches (" + matches.size() + ")");
                        printMatchesPaginated(matches);
                        ui.pause();
                    }
                    case 2 -> {
                        String q = ui.readNonEmptyLine("Enter team, city, venue, or player name: ");
                        List<Match> matches = manager.searchMatches(q);
                        ui.printSubHeader("Search Results (" + matches.size() + ")");
                        printMatchesPaginated(matches);
                        ui.pause();
                    }
                    case 3 -> {
                        int matchId = ui.readInt("Enter Match ID (e.g., 1 to 636): ", 1, 999999);
                        Match m = manager.searchMatches(matchId);
                        ui.printSubHeader("Match Summary");
                        System.out.println(m.toDetailedReport());
                        List<InningsScorecard> cards = manager.getMatchScorecards(matchId);
                        if (cards.isEmpty()) {
                            System.out.println("\n  (No ball-by-ball deliveries recorded for this match.)");
                        } else {
                            for (InningsScorecard card : cards) {
                                System.out.print(card.renderScorecard());
                            }
                        }
                        ui.pause();
                    }
                    case 4 -> addNewMatchFlow();
                    case 5 -> {
                        int matchId = ui.readInt("Enter Match ID to update: ", 1, 999999);
                        Match m = manager.searchMatches(matchId);
                        System.out.println("  Match: " + m.getTeam1() + " vs " + m.getTeam2());
                        String winner = ui.readLine("Winner (" + m.getTeam1() + " or " + m.getTeam2() + ", blank if NR): ");
                        String resType = ui.readLine("Result type (normal/tie/no result, default normal): ");
                        if (resType.isBlank()) resType = "normal";
                        int runs = ui.readIntOrDefault("Win by runs (0 if won by wickets): ", 0);
                        int wkts = ui.readIntOrDefault("Win by wickets (0 if won by runs): ", 0);
                        String potm = ui.readLine("Player of the Match: ");
                        manager.recordMatchResult(matchId, winner, resType, runs, wkts, potm);
                        System.out.println("  [+] Match #" + matchId + " updated: " + m.getFormattedMargin());
                        ui.pause();
                    }
                    case 6 -> {
                        int matchId = ui.readInt("Enter Match ID to delete: ", 1, 999999);
                        manager.deleteMatch(matchId);
                        System.out.println("  [+] Match #" + matchId + " deleted.");
                        ui.pause();
                    }
                }
            } catch (IPLException e) {
                System.out.println("  [!] Error: " + e.getMessage());
                ui.pause();
            }
        }
    }

    private void addNewMatchFlow() throws IPLException {
        int nextId = manager.getNextAvailableMatchId();
        int id = ui.readIntOrDefault("Match ID (Enter for " + nextId + "): ", nextId);
        int season = ui.readInt("Season year (e.g., 2026): ", 2008, 2100);
        String date = ui.readNonEmptyLine("Date (YYYY-MM-DD): ");
        String city = ui.readNonEmptyLine("City: ");
        String venue = ui.readNonEmptyLine("Venue: ");
        String t1Input = ui.readNonEmptyLine("Team 1 (name or short code): ");
        String t2Input = ui.readNonEmptyLine("Team 2 (name or short code): ");

        String team1 = resolveTeamNameOrRaw(t1Input);
        String team2 = resolveTeamNameOrRaw(t2Input);

        String tossWinner = ui.readLine("Toss winner (optional): ");
        String tossDecision = ui.readLine("Toss decision (bat/field, optional): ");
        String winner = ui.readLine("Winner (optional if scheduled): ");
        int winRuns = ui.readIntOrDefault("Win by runs (0): ", 0);
        int winWkts = ui.readIntOrDefault("Win by wickets (0): ", 0);
        String potm = ui.readLine("Player of the Match (optional): ");

        Match match = new Match(id, season, city, date, team1, team2,
                tossWinner, tossDecision, "normal", false, winner,
                winRuns, winWkts, potm, venue, "", "", "");
        manager.addMatch(match);
        System.out.println("  [+] Match #" + id + " added: " + team1 + " vs " + team2);
        ui.pause();
    }

    private String resolveTeamNameOrRaw(String input) {
        try {
            return manager.getTeam(input).getName();
        } catch (IPLException e) {
            return input;
        }
    }

    private void analyticsMenu() {
        while (true) {
            ui.printHeader("ANALYTICS & TOURNAMENT RECORDS");
            System.out.println("  1. Team Head-to-Head Record");
            System.out.println("  2. Most Player of the Match Awards");
            System.out.println("  3. Most Active IPL Venues");
            System.out.println("  0. Back to Main Menu");

            int choice = ui.readInt("\nSelect option: ", 0, 3);
            if (choice == 0) return;

            switch (choice) {
                case 1 -> {
                    try {
                        Team t1 = manager.getTeam(ui.readNonEmptyLine("Enter Team A (name or code): "));
                        Team t2 = manager.getTeam(ui.readNonEmptyLine("Enter Team B (name or code): "));
                        var h2h = analyzer.getHeadToHead(t1.getName(), t2.getName());
                        ui.printSubHeader("Head-to-Head: " + t1.getShortCode() + " vs " + t2.getShortCode());
                        System.out.println("  Total Matches : " + h2h.getTotalMatches());
                        System.out.println("  " + t1.getName() + " Wins : " + h2h.getTeamAWins());
                        System.out.println("  " + t2.getName() + " Wins : " + h2h.getTeamBWins());
                        System.out.println("  Ties (Super Over): " + h2h.getTies() + " | No Result: " + h2h.getNoResults());
                    } catch (IPLException e) {
                        System.out.println("  [!] Error: " + e.getMessage());
                    }
                    ui.pause();
                }
                case 2 -> {
                    ui.printSubHeader("Top 15 Player of the Match Award Winners");
                    List<Map.Entry<String, Integer>> list = analyzer.getTopPlayerOfMatchWinners(15);
                    for (int i = 0; i < list.size(); i++) {
                        System.out.printf("  %2d. %-25s — %d awards%n", i + 1, list.get(i).getKey(), list.get(i).getValue());
                    }
                    ui.pause();
                }
                case 3 -> {
                    ui.printSubHeader("Top 15 Most Active Venues");
                    List<Map.Entry<String, Integer>> list = analyzer.getMostActiveVenues(15);
                    for (int i = 0; i < list.size(); i++) {
                        System.out.printf("  %2d. %-55s — %d matches%n", i + 1, list.get(i).getKey(), list.get(i).getValue());
                    }
                    ui.pause();
                }
            }
        }
    }

    private void exportMenu() {
        ui.printHeader("EXPORT REPORTS TO CSV");
        Path exportDir = Paths.get("exports");
        System.out.println("  1. Export Season Points Table");
        System.out.println("  2. Export All Players Summary");
        System.out.println("  3. Export All Matches");
        System.out.println("  0. Back");
        int choice = ui.readInt("\nSelect option: ", 0, 3);
        if (choice == 0) return;

        try {
            switch (choice) {
                case 1 -> {
                    int season = ui.readInt("Enter season year: ", 2008, 2100);
                    Path out = exporter.exportPointsTable(exportDir, season, analyzer.computePointsTable(season));
                    System.out.println("  [+] Exported to: " + out.toAbsolutePath());
                }
                case 2 -> {
                    Path out = exporter.exportPlayersSummary(exportDir, manager.getAllPlayers());
                    System.out.println("  [+] Exported to: " + out.toAbsolutePath());
                }
                case 3 -> {
                    Path out = exporter.exportMatches(exportDir, manager.getAllMatches());
                    System.out.println("  [+] Exported to: " + out.toAbsolutePath());
                }
            }
        } catch (IOException e) {
            System.out.println("  [!] Export failed: " + e.getMessage());
        }
        ui.pause();
    }

    private Player selectPlayerFromMatches(List<Player> matches, String query) {
        for (Player p : matches) {
            if (p.getName().equalsIgnoreCase(query.trim())) {
                return p;
            }
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        System.out.println("  Multiple players matched:");
        int limit = Math.min(15, matches.size());
        for (int i = 0; i < limit; i++) {
            System.out.printf("  %2d. %s (%s)%n", i + 1, matches.get(i).getName(), matches.get(i).getTeamName());
        }
        int idx = ui.readInt("Select player number (0 to cancel): ", 0, limit);
        return idx == 0 ? null : matches.get(idx - 1);
    }

    private void printPlayersPaginated(List<Player> players) {
        if (players.isEmpty()) {
            System.out.println("  (No players found.)");
            return;
        }
        int pageSize = 20;
        for (int i = 0; i < players.size(); i++) {
            System.out.println("  " + players.get(i).toFormattedRow());
            if ((i + 1) % pageSize == 0 && (i + 1) < players.size()) {
                String ans = ui.readLine(String.format("%n-- Shown %d of %d. Press [Enter] for next page or 'q' to stop: ",
                        i + 1, players.size()));
                if (ans.equalsIgnoreCase("q")) break;
            }
        }
    }

    private void printMatchesPaginated(List<Match> matches) {
        if (matches.isEmpty()) {
            System.out.println("  (No matches found.)");
            return;
        }
        int pageSize = 20;
        for (int i = 0; i < matches.size(); i++) {
            System.out.println("  " + matches.get(i).toFormattedRow());
            if ((i + 1) % pageSize == 0 && (i + 1) < matches.size()) {
                String ans = ui.readLine(String.format("%n-- Shown %d of %d. Press [Enter] for next page or 'q' to stop: ",
                        i + 1, matches.size()));
                if (ans.equalsIgnoreCase("q")) break;
            }
        }
    }
}
