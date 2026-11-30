package com.example.Valorant_Team_picker.team;

import java.util.List;

public record TeamScore(double score, List<PlayerRating> players, List<String> missingPlayers) {
}
