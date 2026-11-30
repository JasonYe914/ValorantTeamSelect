package com.example.Valorant_Team_picker.tournament;

import java.util.List;

final class MilestonePaths {

    private MilestonePaths() {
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
