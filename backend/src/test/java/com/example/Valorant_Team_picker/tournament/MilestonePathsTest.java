package com.example.Valorant_Team_picker.tournament;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MilestonePathsTest {
    private final Contender user = new Contender("YOU", "Your team", 50);
    private final Contender rival = new Contender("RIV", "Rival", 50);

    @Test
    void pathEndsAtTheFirstSeriesThatUnlockedTheMilestone() {
        List<SeriesResult> series = List.of(
                won(Stage.GROUP_OPENING),
                won(Stage.GROUP_WINNERS),
                lost(Stage.UPPER_QUARTERFINAL),
                won(Stage.LOWER_ROUND_1),
                won(Stage.LOWER_ROUND_2));

        assertThat(MilestonePaths.pathTo(Milestone.PLAYOFFS, series, "YOU")).isEqualTo(series.subList(0, 2));
        assertThat(MilestonePaths.pathTo(Milestone.TOP_4, series, "YOU")).isEqualTo(series);
        assertThat(MilestonePaths.pathTo(Milestone.GRAND_FINAL, series, "YOU")).isEmpty();
    }

    private SeriesResult won(Stage stage) {
        return new SeriesResult(stage, null, user, rival);
    }

    private SeriesResult lost(Stage stage) {
        return new SeriesResult(stage, null, rival, user);
    }
}
