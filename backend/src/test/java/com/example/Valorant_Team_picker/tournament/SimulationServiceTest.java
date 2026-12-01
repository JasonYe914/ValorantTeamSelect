package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.team.TeamScorer.TeamScore;
import com.example.Valorant_Team_picker.team.TeamService;
import com.example.Valorant_Team_picker.tournament.SimulationService.SimulationRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SimulationServiceTest {
    private static final List<String> USER_PLAYERS = List.of("p1", "p2", "p3", "p4", "p5");
    private static final double[] CHAMPIONS_TEAM_SCORES =
            {63.4, 52.1, 55.0, 47.3, 49.8, 51.2, 60.5, 58.0, 54.4, 61.9, 46.0, 59.1, 57.2, 48.5, 53.3, 56.6};

    @Test
    void parallelSlotsGiveTheSameReportAsSequentialForTheSameSeed() {
        SimulationRequest request = new SimulationRequest(USER_PLAYERS, null, 1000, 42L);

        SimulationReport sequential = simulateWithThreads(1, request);
        SimulationReport parallel = simulateWithThreads(4, request);

        assertThat(sequential.slots()).hasSize(16);
        assertThat(parallel).isEqualTo(sequential);
    }

    private SimulationReport simulateWithThreads(int threads, SimulationRequest request) {
        SimulationService service = new SimulationService(
                teamServiceWithFixedScores(), new ChampionsData(new ObjectMapper()), 25, 10000, threads);
        try {
            return service.simulate(request);
        } finally {
            service.shutDownSlotExecutor();
        }
    }

    private TeamService teamServiceWithFixedScores() {
        TeamService teamService = mock(TeamService.class);
        when(teamService.scoreByNames(anyList())).thenReturn(new TeamScore(55, List.of(), List.of()));
        when(teamService.scoreRosters(anyList())).thenReturn(championsTeamScores());
        return teamService;
    }

    private List<TeamScore> championsTeamScores() {
        List<TeamScore> scores = new ArrayList<>();
        for (double score : CHAMPIONS_TEAM_SCORES) {
            scores.add(new TeamScore(score, List.of(), List.of()));
        }
        return scores;
    }
}
