package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Milestone;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Placement;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.SeriesResult;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.TournamentResult;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class SlotAccumulator {
    private final String userTag;
    private final Map<Milestone, Integer> reachedCounts = new EnumMap<>(Milestone.class);
    private final Map<Milestone, Map<List<SeriesResult>, Integer>> pathCounts = new EnumMap<>(Milestone.class);
    private int runs;
    private double rankSum;

    SlotAccumulator(String userTag) {
        this.userTag = userTag;
        for (Milestone milestone : Milestone.values()) {
            reachedCounts.put(milestone, 0);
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
                recordReached(milestone, userSeries);
            }
        }
    }

    double probability(Milestone milestone) {
        return (double) reachedCount(milestone) / runs;
    }

    double expectedPlacement() {
        return rankSum / runs;
    }

    int reachedCount(Milestone milestone) {
        return reachedCounts.get(milestone);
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

    private void recordReached(Milestone milestone, List<SeriesResult> userSeries) {
        reachedCounts.merge(milestone, 1, Integer::sum);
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
}
