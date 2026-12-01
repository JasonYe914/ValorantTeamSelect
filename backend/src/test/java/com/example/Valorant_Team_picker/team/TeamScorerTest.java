package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;
import com.example.Valorant_Team_picker.team.TeamScorer.Role;
import com.example.Valorant_Team_picker.team.TeamScorer.StatRanges;
import com.example.Valorant_Team_picker.team.TeamScorer.TeamScore;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class TeamScorerTest {
    private final Player low = player("low", "Jett", 100f, 0.60f, 0.50f, 100f, 0.20f);
    private final Player high = player("high", "Jett", 300f, 0.80f, 1.00f, 200f, 0.40f);
    private final Player mid = player("mid", "Jett", 200f, 0.70f, 0.75f, 150f, 0.30f);
    private final TeamScorer scorer =
            new TeamScorer(StatRanges.fromPlayers(List.of(low, high, mid)));

    @Test
    void ratesRangeEndpointsAndMidpoint() {
        assertThat(scorer.ratePlayer(high).rating()).isCloseTo(100, within(1e-4));
        assertThat(scorer.ratePlayer(low).rating()).isCloseTo(0, within(1e-4));
        assertThat(scorer.ratePlayer(mid).rating()).isCloseTo(50, within(1e-4));
    }

    @Test
    void midPlayerOnOmenAlsoRatesFifty() {
        Player midOmen = player("midOmen", "Omen", 200f, 0.70f, 0.75f, 150f, 0.30f);

        assertThat(scorer.ratePlayer(midOmen).rating()).isCloseTo(50, within(1e-4));
    }

    @Test
    void roleWeightsChangeTheRating() {
        Player jett = player("a", "Jett", 300f, 0.60f, 0.50f, 100f, 0.20f);
        Player sova = player("b", "Sova", 300f, 0.60f, 0.50f, 100f, 0.20f);

        assertThat(scorer.ratePlayer(jett).rating()).isCloseTo(33.333, within(1e-3));
        assertThat(scorer.ratePlayer(sova).rating()).isCloseTo(18.75, within(1e-4));
    }

    @Test
    void valuesAboveTheRangeAreClamped() {
        Player outlier = player("outlier", "Jett", 400f, 0.60f, 0.50f, 100f, 0.20f);

        assertThat(scorer.ratePlayer(outlier).rating()).isCloseTo(33.333, within(1e-3));
    }

    @Test
    void nullStatCountsAsZero() {
        Player noKast = player("noKast", "Jett", 300f, null, 0.50f, 100f, 0.20f);

        assertThat(scorer.ratePlayer(noKast).rating()).isCloseTo(33.333, within(1e-3));
    }

    @Test
    void teamScoreIsAverageAndKeepsMissingNames() {
        TeamScore score = scorer.scoreTeam(List.of(high, low), List.of("Ghost"));

        assertThat(score.score()).isCloseTo(50, within(1e-4));
        assertThat(score.missingPlayers()).containsExactly("Ghost");
    }

    @Test
    void emptyTeamScoresZero() {
        TeamScore score = scorer.scoreTeam(List.of(), List.of());

        assertThat(score.score()).isCloseTo(0, within(1e-4));
    }

    @Test
    void mapsAgentsToRolesIgnoringCase() {
        assertThat(Role.ofAgent("KAY/O")).isEqualTo(Role.INITIATOR);
        assertThat(Role.ofAgent("kayo")).isEqualTo(Role.INITIATOR);
        assertThat(Role.ofAgent("Skye")).isEqualTo(Role.INITIATOR);
        assertThat(Role.ofAgent("jett")).isEqualTo(Role.DUELIST);
        assertThat(Role.ofAgent("Veto")).isEqualTo(Role.SENTINEL);
        assertThat(Role.ofAgent("Clove")).isEqualTo(Role.CONTROLLER);
    }

    @Test
    void unknownOrMissingAgentIsUnknown() {
        assertThat(Role.ofAgent(null)).isEqualTo(Role.UNKNOWN);
        assertThat(Role.ofAgent("Nobody")).isEqualTo(Role.UNKNOWN);
    }

    private static Player player(String name, String agent, Float acs, Float kast, Float kpr, Float adr, Float hs) {
        Player player = new Player();
        player.setName(name);
        player.setAgent(agent);
        player.setAcs(acs);
        player.setKast(kast);
        player.setKpr(kpr);
        player.setAdr(adr);
        player.setHs(hs);
        return player;
    }
}
