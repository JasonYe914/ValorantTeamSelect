package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.team.TeamScorer.PlayerRating;
import com.example.Valorant_Team_picker.team.TeamScorer.TeamScore;
import com.example.Valorant_Team_picker.team.TeamService;
import com.example.Valorant_Team_picker.tournament.ChampionsData.ChampionsTeam;
import com.example.Valorant_Team_picker.tournament.MatchModel.Contender;
import com.example.Valorant_Team_picker.tournament.MatchModel.SeriesFormat;
import com.example.Valorant_Team_picker.tournament.MatchModel.SeriesResolver;
import com.example.Valorant_Team_picker.tournament.SimulationReport.FocusSlot;
import com.example.Valorant_Team_picker.tournament.SimulationReport.HeadToHead;
import com.example.Valorant_Team_picker.tournament.SimulationReport.MilestonePath;
import com.example.Valorant_Team_picker.tournament.SimulationReport.PathStep;
import com.example.Valorant_Team_picker.tournament.SimulationReport.PlayedSeries;
import com.example.Valorant_Team_picker.tournament.SimulationReport.SampleRun;
import com.example.Valorant_Team_picker.tournament.SimulationReport.SampleRuns;
import com.example.Valorant_Team_picker.tournament.SimulationReport.SlotSummary;
import com.example.Valorant_Team_picker.tournament.SimulationReport.TeamOdds;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Milestone;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Placement;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.SeriesResult;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.Stage;
import com.example.Valorant_Team_picker.tournament.TournamentSimulator.TournamentResult;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;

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
    private final ExecutorService slotExecutor;

    public SimulationService(TeamService teamService,
                             ChampionsData championsData,
                             @Value("${tournament.map-rating-scale:25}") double mapRatingScale,
                             @Value("${tournament.default-runs:10000}") int defaultRuns,
                             @Value("${tournament.simulation-threads:0}") int simulationThreads) {
        this.teamService = teamService;
        this.championsData = championsData;
        this.mapRatingScale = mapRatingScale;
        this.defaultRuns = defaultRuns;
        int threadCount = threadCountOrDefault(simulationThreads);
        ThreadFactory slotThreads = Thread.ofPlatform().name("slot-simulation-", 0).daemon(true).factory();
        this.slotExecutor = Executors.newFixedThreadPool(threadCount, slotThreads);
    }

    @PreDestroy
    void shutDownSlotExecutor() {
        slotExecutor.shutdownNow();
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
        FocusSlot focus = buildFocusSlot(slotRuns.get(0), user, realContenders, model, runs);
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

    // Slots share no mutable state and each has its own seeded random, so running them in parallel
    // and collecting them in slot order gives exactly the sequential result for a given seed.
    private List<SlotRun> simulateSlots(List<ChampionsTeam> slotTeams, Contender user,
                                        Map<String, Contender> realContenders, MatchModel model,
                                        int runs, long seed) {
        List<Future<SlotRun>> pendingSlots = new ArrayList<>();
        for (int slotIndex = 0; slotIndex < slotTeams.size(); slotIndex++) {
            ChampionsTeam replaced = slotTeams.get(slotIndex);
            long slotSeed = seed + slotIndex;
            pendingSlots.add(slotExecutor.submit(
                    () -> simulateSlot(replaced, slotSeed, user, realContenders, model, runs)));
        }
        List<SlotRun> slotRuns = new ArrayList<>();
        for (Future<SlotRun> pendingSlot : pendingSlots) {
            slotRuns.add(awaitSlot(pendingSlot));
        }
        return slotRuns;
    }

    private SlotRun simulateSlot(ChampionsTeam replaced, long slotSeed, Contender user,
                                 Map<String, Contender> realContenders, MatchModel model, int runs) {
        SplittableRandom random = new SplittableRandom(slotSeed);
        Map<String, List<Contender>> groups = buildGroups(replaced.tag(), user, realContenders);
        SlotAccumulator accumulator = runTournaments(groups, model.randomResolver(random), runs);
        return new SlotRun(replaced, slotSeed, accumulator);
    }

    private SlotRun awaitSlot(Future<SlotRun> pendingSlot) {
        try {
            return pendingSlot.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while simulating slots", e);
        } catch (ExecutionException e) {
            if (e.getCause() instanceof RuntimeException failure) {
                throw failure;
            }
            throw new IllegalStateException("Slot simulation failed", e.getCause());
        }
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
        ChampionsTeam replaced = slotRun.replaced();
        return new SlotSummary(replaced.tag(), replaced.name(), replaced.group(), replaced.seed(),
                slotRun.accumulator().expectedPlacement(),
                milestoneProbabilities(slotRun.accumulator(), USER_TAG));
    }

    private Map<Milestone, Double> milestoneProbabilities(SlotAccumulator accumulator, String tag) {
        Map<Milestone, Double> probabilities = new EnumMap<>(Milestone.class);
        for (Milestone milestone : Milestone.values()) {
            probabilities.put(milestone, accumulator.probability(tag, milestone));
        }
        return probabilities;
    }

    private FocusSlot buildFocusSlot(SlotRun focusRun, Contender user, Map<String, Contender> realContenders,
                                     MatchModel model, int runs) {
        List<MilestonePath> milestones = new ArrayList<>();
        for (Milestone milestone : Milestone.values()) {
            milestones.add(buildMilestonePath(milestone, focusRun.accumulator(), user, model, runs));
        }
        ChampionsTeam replaced = focusRun.replaced();
        return new FocusSlot(replaced.tag(), replaced.name(), replaced.group(), milestones,
                buildTeamOdds(focusRun, user, realContenders),
                buildSampleRuns(focusRun, user, realContenders, model, runs));
    }

    private List<TeamOdds> buildTeamOdds(SlotRun focusRun, Contender user, Map<String, Contender> realContenders) {
        SlotAccumulator accumulator = focusRun.accumulator();
        List<TeamOdds> odds = new ArrayList<>();
        for (ChampionsTeam team : championsData.teams()) {
            boolean replaced = team.tag().equals(focusRun.replaced().tag());
            Contender contender = replaced ? user : realContenders.get(team.tag());
            Map<Stage, Double> stageProbabilities = new EnumMap<>(Stage.class);
            for (Stage stage : Stage.values()) {
                stageProbabilities.put(stage, accumulator.stageProbability(contender.tag(), stage));
            }
            odds.add(new TeamOdds(contender.tag(), contender.name(), team.group(), team.seed(), contender.score(),
                    milestoneProbabilities(accumulator, contender.tag()), stageProbabilities));
        }
        odds.sort(bestOddsFirst());
        return odds;
    }

    private Comparator<TeamOdds> bestOddsFirst() {
        Comparator<TeamOdds> worstFirst =
                Comparator.comparingDouble((TeamOdds odds) -> odds.milestoneProbabilities().get(Milestone.CHAMPION))
                        .thenComparingDouble(odds -> odds.milestoneProbabilities().get(Milestone.GRAND_FINAL))
                        .thenComparingDouble(odds -> odds.milestoneProbabilities().get(Milestone.TOP_4))
                        .thenComparingDouble(odds -> odds.milestoneProbabilities().get(Milestone.PLAYOFFS));
        return worstFirst.reversed();
    }

    // The accumulator only keeps run numbers, so the slot is played again from its seed to get those runs back.
    private SampleRuns buildSampleRuns(SlotRun focusRun, Contender user, Map<String, Contender> realContenders,
                                       MatchModel model, int runs) {
        SlotAccumulator accumulator = focusRun.accumulator();
        int mostCommonRun = accumulator.mostCommonRunNumber();
        OptionalInt winningRun = accumulator.firstWinningRun();
        // Split off a separate stream so that drawing this number leaves the simulated runs unchanged.
        int randomRun = new SplittableRandom(focusRun.slotSeed()).split().nextInt(runs) + 1;

        Set<Integer> wantedRuns = new HashSet<>(List.of(mostCommonRun, randomRun));
        winningRun.ifPresent(wantedRuns::add);
        Map<String, List<Contender>> groups = buildGroups(focusRun.replaced().tag(), user, realContenders);
        Map<Integer, TournamentResult> results = replayRuns(groups, focusRun.slotSeed(), model, wantedRuns);

        SampleRun winning = winningRun.isPresent()
                ? toSampleRun(winningRun.getAsInt(), results, accumulator)
                : null;
        return new SampleRuns(toSampleRun(mostCommonRun, results, accumulator), winning,
                toSampleRun(randomRun, results, accumulator));
    }

    private Map<Integer, TournamentResult> replayRuns(Map<String, List<Contender>> groups, long slotSeed,
                                                      MatchModel model, Set<Integer> wantedRuns) {
        TournamentSimulator simulator =
                new TournamentSimulator(model.randomResolver(new SplittableRandom(slotSeed)));
        Map<Integer, TournamentResult> results = new HashMap<>();
        for (int runNumber = 1; results.size() < wantedRuns.size(); runNumber++) {
            TournamentResult result = simulator.run(groups);
            if (wantedRuns.contains(runNumber)) {
                results.put(runNumber, result);
            }
        }
        return results;
    }

    private SampleRun toSampleRun(int runNumber, Map<Integer, TournamentResult> results,
                                  SlotAccumulator accumulator) {
        TournamentResult result = results.get(runNumber);
        Placement placement = result.placementsByTag().get(USER_TAG);
        List<PlayedSeries> playedSeries = new ArrayList<>();
        for (SeriesResult series : result.series()) {
            playedSeries.add(new PlayedSeries(series.stage(), series.group(),
                    series.winner().tag(), series.loser().tag()));
        }
        return new SampleRun(runNumber, placement, placement.label(),
                accumulator.placementProbability(placement), playedSeries);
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

    private static int threadCountOrDefault(int configuredThreads) {
        if (configuredThreads > 0) {
            return configuredThreads;
        }
        return Runtime.getRuntime().availableProcessors();
    }

    public record SimulationRequest(List<String> playerNames, String replaceTeam, Integer runs, Long seed) {
    }

    public record ChampionsTeamScore(String tag, String name, String region, String group, int seed,
                                     String actualPlacement, double score, List<PlayerRating> players,
                                     List<String> missingPlayers) {
    }

    private record SlotRun(ChampionsTeam replaced, long slotSeed, SlotAccumulator accumulator) {
    }
}
