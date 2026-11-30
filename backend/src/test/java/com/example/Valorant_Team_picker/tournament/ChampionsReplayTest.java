package com.example.Valorant_Team_picker.tournament;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ChampionsReplayTest {
    private static final String[] REAL_RESULTS = {
            "PRX>XLG", "GX>SEN", "PRX>GX", "XLG>SEN", "GX>XLG",
            "MIBR>BLG", "FNC>RRQ", "FNC>MIBR", "RRQ>BLG", "MIBR>RRQ",
            "DRX>TL", "NRG>EDG", "NRG>DRX", "TL>EDG", "DRX>TL",
            "TH>G2", "T1>DRG", "TH>T1", "G2>DRG", "G2>T1",
            "PRX>G2", "FNC>DRX", "MIBR>TH", "NRG>GX", "DRX>G2", "TH>GX", "FNC>PRX",
            "NRG>MIBR", "PRX>TH", "DRX>MIBR", "NRG>FNC", "DRX>PRX", "FNC>DRX", "NRG>FNC"
    };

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
