package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.team.TeamScorer.TeamScore;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Milestone;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Placement;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Stage;

import java.util.List;
import java.util.Map;

public record SimulationReport(TeamScore userTeam, double mapRatingScale, int runsPerSlot, long seed,
                               List<HeadToHead> headToHead, List<SlotSummary> slots, FocusSlot focus) {

    public record HeadToHead(String tag, String name, double opponentScore, double mapWinProbability,
                             double bo3WinProbability, double bo5WinProbability) {
    }

    public record SlotSummary(String replacedTag, String replacedName, String group, int seed,
                              double expectedPlacement, Map<Milestone, Double> milestoneProbabilities) {
    }

    public record FocusSlot(String replacedTag, String replacedName, String group, List<MilestonePath> milestones,
                            List<TeamOdds> teamOdds, SampleRuns sampleRuns) {
    }

    public record TeamOdds(String tag, String name, String group, int seed, double score,
                           Map<Milestone, Double> milestoneProbabilities, Map<Stage, Double> stageProbabilities) {
    }

    public record SampleRuns(SampleRun mostCommon, SampleRun winning, SampleRun random) {
    }

    public record SampleRun(int runNumber, Placement placement, String placementLabel, double placementProbability,
                            List<PlayedSeries> series) {
    }

    public record PlayedSeries(Stage stage, String group, String winnerTag, String loserTag) {
    }

    public record MilestonePath(Milestone milestone, String label, double probability, double pathShare,
                                List<PathStep> path) {
    }

    public record PathStep(String stageLabel, Stage stage, String opponentTag, String opponentName,
                           double opponentScore, boolean won, double seriesWinProbability) {
    }
}
