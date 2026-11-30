package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.team.PlayerRating;

import java.util.List;

public record ChampionsTeamScore(String tag, String name, String region, String group, int seed,
                                 String actualPlacement, double score, List<PlayerRating> players,
                                 List<String> missingPlayers) {
}
