package com.ipl.service;

import com.ipl.data.IPLDataLoader;
import com.ipl.exception.DuplicateRecordException;
import com.ipl.exception.InvalidInputException;
import com.ipl.exception.RecordNotFoundException;
import com.ipl.interfaces.Searchable;
import com.ipl.model.Delivery;
import com.ipl.model.InningsScorecard;
import com.ipl.model.Match;
import com.ipl.model.Player;
import com.ipl.model.PlayerRole;
import com.ipl.model.Team;
import com.ipl.model.Umpire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Centralized repository and business service for the IPL Management System.
 * Demonstrates Encapsulation, Compile-Time Polymorphism (method overloading),
 * and Runtime Polymorphism (handling Player/Person hierarchies).
 */
public class IPLManager implements Searchable<Player> {
    private final Map<String, Team> teamsByKey = new LinkedHashMap<>();
    private final Map<String, Player> playersByKey = new LinkedHashMap<>();
    private final Map<Integer, Match> matchesById = new TreeMap<>();
    private final Map<Integer, List<Delivery>> deliveriesByMatchId = new HashMap<>();
    private final Map<String, Umpire> umpiresByKey = new LinkedHashMap<>();
    private long totalDeliveriesCount = 0;

    // --- Internal Loader Hooks ---

    public void putLoadedTeam(Team team) {
        teamsByKey.put(normalize(team.getName()), team);
    }

    public boolean hasTeam(String teamName) {
        return teamName != null && teamsByKey.containsKey(normalize(teamName));
    }

    public void putLoadedPlayer(Player player) {
        playersByKey.put(normalize(player.getName()), player);
        Team team = teamsByKey.get(normalize(player.getTeamName()));
        if (team != null) {
            team.addPlayer(player);
        }
    }

    public void putLoadedMatch(Match match) {
        matchesById.put(match.getMatchId(), match);
    }

    public void addLoadedDelivery(Delivery delivery) {
        deliveriesByMatchId
                .computeIfAbsent(delivery.getMatchId(), k -> new ArrayList<>())
                .add(delivery);
        totalDeliveriesCount++;
    }

    public Umpire getOrCreateUmpire(String name, String id) {
        return umpiresByKey.computeIfAbsent(normalize(name), k -> new Umpire(id, name, "Unknown"));
    }

    public void recalculateTeamRecords() {
        for (Team t : teamsByKey.values()) {
            t.resetRecord();
        }
        for (Match m : matchesById.values()) {
            Team t1 = teamsByKey.get(normalize(m.getTeam1()));
            Team t2 = teamsByKey.get(normalize(m.getTeam2()));
            boolean isNoResult = "no result".equalsIgnoreCase(m.getResult()) || m.getWinner().isEmpty();
            boolean isTie = "tie".equalsIgnoreCase(m.getResult());

            if (t1 != null) {
                boolean won = !isNoResult && m.getWinner().equalsIgnoreCase(m.getTeam1());
                t1.recordMatchOutcome(won, isTie, isNoResult);
            }
            if (t2 != null) {
                boolean won = !isNoResult && m.getWinner().equalsIgnoreCase(m.getTeam2());
                t2.recordMatchOutcome(won, isTie, isNoResult);
            }
        }
    }

    // --- Team Management ---

    public void addTeam(Team team) throws DuplicateRecordException, InvalidInputException {
        if (team == null) {
            throw new InvalidInputException("Team cannot be null.");
        }
        String key = normalize(team.getName());
        if (teamsByKey.containsKey(key)) {
            throw new DuplicateRecordException("Team already exists: " + team.getName());
        }
        teamsByKey.put(key, team);
    }

    public Team getTeam(String nameOrCode) throws RecordNotFoundException {
        if (nameOrCode == null || nameOrCode.isBlank()) {
            throw new RecordNotFoundException("Team identifier cannot be blank.");
        }
        String key = normalize(nameOrCode);
        if (teamsByKey.containsKey(key)) {
            return teamsByKey.get(key);
        }
        for (Team t : teamsByKey.values()) {
            if (t.getShortCode().equalsIgnoreCase(nameOrCode.trim())
                    || t.getName().toLowerCase().contains(key)) {
                return t;
            }
        }
        throw new RecordNotFoundException("No team found matching: " + nameOrCode);
    }

    public void updateTeamLeadership(String teamName, String captain, String coach) throws RecordNotFoundException {
        Team team = getTeam(teamName);
        if (captain != null && !captain.isBlank()) {
            team.setCaptain(captain);
        }
        if (coach != null && !coach.isBlank()) {
            team.setCoach(coach);
        }
    }

    public List<Team> getAllTeams() {
        return Collections.unmodifiableList(new ArrayList<>(teamsByKey.values()));
    }

    // --- Player Management (Includes Overloaded Methods) ---

    public void addPlayer(Player player) throws DuplicateRecordException, InvalidInputException {
        if (player == null) {
            throw new InvalidInputException("Player cannot be null.");
        }
        String key = normalize(player.getName());
        if (playersByKey.containsKey(key)) {
            throw new DuplicateRecordException("Player already exists: " + player.getName());
        }
        playersByKey.put(key, player);
        Team team = teamsByKey.get(normalize(player.getTeamName()));
        if (team != null) {
            team.addPlayer(player);
        }
    }

    /**
     * Overloaded addPlayer convenience method (Compile-Time Polymorphism).
     */
    public Player addPlayer(String name, String nationality, String teamName, PlayerRole role)
            throws DuplicateRecordException, InvalidInputException, RecordNotFoundException {
        if (name == null || name.isBlank()) {
            throw new InvalidInputException("Player name cannot be blank.");
        }
        Team resolvedTeam = getTeam(teamName);
        String newId = String.format("PL%04d", playersByKey.size() + 1);
        Player player = IPLDataLoader.createPlayerInstance(newId, name, nationality, resolvedTeam.getName(), role);
        addPlayer(player);
        return player;
    }

    public Player getPlayer(String name) throws RecordNotFoundException {
        if (name == null || name.isBlank()) {
            throw new RecordNotFoundException("Player name cannot be blank.");
        }
        String key = normalize(name);
        if (playersByKey.containsKey(key)) {
            return playersByKey.get(key);
        }
        throw new RecordNotFoundException("No exact player found with name: " + name);
    }

    public void transferPlayer(String playerName, String newTeamQuery)
            throws RecordNotFoundException {
        Player player = findSinglePlayer(playerName);
        Team newTeam = getTeam(newTeamQuery);
        Team oldTeam = teamsByKey.get(normalize(player.getTeamName()));
        if (oldTeam != null) {
            oldTeam.removePlayer(player.getName());
        }
        player.setTeamName(newTeam.getName());
        newTeam.addPlayer(player);
    }

    private Player findSinglePlayer(String query) throws RecordNotFoundException {
        String key = normalize(query);
        if (playersByKey.containsKey(key)) {
            return playersByKey.get(key);
        }
        List<Player> matches = search(query);
        if (matches.isEmpty()) {
            throw new RecordNotFoundException("No player found matching: " + query);
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        // Prefer exact prefix if multiple
        for (Player p : matches) {
            if (p.getName().equalsIgnoreCase(query.trim())) {
                return p;
            }
        }
        return matches.get(0);
    }

    @Override
    public List<Player> search(String query) {
        if (query == null || query.isBlank()) {
            return getAllPlayers();
        }
        String q = normalize(query);
        List<Player> results = new ArrayList<>();
        for (Player p : playersByKey.values()) {
            if (p.getName().toLowerCase().contains(q)
                    || p.getTeamName().toLowerCase().contains(q)
                    || p.getId().toLowerCase().equals(q)) {
                results.add(p);
            }
        }
        return results;
    }

    /**
     * Overloaded player search filtered by PlayerRole (Compile-Time Polymorphism).
     */
    public List<Player> search(String query, PlayerRole role) {
        List<Player> base = search(query);
        if (role == null) {
            return base;
        }
        List<Player> filtered = new ArrayList<>();
        for (Player p : base) {
            if (p.getRole() == role) {
                filtered.add(p);
            }
        }
        return filtered;
    }

    public List<Player> getAllPlayers() {
        return Collections.unmodifiableList(new ArrayList<>(playersByKey.values()));
    }

    // --- Match Management (Includes Overloaded Search & Result Methods) ---

    public void addMatch(Match match) throws DuplicateRecordException, InvalidInputException {
        if (match == null) {
            throw new InvalidInputException("Match cannot be null.");
        }
        if (matchesById.containsKey(match.getMatchId())) {
            throw new DuplicateRecordException("Match ID already exists: " + match.getMatchId());
        }
        if (match.getTeam1().equalsIgnoreCase(match.getTeam2())) {
            throw new InvalidInputException("A team cannot play against itself.");
        }
        matchesById.put(match.getMatchId(), match);
        recalculateTeamRecords();
    }

    public void deleteMatch(int matchId) throws RecordNotFoundException {
        if (matchesById.remove(matchId) == null) {
            throw new RecordNotFoundException("Match not found with ID: " + matchId);
        }
        deliveriesByMatchId.remove(matchId);
        recalculateTeamRecords();
    }

    public void recordMatchResult(int matchId, String winner, int winByRuns, int winByWickets, String potm)
            throws RecordNotFoundException, InvalidInputException {
        recordMatchResult(matchId, winner, "normal", winByRuns, winByWickets, potm);
    }

    /**
     * Overloaded recordMatchResult supporting explicit result type (normal/tie/no result).
     */
    public void recordMatchResult(
            int matchId, String winner, String resultType,
            int winByRuns, int winByWickets, String potm)
            throws RecordNotFoundException, InvalidInputException {
        Match m = searchMatches(matchId);
        if (!"no result".equalsIgnoreCase(resultType) && winner != null && !winner.isBlank()) {
            if (!winner.equalsIgnoreCase(m.getTeam1()) && !winner.equalsIgnoreCase(m.getTeam2())) {
                throw new InvalidInputException("Winner must be one of the two participating teams.");
            }
        }
        m.updateResult(winner, resultType, winByRuns, winByWickets, potm);
        recalculateTeamRecords();
    }

    public Match searchMatches(int matchId) throws RecordNotFoundException {
        Match m = matchesById.get(matchId);
        if (m == null) {
            throw new RecordNotFoundException("Match not found with ID: " + matchId);
        }
        return m;
    }

    public List<Match> searchMatches(String teamOrVenueQuery) {
        if (teamOrVenueQuery == null || teamOrVenueQuery.isBlank()) {
            return getAllMatches();
        }
        String q = normalize(teamOrVenueQuery);
        String resolvedTeamName = resolveShortCodeIfExact(teamOrVenueQuery);
        List<Match> list = new ArrayList<>();
        for (Match m : matchesById.values()) {
            if (m.involvesTeam(q)
                    || (resolvedTeamName != null && m.involvesTeam(resolvedTeamName))
                    || m.getVenue().toLowerCase().contains(q)
                    || m.getCity().toLowerCase().contains(q)
                    || m.getPlayerOfMatch().toLowerCase().contains(q)) {
                list.add(m);
            }
        }
        return list;
    }

    public List<Match> searchMatches(int season, String teamQuery) {
        String resolvedTeamName = (teamQuery == null || teamQuery.isBlank()) ? null : resolveShortCodeIfExact(teamQuery);
        List<Match> list = new ArrayList<>();
        for (Match m : matchesById.values()) {
            boolean teamMatch = (teamQuery == null || teamQuery.isBlank())
                    || m.involvesTeam(teamQuery)
                    || (resolvedTeamName != null && m.involvesTeam(resolvedTeamName));
            if (m.getSeason() == season && teamMatch) {
                list.add(m);
            }
        }
        return list;
    }

    private String resolveShortCodeIfExact(String query) {
        String trimmed = query.trim();
        for (Team t : teamsByKey.values()) {
            if (t.getShortCode().equalsIgnoreCase(trimmed)) {
                return t.getName();
            }
        }
        return null;
    }

    public List<Match> getMatchesBySeason(int season) {
        return searchMatches(season, "");
    }

    public List<Match> getAllMatches() {
        return Collections.unmodifiableList(new ArrayList<>(matchesById.values()));
    }

    public int getNextAvailableMatchId() {
        int max = 0;
        for (Integer id : matchesById.keySet()) {
            if (id > max) max = id;
        }
        return max + 1;
    }

    public List<Integer> getAvailableSeasons() {
        Set<Integer> seasons = new TreeSet<>();
        for (Match m : matchesById.values()) {
            seasons.add(m.getSeason());
        }
        return new ArrayList<>(seasons);
    }

    public List<Delivery> getDeliveriesForMatch(int matchId) {
        return deliveriesByMatchId.getOrDefault(matchId, Collections.emptyList());
    }

    public List<InningsScorecard> getMatchScorecards(int matchId) throws RecordNotFoundException {
        searchMatches(matchId); // verify match exists
        List<Delivery> deliveries = getDeliveriesForMatch(matchId);
        if (deliveries.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Integer, List<Delivery>> byInning = new TreeMap<>();
        for (Delivery d : deliveries) {
            byInning.computeIfAbsent(d.getInning(), k -> new ArrayList<>()).add(d);
        }
        List<InningsScorecard> cards = new ArrayList<>();
        for (Map.Entry<Integer, List<Delivery>> entry : byInning.entrySet()) {
            InningsScorecard card = InningsScorecard.buildFromDeliveries(entry.getKey(), entry.getValue());
            if (card != null) {
                cards.add(card);
            }
        }
        return cards;
    }

    public List<Umpire> getAllUmpires() {
        return Collections.unmodifiableList(new ArrayList<>(umpiresByKey.values()));
    }

    public long getTotalDeliveriesCount() {
        return totalDeliveriesCount;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
