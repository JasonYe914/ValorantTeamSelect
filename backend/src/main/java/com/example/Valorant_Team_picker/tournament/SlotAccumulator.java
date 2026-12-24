package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Milestone;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Placement;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.SeriesResult;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Stage;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.TournamentResult;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

final class SlotAccumulator {
    private final String userTag;
    private final Map<String, Map<Milestone, Integer>> reachedCountsByTag = new HashMap<>();
    private final Map<String, Map<Stage, Integer>> stageCountsByTag = new HashMap<>();
    private final Map<Placement, Integer> placementCounts = new EnumMap<>(Placement.class);
    // Linked so that paths are visited in the order they first happened, which settles ties.
    private final Map<Placement, Map<List<SeriesResult>, PathTally>> placementPaths = new EnumMap<>(Placement.class);
    private final Map<Milestone, Map<List<SeriesResult>, Integer>> pathCounts = new EnumMap<>(Milestone.class);
    private int runs;
    private double rankSum;
    private int firstWinningRun;

    SlotAccumulator(String userTag) {
        this.userTag = userTag;
        for (Milestone milestone : Milestone.values()) {
            pathCounts.put(milestone, new LinkedHashMap<>());
        }
    }

    void record(TournamentResult result) {
        Placement placement = result.placementsByTag().get(userTag);
        runs++;
        rankSum += placement.averageRank();
        List<SeriesResult> userSeries = seriesInvolvingUser(result);
        for (Milestone milestone : Milestone.values()) {
            if (milestone.isReachedBy(placement)) {
                recordPath(milestone, userSeries);
            }
        }
        recordTeams(result);
        recordPlacement(placement, userSeries);
    }

    double probability(Milestone milestone) {
        return probability(userTag, milestone);
    }

    double probability(String tag, Milestone milestone) {
        return (double) reachedCount(tag, milestone) / runs;
    }

    double stageProbability(String tag, Stage stage) {
        return (double) stageCountsByTag.getOrDefault(tag, Map.of()).getOrDefault(stage, 0) / runs;
    }

    double placementProbability(Placement placement) {
        return (double) placementCounts.getOrDefault(placement, 0) / runs;
    }

    double expectedPlacement() {
        return rankSum / runs;
    }

    int reachedCount(Milestone milestone) {
        return reachedCount(userTag, milestone);
    }

    // Whole tournaments almost never repeat, and counting only the user's paths would favour short group exits,
    // so take the most frequent finish first and then the most frequent path to it.
    int mostCommonRunNumber() {
        Placement commonPlacement = null;
        for (Placement placement : Placement.values()) {
            if (commonPlacement == null
                    || placementProbability(placement) > placementProbability(commonPlacement)) {
                commonPlacement = placement;
            }
        }
        PathTally commonPath = null;
        for (PathTally path : placementPaths.get(commonPlacement).values()) {
            if (commonPath == null || path.count() > commonPath.count()) {
                commonPath = path;
            }
        }
        return commonPath.firstRun();
    }

    OptionalInt firstWinningRun() {
        return firstWinningRun == 0 ? OptionalInt.empty() : OptionalInt.of(firstWinningRun);
    }

    Optional<Map.Entry<List<SeriesResult>, Integer>> mostCommonPath(Milestone milestone) {
        return pathCounts.get(milestone).entrySet().stream().max(Map.Entry.comparingByValue());
    }

    private List<SeriesResult> seriesInvolvingUser(TournamentResult result) {
        List<SeriesResult> userSeries = new ArrayList<>();
        for (SeriesResult series : result.series()) {
            if (series.involves(userTag)) {
                userSeries.add(series);
            }
        }
        return userSeries;
    }

    private int reachedCount(String tag, Milestone milestone) {
        return reachedCountsByTag.getOrDefault(tag, Map.of()).getOrDefault(milestone, 0);
    }

    private void recordTeams(TournamentResult result) {
        result.placementsByTag().forEach((tag, placement) -> {
            for (Milestone milestone : Milestone.values()) {
                if (milestone.isReachedBy(placement)) {
                    reachedCountsByTag.computeIfAbsent(tag, key -> new EnumMap<>(Milestone.class))
                            .merge(milestone, 1, Integer::sum);
                }
            }
        });
        for (SeriesResult series : result.series()) {
            countStage(series.winner().tag(), series.stage());
            countStage(series.loser().tag(), series.stage());
        }
    }

    private void countStage(String tag, Stage stage) {
        stageCountsByTag.computeIfAbsent(tag, key -> new EnumMap<>(Stage.class)).merge(stage, 1, Integer::sum);
    }

    private void recordPlacement(Placement placement, List<SeriesResult> userSeries) {
        placementCounts.merge(placement, 1, Integer::sum);
        placementPaths.computeIfAbsent(placement, key -> new LinkedHashMap<>())
                .merge(userSeries, new PathTally(1, runs),
                        (existing, added) -> new PathTally(existing.count() + 1, existing.firstRun()));
        if (placement == Placement.CHAMPION && firstWinningRun == 0) {
            firstWinningRun = runs;
        }
    }

    private void recordPath(Milestone milestone, List<SeriesResult> userSeries) {
        List<SeriesResult> path = pathTo(milestone, userSeries, userTag);
        pathCounts.get(milestone).merge(path, 1, Integer::sum);
    }

    static List<SeriesResult> pathTo(Milestone milestone, List<SeriesResult> teamSeries, String tag) {
        for (int index = 0; index < teamSeries.size(); index++) {
            SeriesResult series = teamSeries.get(index);
            if (series.wonBy(tag) && series.stage().unlockedByWin() == milestone) {
                return List.copyOf(teamSeries.subList(0, index + 1));
            }
        }
        return List.of();
    }

    private record PathTally(int count, int firstRun) {
    }
}
