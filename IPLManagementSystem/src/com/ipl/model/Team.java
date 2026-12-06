package com.ipl.model;

import com.ipl.interfaces.Reportable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents an IPL Franchise Team with an encapsulated player roster
 * and historical tournament record.
 */
public class Team implements Reportable {
    private final String id;
    private final String name;
    private final String shortCode;
    private String homeCity;
    private String captain;
    private String coach;
    private final Map<String, Player> roster = new LinkedHashMap<>();

    private int matchesPlayed;
    private int matchesWon;
    private int matchesLost;
    private int ties;
    private int noResults;

    public Team(String id, String name, String shortCode, String homeCity, String captain, String coach) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Team ID cannot be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be blank.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.shortCode = (shortCode == null || shortCode.isBlank()) ? generateShortCode(name) : shortCode.trim().toUpperCase();
        this.homeCity = (homeCity == null || homeCity.isBlank()) ? "India" : homeCity.trim();
        this.captain = (captain == null || captain.isBlank()) ? "TBD" : captain.trim();
        this.coach = (coach == null || coach.isBlank()) ? "TBD" : coach.trim();
    }

    public static String generateShortCode(String teamName) {
        if (teamName == null || teamName.isBlank()) {
            return "IPL";
        }
        String[] words = teamName.trim().split("\\s+");
        if (words.length == 1) {
            return words[0].substring(0, Math.min(3, words[0].length())).toUpperCase();
        }
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0)));
            }
        }
        return sb.toString();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getHomeCity() {
        return homeCity;
    }

    public void setHomeCity(String homeCity) {
        if (homeCity != null && !homeCity.isBlank()) {
            this.homeCity = homeCity.trim();
        }
    }

    public String getCaptain() {
        return captain;
    }

    public void setCaptain(String captain) {
        if (captain != null && !captain.isBlank()) {
            this.captain = captain.trim();
        }
    }

    public String getCoach() {
        return coach;
    }

    public void setCoach(String coach) {
        if (coach != null && !coach.isBlank()) {
            this.coach = coach.trim();
        }
    }

    public void addPlayer(Player player) {
        if (player != null) {
            roster.put(player.getName().toLowerCase(), player);
        }
    }

    public boolean removePlayer(String playerName) {
        if (playerName == null) {
            return false;
        }
        return roster.remove(playerName.trim().toLowerCase()) != null;
    }

    public List<Player> getRoster() {
        return Collections.unmodifiableList(new ArrayList<>(roster.values()));
    }

    public int getRosterSize() {
        return roster.size();
    }

    public void recordMatchOutcome(boolean won, boolean tied, boolean noResult) {
        matchesPlayed++;
        if (noResult) {
            noResults++;
        } else if (tied) {
            ties++;
            if (won) {
                matchesWon++;
            } else {
                matchesLost++;
            }
        } else if (won) {
            matchesWon++;
        } else {
            matchesLost++;
        }
    }

    public void resetRecord() {
        matchesPlayed = 0;
        matchesWon = 0;
        matchesLost = 0;
        ties = 0;
        noResults = 0;
    }

    public int getMatchesPlayed() {
        return matchesPlayed;
    }

    public int getMatchesWon() {
        return matchesWon;
    }

    public int getMatchesLost() {
        return matchesLost;
    }

    public int getTies() {
        return ties;
    }

    public int getNoResults() {
        return noResults;
    }

    public double getWinPercentage() {
        int decided = matchesPlayed - noResults;
        if (decided <= 0) {
            return 0.0;
        }
        return (matchesWon * 100.0) / decided;
    }

    @Override
    public String toFormattedRow() {
        return String.format("%-6s | %-30s | %-13s | Mat:%3d | W:%3d | L:%3d | Win%%:%5.1f%% | Squad:%3d",
                shortCode,
                Player.truncate(name, 30),
                Player.truncate(homeCity, 13),
                matchesPlayed,
                matchesWon,
                matchesLost,
                getWinPercentage(),
                roster.size());
    }

    @Override
    public String toDetailedReport() {
        return String.format(
                "Team ID       : %s%n" +
                "Name          : %s (%s)%n" +
                "Home City     : %s%n" +
                "Captain       : %s%n" +
                "Coach         : %s%n" +
                "Overall Record: %d Played | %d Won | %d Lost | %d Tied | %d No Result (Win%%: %.2f%%)%n" +
                "Squad Size    : %d players",
                id, name, shortCode, homeCity, captain, coach,
                matchesPlayed, matchesWon, matchesLost, ties, noResults, getWinPercentage(),
                roster.size());
    }
}
