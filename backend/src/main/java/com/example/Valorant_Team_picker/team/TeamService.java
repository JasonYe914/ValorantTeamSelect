package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;
import com.example.Valorant_Team_picker.PlayerRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;

@Service
public class TeamService {
    private final PlayerRepository playerRepository;

    public TeamService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public TeamScore scoreByNames(List<String> playerNames) {
        List<Player> allPlayers = playerRepository.findAll();
        return scoreNames(playerNames, allPlayers);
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
        List<Player> team = new RandomTeamGenerator().generate(allPlayers, random);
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
}
