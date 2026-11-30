package com.example.Valorant_Team_picker.tournament;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TournamentSimulatorTest {
    private static final String STRONG_TAG = "A1";

    @Test
    void strongestTeamWinsEverySeriesAndTheTitle() {
        TournamentSimulator simulator = new TournamentSimulator(higherScoreWins());

        TournamentResult result = simulator.run(buildGroups());

        assertThat(result.series()).hasSize(34);
        assertThat(result.placementsByTag()).hasSize(16);
        assertThat(result.placementsByTag().get(STRONG_TAG)).isEqualTo(Placement.CHAMPION);

        List<Stage> strongTeamStages = new ArrayList<>();
        for (SeriesResult series : result.series()) {
            if (series.involves(STRONG_TAG)) {
                assertThat(series.wonBy(STRONG_TAG)).isTrue();
                strongTeamStages.add(series.stage());
            }
        }
        assertThat(strongTeamStages).containsExactly(Stage.GROUP_OPENING, Stage.GROUP_WINNERS,
                Stage.UPPER_QUARTERFINAL, Stage.UPPER_SEMIFINAL, Stage.UPPER_FINAL, Stage.GRAND_FINAL);
    }

    @Test
    void placementsAreSharedOutAsInTheRealBracket() {
        TournamentSimulator simulator = new TournamentSimulator(higherScoreWins());

        TournamentResult result = simulator.run(buildGroups());

        Map<Placement, Integer> counts = new EnumMap<>(Placement.class);
        for (Placement placement : result.placementsByTag().values()) {
            counts.merge(placement, 1, Integer::sum);
        }
        assertThat(counts).containsEntry(Placement.CHAMPION, 1)
                .containsEntry(Placement.RUNNER_UP, 1)
                .containsEntry(Placement.THIRD, 1)
                .containsEntry(Placement.FOURTH, 1)
                .containsEntry(Placement.FIFTH_TO_SIXTH, 2)
                .containsEntry(Placement.SEVENTH_TO_EIGHTH, 2)
                .containsEntry(Placement.NINTH_TO_TWELFTH, 4)
                .containsEntry(Placement.THIRTEENTH_TO_SIXTEENTH, 4);
    }

    private SeriesResolver higherScoreWins() {
        return (first, second, format) -> first.score() > second.score() ? first : second;
    }

    private Map<String, List<Contender>> buildGroups() {
        Map<String, List<Contender>> groups = new LinkedHashMap<>();
        String[] groupNames = {"A", "B", "C", "D"};
        for (int groupIndex = 0; groupIndex < groupNames.length; groupIndex++) {
            List<Contender> seeded = new ArrayList<>();
            for (int seed = 1; seed <= 4; seed++) {
                String tag = groupNames[groupIndex] + seed;
                double score = tag.equals(STRONG_TAG) ? 100 : groupIndex * 10 + seed;
                seeded.add(new Contender(tag, tag, score));
            }
            groups.put(groupNames[groupIndex], seeded);
        }
        return groups;
    }
}
