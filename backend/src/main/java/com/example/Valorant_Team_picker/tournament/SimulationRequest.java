package com.example.Valorant_Team_picker.tournament;

import java.util.List;

public record SimulationRequest(List<String> playerNames, String replaceTeam, Integer runs, Long seed) {
}
