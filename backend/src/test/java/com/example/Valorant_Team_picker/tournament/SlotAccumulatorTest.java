package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.MatchModel.Contender;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Milestone;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Placement;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.SeriesResult;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Stage;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.TournamentResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class SlotAccumulatorTest {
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

        assertThat(SlotAccumulator.pathTo(Milestone.PLAYOFFS, series, "YOU")).isEqualTo(series.subList(0, 2));
        assertThat(SlotAccumulator.pathTo(Milestone.TOP_4, series, "YOU")).isEqualTo(series);
        assertThat(SlotAccumulator.pathTo(Milestone.GRAND_FINAL, series, "YOU")).isEmpty();
    }

    @Test
    void mostCommonRunIsTheCommonestPathToTheCommonestPlacement() {
        SlotAccumulator accumulator = new SlotAccumulator("YOU");
        // The single most repeated path overall is the 9th-12th one, but 5th-6th is the commoner finish.
        record(accumulator, Placement.FIFTH_TO_SIXTH, lost(Stage.UPPER_QUARTERFINAL));
        record(accumulator, Placement.NINTH_TO_TWELFTH, lost(Stage.GROUP_DECIDER));
        record(accumulator, Placement.NINTH_TO_TWELFTH, lost(Stage.GROUP_DECIDER));
        record(accumulator, Placement.NINTH_TO_TWELFTH, lost(Stage.GROUP_DECIDER));
        record(accumulator, Placement.FIFTH_TO_SIXTH, lost(Stage.LOWER_ROUND_2));
        record(accumulator, Placement.FIFTH_TO_SIXTH, lost(Stage.LOWER_ROUND_2));
        record(accumulator, Placement.FIFTH_TO_SIXTH, lost(Stage.UPPER_SEMIFINAL));

        assertThat(accumulator.mostCommonRunNumber()).isEqualTo(5);
        assertThat(accumulator.placementProbability(Placement.FIFTH_TO_SIXTH)).isEqualTo(4.0 / 7);
        assertThat(accumulator.firstWinningRun()).isEmpty();
    }

    @Test
    void tiesGoToTheBetterFinishAndThenTheEarlierPath() {
        SlotAccumulator accumulator = new SlotAccumulator("YOU");
        record(accumulator, Placement.NINTH_TO_TWELFTH, lost(Stage.GROUP_DECIDER));
        record(accumulator, Placement.CHAMPION, won(Stage.GRAND_FINAL));
        record(accumulator, Placement.NINTH_TO_TWELFTH, lost(Stage.GROUP_DECIDER));
        record(accumulator, Placement.CHAMPION, won(Stage.LOWER_FINAL));

        assertThat(accumulator.mostCommonRunNumber()).isEqualTo(2);
        assertThat(accumulator.firstWinningRun()).hasValue(2);
    }

    private void record(SlotAccumulator accumulator, Placement placement, SeriesResult series) {
        accumulator.record(new TournamentResult(List.of(series), Map.of("YOU", placement)));
    }

    private SeriesResult won(Stage stage) {
        return new SeriesResult(stage, null, user, rival);
    }

    private SeriesResult lost(Stage stage) {
        return new SeriesResult(stage, null, rival, user);
    }
}
