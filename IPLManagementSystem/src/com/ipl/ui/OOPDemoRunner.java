package com.ipl.ui;

import com.ipl.exception.DuplicateRecordException;
import com.ipl.exception.IPLException;
import com.ipl.exception.InvalidInputException;
import com.ipl.model.AllRounder;
import com.ipl.model.Batsman;
import com.ipl.model.Bowler;
import com.ipl.model.Match;
import com.ipl.model.Person;
import com.ipl.model.Player;
import com.ipl.model.PlayerRole;
import com.ipl.model.Team;
import com.ipl.model.Umpire;
import com.ipl.model.WicketKeeper;
import com.ipl.service.IPLManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive demonstration of all four Object-Oriented Programming (OOP) pillars
 * plus custom exception handling using live IPL Management System objects.
 */
public class OOPDemoRunner {
    private final IPLManager manager;
    private final ConsoleHelper ui;

    public OOPDemoRunner(IPLManager manager, ConsoleHelper ui) {
        this.manager = manager;
        this.ui = ui;
    }

    public void runDemo() {
        ui.printHeader("OOP CONCEPTS LIVE DEMONSTRATION (JAVA)");

        // 1. Encapsulation
        ui.printSubHeader("1. ENCAPSULATION (Private Fields, Validation, Unmodifiable Views)");
        List<Team> teams = manager.getAllTeams();
        if (!teams.isEmpty()) {
            Team sampleTeam = teams.get(0);
            System.out.println("  Team '" + sampleTeam.getName() + "' hides its internal roster map behind");
            System.out.println("  getRoster(), which returns an unmodifiable List (" + sampleTeam.getRosterSize() + " players).");
            try {
                sampleTeam.getRoster().clear();
            } catch (UnsupportedOperationException ex) {
                System.out.println("  -> Verified: External attempt to call getRoster().clear() threw UnsupportedOperationException!");
            }
        }

        // 2. Inheritance & Abstraction
        ui.printSubHeader("2. INHERITANCE & ABSTRACTION (Person -> Player -> Subclasses & Umpire)");
        List<Person> tournamentPeople = new ArrayList<>();
        Player sampleBat = findFirstByRole(PlayerRole.BATSMAN);
        Player sampleBowl = findFirstByRole(PlayerRole.BOWLER);
        Player sampleAR = findFirstByRole(PlayerRole.ALL_ROUNDER);
        Player sampleWK = findFirstByRole(PlayerRole.WICKET_KEEPER);

        if (sampleBat != null) tournamentPeople.add(sampleBat);
        if (sampleBowl != null) tournamentPeople.add(sampleBowl);
        if (sampleAR != null) tournamentPeople.add(sampleAR);
        if (sampleWK != null) tournamentPeople.add(sampleWK);
        if (!manager.getAllUmpires().isEmpty()) {
            tournamentPeople.add(manager.getAllUmpires().get(0));
        } else {
            tournamentPeople.add(new Umpire("UMP999", "S Ravi", "India"));
        }

        System.out.println("  Iterating a polymorphic List<Person> calling abstract getRoleDescription():");
        for (Person p : tournamentPeople) {
            System.out.printf("   - %-24s | Class: %-14s | Role: %s%n",
                    p.getName(), p.getClass().getSimpleName(), p.getRoleDescription());
        }

        // 3. Runtime Polymorphism
        ui.printSubHeader("3. RUNTIME POLYMORPHISM (Dynamic Dispatch via Player.calculateImpactScore())");
        List<Player> polymorphicPlayers = new ArrayList<>();
        if (sampleBat != null) polymorphicPlayers.add(sampleBat);
        if (sampleBowl != null) polymorphicPlayers.add(sampleBowl);
        if (sampleAR != null) polymorphicPlayers.add(sampleAR);
        if (sampleWK != null) polymorphicPlayers.add(sampleWK);
        if (polymorphicPlayers.isEmpty()) {
            polymorphicPlayers.add(new Batsman("DEMO1", "Demo Batsman", "India", "Demo Team"));
            polymorphicPlayers.add(new Bowler("DEMO2", "Demo Bowler", "India", "Demo Team"));
            polymorphicPlayers.add(new AllRounder("DEMO3", "Demo AllRounder", "India", "Demo Team"));
            polymorphicPlayers.add(new WicketKeeper("DEMO4", "Demo Keeper", "India", "Demo Team"));
        }

        for (Player p : polymorphicPlayers) {
            System.out.printf("   - %-20s [%-13s] -> Impact: %7.1f | %s%n",
                    p.getName(), p.getClass().getSimpleName(),
                    p.calculateImpactScore(), p.getPerformanceSummary());
        }

        // 4. Compile-Time Polymorphism (Method Overloading)
        ui.printSubHeader("4. COMPILE-TIME POLYMORPHISM (Method Overloading in IPLManager.searchMatches)");
        if (!manager.getAllMatches().isEmpty()) {
            Match first = manager.getAllMatches().get(0);
            try {
                Match byId = manager.searchMatches(first.getMatchId());
                List<Match> byTeam = manager.searchMatches(first.getTeam1());
                List<Match> bySeasonAndTeam = manager.searchMatches(first.getSeason(), first.getTeam1());
                System.out.println("   - searchMatches(" + first.getMatchId() + ")                -> 1 match (" + byId.getDate() + ")");
                System.out.println("   - searchMatches(\"" + first.getTeam1() + "\") -> " + byTeam.size() + " matches");
                System.out.println("   - searchMatches(" + first.getSeason() + ", \"" + first.getTeam1() + "\") -> " + bySeasonAndTeam.size() + " matches");
            } catch (IPLException e) {
                System.out.println("   - Error: " + e.getMessage());
            }
        }

        // 5. Custom Exception Hierarchy
        ui.printSubHeader("5. CUSTOM EXCEPTION HANDLING (IPLException Hierarchy)");
        try {
            if (!teams.isEmpty()) {
                manager.addTeam(new Team("DUP01", teams.get(0).getName(), "DUP", "City", "Cap", "Coach"));
            }
        } catch (DuplicateRecordException e) {
            System.out.println("   - Caught DuplicateRecordException: " + e.getMessage());
        } catch (InvalidInputException e) {
            System.out.println("   - Caught InvalidInputException: " + e.getMessage());
        }
        try {
            manager.searchMatches(999999);
        } catch (IPLException e) {
            System.out.println("   - Caught " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        ui.pause();
    }

    private Player findFirstByRole(PlayerRole role) {
        Player best = null;
        for (Player p : manager.getAllPlayers()) {
            if (p.getRole() == role) {
                if (best == null || p.calculateImpactScore() > best.calculateImpactScore()) {
                    best = p;
                }
            }
        }
        return best;
    }
}
