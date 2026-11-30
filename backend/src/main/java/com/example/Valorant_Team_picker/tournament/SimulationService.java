package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.team.TeamScore;
import com.example.Valorant_Team_picker.team.TeamService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

@Service
public class SimulationService {
    static final String USER_TAG = "YOU";
    static final String USER_NAME = "Your team";
    private static final int TEAM_SIZE = 5;
    private static final int MIN_RUNS = 100;
    private static final int MAX_RUNS = 50000;

    private final TeamService teamService;
    private final ChampionsData championsData;
    private final double mapRatingScale;
    private final int defaultRuns;

    private record SlotRun(ChampionsTeam replaced, SlotAccumulator accumulator) {
    }

    public SimulationService(TeamService teamService,
                             ChampionsData championsData,
                             @Value("${tournament.map-rating-scale:25}") double mapRatingScale,
                             @Value("${tournament.default-runs:10000}") int defaultRuns) {
        this.teamService = teamService;
        this.championsData = championsData;
        this.mapRatingScale = mapRatingScale;
        this.defaultRuns = defaultRuns;
    }

    public List<ChampionsTeamScore> scoreChampionsTeams() {
        List<ChampionsTeam> teams = championsData.teams();
        List<List<String>> rosters = new ArrayList<>();
        for (ChampionsTeam team : teams) {
            rosters.add(team.players());
        }
        List<TeamScore> scores = teamService.scoreRosters(rosters);

        List<ChampionsTeamScore> championsScores = new ArrayList<>();
        for (int index = 0; index < teams.size(); index++) {
            championsScores.add(toChampionsTeamScore(teams.get(index), scores.get(index)));
        }
        championsScores.sort(Comparator.comparingDouble(ChampionsTeamScore::score).reversed());
        return championsScores;
    }

    public SimulationReport simulate(SimulationRequest request) {
        List<String> playerNames = validatedNames(request.playerNames());
        int runs = validatedRuns(request.runs());
        TeamScore userTeam = scoreUserTeam(playerNames);
        Contender user = new Contender(USER_TAG, USER_NAME, userTeam.score());
        MatchModel model = new MatchModel(mapRatingScale);
        Map<String, Contender> realContenders = realContendersByTag();
        List<HeadToHead> headToHead = buildHeadToHead(user, realContenders, model);
        List<ChampionsTeam> slotTeams = chooseSlots(request.replaceTeam());
        long seed = request.seed() != null ? request.seed() : System.nanoTime();

        List<SlotRun> slotRuns = simulateSlots(slotTeams, user, realContenders, model, runs, seed);
        slotRuns.sort(bestSlotFirst());
        List<SlotSummary> slots = new ArrayList<>();
        for (SlotRun slotRun : slotRuns) {
            slots.add(toSlotSummary(slotRun));
        }
        FocusSlot focus = buildFocusSlot(slotRuns.get(0), user, model, runs);
        return new SimulationReport(userTeam, mapRatingScale, runs, seed, headToHead, slots, focus);
    }

    private ChampionsTeamScore toChampionsTeamScore(ChampionsTeam team, TeamScore score) {
        return new ChampionsTeamScore(team.tag(), team.name(), team.region(), team.group(), team.seed(),
                team.actualPlacement(), score.score(), score.players(), score.missingPlayers());
    }

    private List<String> validatedNames(List<String> playerNames) {
        if (playerNames == null || playerNames.size() != TEAM_SIZE) {
            throw badRequest("playerNames must contain exactly " + TEAM_SIZE + " names");
        }
        Set<String> seen = new HashSet<>();
        for (String name : playerNames) {
            if (name == null || name.isBlank()) {
                throw badRequest("playerNames must not contain blank names");
            }
            if (!seen.add(name.toLowerCase(Locale.ROOT))) {
                throw badRequest("Duplicate player name: " + name);
            }
        }
        return playerNames;
    }

    private int validatedRuns(Integer requestedRuns) {
        int runs = requestedRuns != null ? requestedRuns : defaultRuns;
        if (runs < MIN_RUNS || runs > MAX_RUNS) {
            throw badRequest("runs must be between " + MIN_RUNS + " and " + MAX_RUNS);
        }
        return runs;
    }

    private TeamScore scoreUserTeam(List<String> playerNames) {
        TeamScore userTeam = teamService.scoreByNames(playerNames);
        if (!userTeam.missingPlayers().isEmpty()) {
            throw badRequest("Unknown players: " + String.join(", ", userTeam.missingPlayers()));
        }
        return userTeam;
    }

    private Map<String, Contender> realContendersByTag() {
        Map<String, Contender> contenders = new LinkedHashMap<>();
        for (ChampionsTeamScore team : scoreChampionsTeams()) {
            contenders.put(team.tag(), new Contender(team.tag(), team.name(), team.score()));
        }
        return contenders;
    }

    private List<HeadToHead> buildHeadToHead(Contender user, Map<String, Contender> realContenders,
                                             MatchModel model) {
        List<HeadToHead> rows = new ArrayList<>();
        for (Contender opponent : realContenders.values()) {
            double mapProbability = model.mapWinProbability(user.score(), opponent.score());
            rows.add(new HeadToHead(opponent.tag(), opponent.name(), opponent.score(), mapProbability,
                    model.seriesWinProbability(mapProbability, SeriesFormat.BO3),
                    model.seriesWinProbability(mapProbability, SeriesFormat.BO5)));
        }
        rows.sort(Comparator.comparingDouble(HeadToHead::opponentScore).reversed());
        return rows;
    }

    private List<ChampionsTeam> chooseSlots(String replaceTeam) {
        if (replaceTeam == null || replaceTeam.isBlank()) {
            return championsData.teams();
        }
        Optional<ChampionsTeam> team = championsData.findByTag(replaceTeam);
        if (team.isEmpty()) {
            throw badRequest("Unknown team tag: " + replaceTeam);
        }
        return List.of(team.get());
    }

    private List<SlotRun> simulateSlots(List<ChampionsTeam> slotTeams, Contender user,
                                        Map<String, Contender> realContenders, MatchModel model,
                                        int runs, long seed) {
        List<SlotRun> slotRuns = new ArrayList<>();
        for (int slotIndex = 0; slotIndex < slotTeams.size(); slotIndex++) {
            ChampionsTeam replaced = slotTeams.get(slotIndex);
            SplittableRandom random = new SplittableRandom(seed + slotIndex);
            Map<String, List<Contender>> groups = buildGroups(replaced.tag(), user, realContenders);
            SlotAccumulator accumulator = runTournaments(groups, model.randomResolver(random), runs);
            slotRuns.add(new SlotRun(replaced, accumulator));
        }
        return slotRuns;
    }

    private Map<String, List<Contender>> buildGroups(String replacedTag, Contender user,
                                                     Map<String, Contender> realContenders) {
        List<ChampionsTeam> teamsInSeedOrder = new ArrayList<>(championsData.teams());
        teamsInSeedOrder.sort(Comparator.comparing(ChampionsTeam::group).thenComparingInt(ChampionsTeam::seed));
        Map<String, List<Contender>> groups = new TreeMap<>();
        for (ChampionsTeam team : teamsInSeedOrder) {
            Contender contender = team.tag().equals(replacedTag) ? user : realContenders.get(team.tag());
            groups.computeIfAbsent(team.group(), group -> new ArrayList<>()).add(contender);
        }
        return groups;
    }

    private SlotAccumulator runTournaments(Map<String, List<Contender>> groups, SeriesResolver resolver, int runs) {
        TournamentSimulator simulator = new TournamentSimulator(resolver);
        SlotAccumulator accumulator = new SlotAccumulator(USER_TAG);
        for (int run = 0; run < runs; run++) {
            accumulator.record(simulator.run(groups));
        }
        return accumulator;
    }

    private Comparator<SlotRun> bestSlotFirst() {
        Comparator<SlotRun> byExpectedPlacement =
                Comparator.comparingDouble(slotRun -> slotRun.accumulator().expectedPlacement());
        Comparator<SlotRun> byChampionProbability =
                Comparator.comparingDouble(slotRun -> -slotRun.accumulator().probability(Milestone.CHAMPION));
        return byExpectedPlacement.thenComparing(byChampionProbability);
    }

    private SlotSummary toSlotSummary(SlotRun slotRun) {
        Map<Milestone, Double> probabilities = new EnumMap<>(Milestone.class);
        for (Milestone milestone : Milestone.values()) {
            probabilities.put(milestone, slotRun.accumulator().probability(milestone));
        }
        ChampionsTeam replaced = slotRun.replaced();
        return new SlotSummary(replaced.tag(), replaced.name(), replaced.group(), replaced.seed(),
                slotRun.accumulator().expectedPlacement(), probabilities);
    }

    private FocusSlot buildFocusSlot(SlotRun focusRun, Contender user, MatchModel model, int runs) {
        List<MilestonePath> milestones = new ArrayList<>();
        for (Milestone milestone : Milestone.values()) {
            milestones.add(buildMilestonePath(milestone, focusRun.accumulator(), user, model, runs));
        }
        ChampionsTeam replaced = focusRun.replaced();
        return new FocusSlot(replaced.tag(), replaced.name(), replaced.group(), milestones);
    }

    private MilestonePath buildMilestonePath(Milestone milestone, SlotAccumulator accumulator,
                                             Contender user, MatchModel model, int runs) {
        int reached = accumulator.reachedCount(milestone);
        Optional<Map.Entry<List<SeriesResult>, Integer>> commonPath = accumulator.mostCommonPath(milestone);
        if (reached == 0 || commonPath.isEmpty()) {
            return new MilestonePath(milestone, milestone.label(), 0, 0, List.of());
        }
        double probability = (double) reached / runs;
        double pathShare = (double) commonPath.get().getValue() / reached;
        List<PathStep> steps = toPathSteps(commonPath.get().getKey(), user, model);
        return new MilestonePath(milestone, milestone.label(), probability, pathShare, steps);
    }

    private List<PathStep> toPathSteps(List<SeriesResult> path, Contender user, MatchModel model) {
        List<PathStep> steps = new ArrayList<>();
        for (SeriesResult series : path) {
            Contender opponent = series.opponentOf(USER_TAG);
            double mapProbability = model.mapWinProbability(user.score(), opponent.score());
            double seriesProbability = model.seriesWinProbability(mapProbability, series.stage().format());
            steps.add(new PathStep(series.stageLabel(), series.stage(), opponent.tag(), opponent.name(),
                    opponent.score(), series.wonBy(USER_TAG), seriesProbability));
        }
        return steps;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
