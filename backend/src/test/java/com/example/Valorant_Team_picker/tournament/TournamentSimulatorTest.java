package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.ChampionsData.ChampionsTeam;
import com.example.Valorant_Team_picker.tournament.MatchModel.Contender;
import com.example.Valorant_Team_picker.tournament.MatchModel.SeriesResolver;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Placement;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.SeriesResult;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Stage;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.TournamentResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TournamentSimulatorTest {
    private static final String STRONG_TAG = "A1";

    private static final String[] REAL_RESULTS = {
            "PRX>XLG", "GX>SEN", "PRX>GX", "XLG>SEN", "GX>XLG",
            "MIBR>BLG", "FNC>RRQ", "FNC>MIBR", "RRQ>BLG", "MIBR>RRQ",
            "DRX>TL", "NRG>EDG", "NRG>DRX", "TL>EDG", "DRX>TL",
            "TH>G2", "T1>DRG", "TH>T1", "G2>DRG", "G2>T1",
            "PRX>G2", "FNC>DRX", "MIBR>TH", "NRG>GX", "DRX>G2", "TH>GX", "FNC>PRX",
            "NRG>MIBR", "PRX>TH", "DRX>MIBR", "NRG>FNC", "DRX>PRX", "FNC>DRX", "NRG>FNC"
    };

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

    @Test
    void replayingTheRealResultsReproducesTheRealPlacements() {
        ChampionsData data = new ChampionsData(new ObjectMapper());
        Map<String, List<Contender>> groups = groupsInSeedOrder(data);

        TournamentResult result = new TournamentSimulator(realResultsResolver()).run(groups);

        for (ChampionsTeam team : data.teams()) {
            Placement placement = result.placementsByTag().get(team.tag());
            assertThat(placement.label()).as(team.tag()).isEqualTo(team.actualPlacement());
        }
        assertThat(result.series()).hasSize(34);
        SeriesResult grandFinal = result.series().get(33);
        assertThat(grandFinal.stage()).isEqualTo(Stage.GRAND_FINAL);
        assertThat(grandFinal.winner().tag()).isEqualTo("NRG");
        assertThat(grandFinal.loser().tag()).isEqualTo("FNC");
    }

    @Test
    void seriesAreAlwaysPlayedInTheSameStageOrder() {
        TournamentResult result = new TournamentSimulator(higherScoreWins()).run(buildGroups());

        List<String> order = new ArrayList<>();
        for (SeriesResult series : result.series()) {
            order.add(series.stageLabel());
        }
        List<String> expected = new ArrayList<>();
        for (String group : List.of("A", "B", "C", "D")) {
            for (String stage : List.of("Opening", "Opening", "Winners", "Elimination", "Decider")) {
                expected.add("Group " + group + " " + stage);
            }
        }
        expected.addAll(List.of(
                "Upper Quarterfinal", "Upper Quarterfinal", "Upper Quarterfinal", "Upper Quarterfinal",
                "Lower Round 1", "Lower Round 1", "Upper Semifinal", "Upper Semifinal",
                "Lower Round 2", "Lower Round 2", "Upper Final", "Lower Round 3", "Lower Final", "Grand Final"));
        assertThat(order).isEqualTo(expected);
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

    private Map<String, List<Contender>> groupsInSeedOrder(ChampionsData data) {
        List<ChampionsTeam> teams = new ArrayList<>(data.teams());
        teams.sort((left, right) -> Integer.compare(left.seed(), right.seed()));
        Map<String, List<Contender>> groups = new LinkedHashMap<>();
        for (ChampionsTeam team : teams) {
            Contender contender = new Contender(team.tag(), team.name(), 0);
            groups.computeIfAbsent(team.group(), group -> new ArrayList<>()).add(contender);
        }
        return groups;
    }

    private SeriesResolver realResultsResolver() {
        Map<String, String> winnerByPair = new HashMap<>();
        for (String result : REAL_RESULTS) {
            String[] tags = result.split(">");
            winnerByPair.put(pairKey(tags[0], tags[1]), tags[0]);
        }
        return (first, second, format) -> {
            String winnerTag = winnerByPair.get(pairKey(first.tag(), second.tag()));
            if (winnerTag == null) {
                throw new AssertionError("Unexpected pairing");
            }
            return winnerTag.equals(first.tag()) ? first : second;
        };
    }

    private String pairKey(String tagOne, String tagTwo) {
        if (tagOne.compareTo(tagTwo) < 0) {
            return tagOne + "|" + tagTwo;
        }
        return tagTwo + "|" + tagOne;
    }
}
