package com.example.Valorant_Team_picker.tournament;

public record PathStep(String stageLabel, Stage stage, String opponentTag, String opponentName,
                       double opponentScore, boolean won, double seriesWinProbability) {
}
