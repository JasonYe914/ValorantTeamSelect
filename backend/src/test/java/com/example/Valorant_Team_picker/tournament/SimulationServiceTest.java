package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.team.TeamScorer.TeamScore;
import com.example.Valorant_Team_picker.team.TeamService;
import com.example.Valorant_Team_picker.tournament.SimulationReport.PlayedSeries;
import com.example.Valorant_Team_picker.tournament.SimulationReport.SampleRun;
import com.example.Valorant_Team_picker.tournament.SimulationReport.TeamOdds;
import com.example.Valorant_Team_picker.tournament.SimulationService.SimulationRequest;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Milestone;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Placement;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Stage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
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

    @Test
    void teamOddsCoverAllSixteenTeams() {
        SimulationReport report = simulateReplacingMibr(55);

        List<TeamOdds> odds = report.focus().teamOdds();
        assertThat(odds).hasSize(16);
        assertThat(totalProbability(odds, Milestone.CHAMPION)).isCloseTo(1, within(1e-9));
        assertThat(totalProbability(odds, Milestone.GRAND_FINAL)).isCloseTo(2, within(1e-9));
        assertThat(totalProbability(odds, Milestone.PLAYOFFS)).isCloseTo(8, within(1e-9));
        assertThat(odds).extracting(team -> team.milestoneProbabilities().get(Milestone.CHAMPION))
                .isSortedAccordingTo(Comparator.reverseOrder());
        TeamOdds userOdds = odds.stream().filter(team -> team.tag().equals("YOU")).findFirst().orElseThrow();
        assertThat(userOdds.milestoneProbabilities())
                .isEqualTo(report.slots().get(0).milestoneProbabilities());
        assertThat(userOdds.stageProbabilities()).containsOnlyKeys(Stage.values());
        assertThat(userOdds.stageProbabilities().get(Stage.GROUP_OPENING)).isEqualTo(1);
    }

    @Test
    void sampleRunsAreWholeTournamentsAndRepeatForTheSameSeed() {
        SimulationReport report = simulateReplacingMibr(55);

        SampleRun mostCommon = report.focus().sampleRuns().mostCommon();
        SampleRun winning = report.focus().sampleRuns().winning();
        SampleRun random = report.focus().sampleRuns().random();
        assertThat(List.of(mostCommon, winning, random))
                .allSatisfy(run -> assertThat(run.series()).hasSize(34));
        PlayedSeries grandFinal = winning.series().get(33);
        assertThat(grandFinal.stage()).isEqualTo(Stage.GRAND_FINAL);
        assertThat(grandFinal.winnerTag()).isEqualTo("YOU");
        assertThat(winning.placement()).isEqualTo(Placement.CHAMPION);
        assertThat(simulateReplacingMibr(55).focus().sampleRuns()).isEqualTo(report.focus().sampleRuns());
    }

    @Test
    void hopelessTeamHasNoWinningRun() {
        assertThat(simulateReplacingMibr(-1000).focus().sampleRuns().winning()).isNull();
    }

    @Test
    void dominantTeamMostCommonlyWinsTheTitle() {
        SampleRun mostCommon = simulateReplacingMibr(1000).focus().sampleRuns().mostCommon();

        assertThat(mostCommon.placement()).isEqualTo(Placement.CHAMPION);
        assertThat(mostCommon.placementProbability()).isEqualTo(1);
    }

    private double totalProbability(List<TeamOdds> odds, Milestone milestone) {
        return odds.stream().mapToDouble(team -> team.milestoneProbabilities().get(milestone)).sum();
    }

    private SimulationReport simulateReplacingMibr(double userScore) {
        SimulationRequest request = new SimulationRequest(USER_PLAYERS, "MIBR", 1000, 42L);
        return simulate(teamServiceWithFixedScores(userScore), 1, request);
    }

    private SimulationReport simulateWithThreads(int threads, SimulationRequest request) {
        return simulate(teamServiceWithFixedScores(55), threads, request);
    }

    private SimulationReport simulate(TeamService teamService, int threads, SimulationRequest request) {
        SimulationService service = new SimulationService(
                teamService, new ChampionsData(new ObjectMapper()), 25, 10000, threads);
        try {
            return service.simulate(request);
        } finally {
            service.shutDownSlotExecutor();
        }
    }

    private TeamService teamServiceWithFixedScores(double userScore) {
        TeamService teamService = mock(TeamService.class);
        when(teamService.scoreByNames(anyList())).thenReturn(new TeamScore(userScore, List.of(), List.of()));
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
