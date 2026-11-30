package com.example.Valorant_Team_picker.tournament;

import java.util.List;
import java.util.Map;

public record TournamentResult(List<SeriesResult> series, Map<String, Placement> placementsByTag) {
}
