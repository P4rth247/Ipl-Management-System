package com.ipl.test;

import com.ipl.data.CsvUtils;
import com.ipl.data.IPLDataLoader;
import com.ipl.exception.DuplicateRecordException;
import com.ipl.exception.RecordNotFoundException;
import com.ipl.model.Batsman;
import com.ipl.model.Bowler;
import com.ipl.model.InningsScorecard;
import com.ipl.model.Match;
import com.ipl.model.Player;
import com.ipl.model.PlayerRole;
import com.ipl.model.PointsTableEntry;
import com.ipl.model.Team;
import com.ipl.service.IPLManager;
import com.ipl.service.ReportExporter;
import com.ipl.service.StatsAnalyzer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Self-contained verification suite (zero external test framework dependencies).
 * Verifies CSV parsing, OOP polymorphism, CRUD/exceptions, real dataset loading,
 * scorecards, points table NRR, and CSV export.
 */
public class IPLSystemTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Running IPL Management System Test Suite...");

        testCsvQuotedParsing();
        testPolymorphismAndEncapsulation();
        testCrudAndCustomExceptions();
        testRealDatasetIfPresent(args);

        System.out.printf("%nTest Summary: %d passed, %d failed.%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testCsvQuotedParsing() {
        String sample = "1,2017,Hyderabad,2017-04-05,Sunrisers Hyderabad,Royal Challengers Bangalore,RCB,field,normal,0,SRH,35,0,Yuvraj Singh,\"Rajiv Gandhi International Stadium, Uppal\",AY Dandekar,NJ Llong,";
        List<String> cols = CsvUtils.parseLine(sample);
        assertEquals(18, cols.size(), "CSV column count with trailing empty field");
        assertEquals("Rajiv Gandhi International Stadium, Uppal", cols.get(14), "Quoted venue with comma");
        assertEquals("", cols.get(17), "Trailing empty umpire3 field");
    }

    private static void testPolymorphismAndEncapsulation() {
        Player bat = new Batsman("P1", "Test Batter", "India", "Mumbai Indians");
        bat.getStats().addManualBattingStats(500, 350, 45, 20, 10);

        Player bowl = new Bowler("P2", "Test Bowler", "India", "Mumbai Indians");
        bowl.getStats().addManualBowlingStats(20, 480, 560);

        assertTrue(bat.calculateImpactScore() > 0, "Batsman impact score > 0");
        assertTrue(bowl.calculateImpactScore() > 0, "Bowler impact score > 0");
        assertTrue(bat.getRole() == PlayerRole.BATSMAN, "Batsman role enum");
        assertTrue(bowl.getRole() == PlayerRole.BOWLER, "Bowler role enum");

        Team t = new Team("T1", "Mumbai Indians", "MI", "Mumbai", "RG Sharma", "M Jayawardene");
        t.addPlayer(bat);
        boolean threw = false;
        try {
            t.getRoster().clear();
        } catch (UnsupportedOperationException e) {
            threw = true;
        }
        assertTrue(threw, "Team.getRoster() returns unmodifiable view");
    }

    private static void testCrudAndCustomExceptions() throws Exception {
        IPLManager mgr = new IPLManager();
        mgr.addTeam(new Team("TM001", "Chennai Super Kings", "CSK", "Chennai", "MS Dhoni", "S Fleming"));

        boolean dupTeam = false;
        try {
            mgr.addTeam(new Team("TM002", "Chennai Super Kings", "CSK", "Chennai", "MS Dhoni", "S Fleming"));
        } catch (DuplicateRecordException e) {
            dupTeam = true;
        }
        assertTrue(dupTeam, "DuplicateRecordException on duplicate team");

        Player p = mgr.addPlayer("MS Dhoni", "India", "CSK", PlayerRole.WICKET_KEEPER);
        assertEquals("Chennai Super Kings", p.getTeamName(), "Team short code resolution");

        Match m = new Match(1, 2026, "Chennai", "2026-04-01",
                "Chennai Super Kings", "Mumbai Indians", "CSK", "bat",
                "normal", false, "Chennai Super Kings", 12, 0, "MS Dhoni",
                "Chepauk", "Ump1", "Ump2", "");
        mgr.addMatch(m);
        assertEquals(1, mgr.searchMatches("CSK").size(), "Overloaded searchMatches(String)");
        assertEquals(1, mgr.searchMatches(2026, "Chennai").size(), "Overloaded searchMatches(int, String)");

        boolean notFound = false;
        try {
            mgr.searchMatches(99999);
        } catch (RecordNotFoundException e) {
            notFound = true;
        }
        assertTrue(notFound, "RecordNotFoundException on missing match");
    }

    private static void testRealDatasetIfPresent(String[] args) throws Exception {
        Path matchesPath = findFile(args.length > 0 ? args[0] : null, "matches.csv");
        Path deliveriesPath = findFile(args.length > 1 ? args[1] : null, "deliveries.csv");
        if (matchesPath == null || deliveriesPath == null) {
            System.out.println("  [SKIP] Real dataset files not found in data/ or Downloads.");
            return;
        }
        IPLManager mgr = new IPLManager();
        new IPLDataLoader().loadAll(mgr, matchesPath, deliveriesPath);

        assertEquals(636, mgr.getAllMatches().size(), "Loaded all 636 matches");
        assertTrue(mgr.getTotalDeliveriesCount() > 150000, "Loaded > 150,000 deliveries");
        assertTrue(mgr.getAllTeams().size() >= 13, "Loaded IPL teams");
        assertTrue(mgr.getAllPlayers().size() > 400, "Inferred > 400 IPL players");

        List<InningsScorecard> cards = mgr.getMatchScorecards(1);
        assertEquals(2, cards.size(), "Match #1 has 2 innings scorecards");
        assertEquals(207, cards.get(0).getTotalRuns(), "Match #1 1st innings SRH total is 207");
        assertEquals(172, cards.get(1).getTotalRuns(), "Match #1 2nd innings RCB total is 172");

        StatsAnalyzer analyzer = new StatsAnalyzer(mgr);
        List<PointsTableEntry> pts2016 = analyzer.computePointsTable(2016);
        assertEquals(8, pts2016.size(), "IPL 2016 points table has 8 teams");

        var orange2016 = analyzer.getSeasonOrangeCapLeaders(2016, 1);
        assertEquals("V Kohli", orange2016.get(0).getPlayerName(), "2016 Orange Cap is V Kohli");
        assertEquals(973, orange2016.get(0).getPrimaryValue(), "V Kohli scored 973 runs in 2016");

        Path tmpExport = Files.createTempDirectory("ipl_test_export");
        Path outCsv = new ReportExporter().exportPointsTable(tmpExport, 2016, pts2016);
        assertTrue(Files.exists(outCsv) && Files.size(outCsv) > 50, "Exported points table CSV");
    }

    private static Path findFile(String arg, String name) {
        if (arg != null && Files.exists(Paths.get(arg))) return Paths.get(arg);
        Path p1 = Paths.get("data", name);
        if (Files.exists(p1)) return p1;
        Path p2 = Paths.get(System.getProperty("user.home"), "Downloads", name);
        if (Files.exists(p2)) return p2;
        return null;
    }

    private static void assertTrue(boolean cond, String label) {
        if (cond) {
            passed++;
            System.out.println("  [PASS] " + label);
        } else {
            failed++;
            System.out.println("  [FAIL] " + label);
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
            passed++;
            System.out.println("  [PASS] " + label);
        } else {
            failed++;
            System.out.println("  [FAIL] " + label + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }
}
