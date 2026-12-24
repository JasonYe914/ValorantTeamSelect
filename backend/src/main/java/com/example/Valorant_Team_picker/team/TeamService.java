package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;
import com.example.Valorant_Team_picker.PlayerRepository;
import com.example.Valorant_Team_picker.team.TeamScorer.PlayerRating;
import com.example.Valorant_Team_picker.team.TeamScorer.Role;
import com.example.Valorant_Team_picker.team.TeamScorer.StatRanges;
import com.example.Valorant_Team_picker.team.TeamScorer.TeamScore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.random.RandomGenerator;

@Service
public class TeamService {
    static final int TEAM_SIZE = 5;
    private static final List<Role> ROLES_TO_COVER =
            List.of(Role.DUELIST, Role.INITIATOR, Role.CONTROLLER, Role.SENTINEL);

    private final PlayerRepository playerRepository;

    public TeamService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public TeamScore scoreByNames(List<String> playerNames) {
        List<Player> allPlayers = playerRepository.findAll();
        return scoreNames(playerNames, allPlayers);
    }

    public List<PlayerRating> rateAllPlayers() {
        List<Player> allPlayers = playerRepository.findAll();
        TeamScorer scorer = new TeamScorer(StatRanges.fromPlayers(allPlayers));
        List<PlayerRating> ratings = new ArrayList<>();
        for (Player player : allPlayers) {
            ratings.add(scorer.ratePlayer(player));
        }
        ratings.sort(Comparator.comparingDouble(PlayerRating::rating).reversed());
        return ratings;
    }

    public List<TeamScore> scoreRosters(List<List<String>> rosters) {
        List<Player> allPlayers = playerRepository.findAll();
        List<TeamScore> scores = new ArrayList<>();
        for (List<String> roster : rosters) {
            scores.add(scoreNames(roster, allPlayers));
        }
        return scores;
    }

    public TeamScore randomTeam(Long seed) {
        List<Player> allPlayers = playerRepository.findAll();
        SplittableRandom random = seed == null ? new SplittableRandom() : new SplittableRandom(seed);
        List<Player> team = pickRandomTeam(allPlayers, random);
        TeamScorer scorer = new TeamScorer(StatRanges.fromPlayers(allPlayers));
        return scorer.scoreTeam(team, List.of());
    }

    private TeamScore scoreNames(List<String> playerNames, List<Player> allPlayers) {
        Map<String, Player> playersByName = indexByLowerCaseName(allPlayers);
        List<Player> found = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String name : playerNames) {
            Player player = playersByName.get(name.toLowerCase(Locale.ROOT));
            if (player == null) {
                missing.add(name);
            } else {
                found.add(player);
            }
        }
        TeamScorer scorer = new TeamScorer(StatRanges.fromPlayers(allPlayers));
        return scorer.scoreTeam(found, missing);
    }

    private Map<String, Player> indexByLowerCaseName(List<Player> players) {
        Map<String, Player> index = new HashMap<>();
        for (Player player : players) {
            index.put(player.getName().toLowerCase(Locale.ROOT), player);
        }
        return index;
    }

    static List<Player> pickRandomTeam(List<Player> pool, RandomGenerator random) {
        if (pool.size() < TEAM_SIZE) {
            throw new IllegalArgumentException("Need at least " + TEAM_SIZE + " players, got " + pool.size());
        }
        List<Player> remaining = new ArrayList<>(pool);
        List<Player> team = new ArrayList<>();
        pickOnePerRole(remaining, team, random);
        fillRemainingSlots(remaining, team, random);
        return team;
    }

    private static void pickOnePerRole(List<Player> remaining, List<Player> team, RandomGenerator random) {
        for (Role role : ROLES_TO_COVER) {
            List<Player> candidates = playersWithRole(remaining, role);
            if (candidates.isEmpty()) {
                continue;
            }
            Player picked = candidates.get(random.nextInt(candidates.size()));
            remaining.remove(picked);
            team.add(picked);
        }
    }

    private static List<Player> playersWithRole(List<Player> players, Role role) {
        List<Player> matching = new ArrayList<>();
        for (Player player : players) {
            if (Role.ofAgent(player.getAgent()) == role) {
                matching.add(player);
            }
        }
        return matching;
    }

    private static void fillRemainingSlots(List<Player> remaining, List<Player> team, RandomGenerator random) {
        while (team.size() < TEAM_SIZE) {
            Player picked = remaining.remove(random.nextInt(remaining.size()));
            team.add(picked);
        }
    }
}
