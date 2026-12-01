package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.MatchModel.Contender;
import com.example.Valorant_Team_picker.tournament.MatchModel.SeriesFormat;
import com.example.Valorant_Team_picker.tournament.MatchModel.SeriesResolver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static com.example.Valorant_Team_picker.tournament.MatchModel.SeriesFormat.BO3;
import static com.example.Valorant_Team_picker.tournament.MatchModel.SeriesFormat.BO5;

public class TournamentSimulator {
    private static final Set<String> GROUP_KEYS = Set.of("A", "B", "C", "D");

    private final SeriesResolver resolver;

    public TournamentSimulator(SeriesResolver resolver) {
        this.resolver = resolver;
    }

    public TournamentResult run(Map<String, List<Contender>> groupsInSeedOrder) {
        if (!GROUP_KEYS.equals(groupsInSeedOrder.keySet())) {
            throw new IllegalArgumentException("Groups must be exactly A, B, C and D");
        }
        List<SeriesResult> log = new ArrayList<>();
        Map<String, Placement> placements = new HashMap<>();
        Map<String, GroupOutcome> outcomes = new LinkedHashMap<>();
        for (Map.Entry<String, List<Contender>> group : new TreeMap<>(groupsInSeedOrder).entrySet()) {
            GroupOutcome outcome = playGroup(group.getKey(), group.getValue(), log);
            outcomes.put(group.getKey(), outcome);
            placements.put(outcome.third().tag(), Placement.NINTH_TO_TWELFTH);
            placements.put(outcome.fourth().tag(), Placement.THIRTEENTH_TO_SIXTEENTH);
        }
        placements.putAll(playPlayoffs(outcomes, log));
        return new TournamentResult(log, placements);
    }

    private GroupOutcome playGroup(String group, List<Contender> seeded, List<SeriesResult> log) {
        SeriesResult opening1 = playAndLog(Stage.GROUP_OPENING, group, seeded.get(0), seeded.get(3), log);
        SeriesResult opening2 = playAndLog(Stage.GROUP_OPENING, group, seeded.get(1), seeded.get(2), log);
        SeriesResult winners = playAndLog(Stage.GROUP_WINNERS, group,
                opening1.winner(), opening2.winner(), log);
        SeriesResult elimination = playAndLog(Stage.GROUP_ELIMINATION, group,
                opening1.loser(), opening2.loser(), log);
        SeriesResult decider = playAndLog(Stage.GROUP_DECIDER, group,
                winners.loser(), elimination.winner(), log);
        return new GroupOutcome(winners.winner(), decider.winner(), decider.loser(), elimination.loser());
    }

    private Map<String, Placement> playPlayoffs(Map<String, GroupOutcome> outcomes, List<SeriesResult> log) {
        Map<String, Placement> placements = new HashMap<>();
        GroupOutcome groupA = outcomes.get("A");
        GroupOutcome groupB = outcomes.get("B");
        GroupOutcome groupC = outcomes.get("C");
        GroupOutcome groupD = outcomes.get("D");

        SeriesResult upperQuarter1 = playPlayoffSeries(Stage.UPPER_QUARTERFINAL,
                groupA.first(), groupD.second(), log);
        SeriesResult upperQuarter2 = playPlayoffSeries(Stage.UPPER_QUARTERFINAL,
                groupB.first(), groupC.second(), log);
        SeriesResult upperQuarter3 = playPlayoffSeries(Stage.UPPER_QUARTERFINAL,
                groupD.first(), groupB.second(), log);
        SeriesResult upperQuarter4 = playPlayoffSeries(Stage.UPPER_QUARTERFINAL,
                groupC.first(), groupA.second(), log);

        SeriesResult lowerRound1Top = playPlayoffSeries(Stage.LOWER_ROUND_1,
                upperQuarter1.loser(), upperQuarter2.loser(), log);
        SeriesResult lowerRound1Bottom = playPlayoffSeries(Stage.LOWER_ROUND_1,
                upperQuarter3.loser(), upperQuarter4.loser(), log);
        place(placements, lowerRound1Top.loser(), Placement.SEVENTH_TO_EIGHTH);
        place(placements, lowerRound1Bottom.loser(), Placement.SEVENTH_TO_EIGHTH);

        SeriesResult upperSemi1 = playPlayoffSeries(Stage.UPPER_SEMIFINAL,
                upperQuarter1.winner(), upperQuarter2.winner(), log);
        SeriesResult upperSemi2 = playPlayoffSeries(Stage.UPPER_SEMIFINAL,
                upperQuarter3.winner(), upperQuarter4.winner(), log);

        SeriesResult lowerRound2Top = playPlayoffSeries(Stage.LOWER_ROUND_2,
                upperSemi1.loser(), lowerRound1Bottom.winner(), log);
        SeriesResult lowerRound2Bottom = playPlayoffSeries(Stage.LOWER_ROUND_2,
                upperSemi2.loser(), lowerRound1Top.winner(), log);
        place(placements, lowerRound2Top.loser(), Placement.FIFTH_TO_SIXTH);
        place(placements, lowerRound2Bottom.loser(), Placement.FIFTH_TO_SIXTH);

        SeriesResult upperFinal = playPlayoffSeries(Stage.UPPER_FINAL,
                upperSemi1.winner(), upperSemi2.winner(), log);
        SeriesResult lowerRound3 = playPlayoffSeries(Stage.LOWER_ROUND_3,
                lowerRound2Top.winner(), lowerRound2Bottom.winner(), log);
        place(placements, lowerRound3.loser(), Placement.FOURTH);

        SeriesResult lowerFinal = playPlayoffSeries(Stage.LOWER_FINAL,
                upperFinal.loser(), lowerRound3.winner(), log);
        place(placements, lowerFinal.loser(), Placement.THIRD);

        SeriesResult grandFinal = playPlayoffSeries(Stage.GRAND_FINAL,
                upperFinal.winner(), lowerFinal.winner(), log);
        place(placements, grandFinal.winner(), Placement.CHAMPION);
        place(placements, grandFinal.loser(), Placement.RUNNER_UP);
        return placements;
    }

    private SeriesResult playAndLog(Stage stage, String group, Contender first, Contender second,
                                    List<SeriesResult> log) {
        SeriesResult result = SeriesResult.play(stage, group, first, second, resolver);
        log.add(result);
        return result;
    }

    private SeriesResult playPlayoffSeries(Stage stage, Contender first, Contender second,
                                           List<SeriesResult> log) {
        return playAndLog(stage, null, first, second, log);
    }

    private static void place(Map<String, Placement> placements, Contender contender, Placement placement) {
        placements.put(contender.tag(), placement);
    }

    public record TournamentResult(List<SeriesResult> series, Map<String, Placement> placementsByTag) {
    }

    public record SeriesResult(Stage stage, String group, Contender winner, Contender loser) {

        static SeriesResult play(Stage stage, String group, Contender first, Contender second,
                                 SeriesResolver resolver) {
            Contender winner = resolver.winnerOf(first, second, stage.format());
            if (winner.equals(first)) {
                return new SeriesResult(stage, group, first, second);
            }
            if (winner.equals(second)) {
                return new SeriesResult(stage, group, second, first);
            }
            throw new IllegalStateException("Resolver returned a contender that is not in the series");
        }

        boolean involves(String tag) {
            return winner.tag().equals(tag) || loser.tag().equals(tag);
        }

        boolean wonBy(String tag) {
            return winner.tag().equals(tag);
        }

        Contender opponentOf(String tag) {
            if (winner.tag().equals(tag)) {
                return loser;
            }
            return winner;
        }

        String stageLabel() {
            if (group == null) {
                return stage.label();
            }
            return "Group " + group + " " + stage.label();
        }
    }

    private record GroupOutcome(Contender first, Contender second, Contender third, Contender fourth) {
    }

    public enum Stage {
        GROUP_OPENING("Opening", BO3, null),
        GROUP_WINNERS("Winners", BO3, Milestone.PLAYOFFS),
        GROUP_ELIMINATION("Elimination", BO3, null),
        GROUP_DECIDER("Decider", BO3, Milestone.PLAYOFFS),
        UPPER_QUARTERFINAL("Upper Quarterfinal", BO3, null),
        UPPER_SEMIFINAL("Upper Semifinal", BO3, Milestone.TOP_4),
        UPPER_FINAL("Upper Final", BO3, Milestone.GRAND_FINAL),
        LOWER_ROUND_1("Lower Round 1", BO3, null),
        LOWER_ROUND_2("Lower Round 2", BO3, Milestone.TOP_4),
        LOWER_ROUND_3("Lower Round 3", BO3, null),
        LOWER_FINAL("Lower Final", BO5, Milestone.GRAND_FINAL),
        GRAND_FINAL("Grand Final", BO5, Milestone.CHAMPION);

        private final String label;
        private final SeriesFormat format;
        private final Milestone unlockedByWin;

        Stage(String label, SeriesFormat format, Milestone unlockedByWin) {
            this.label = label;
            this.format = format;
            this.unlockedByWin = unlockedByWin;
        }

        public String label() {
            return label;
        }

        public SeriesFormat format() {
            return format;
        }

        public Milestone unlockedByWin() {
            return unlockedByWin;
        }
    }

    public enum Placement {
        CHAMPION(1, 1, "1st"),
        RUNNER_UP(2, 2, "2nd"),
        THIRD(3, 3, "3rd"),
        FOURTH(4, 4, "4th"),
        FIFTH_TO_SIXTH(5, 6, "5th-6th"),
        SEVENTH_TO_EIGHTH(7, 8, "7th-8th"),
        NINTH_TO_TWELFTH(9, 12, "9th-12th"),
        THIRTEENTH_TO_SIXTEENTH(13, 16, "13th-16th");

        private final int bestRank;
        private final int worstRank;
        private final String label;

        Placement(int bestRank, int worstRank, String label) {
            this.bestRank = bestRank;
            this.worstRank = worstRank;
            this.label = label;
        }

        public int bestRank() {
            return bestRank;
        }

        public int worstRank() {
            return worstRank;
        }

        public String label() {
            return label;
        }

        public double averageRank() {
            return (bestRank + worstRank) / 2.0;
        }
    }

    public enum Milestone {
        PLAYOFFS("Playoffs", 8),
        TOP_4("Semi-finals (top 4)", 4),
        GRAND_FINAL("Grand final", 2),
        CHAMPION("Champion", 1);

        private final String label;
        private final int worstQualifyingRank;

        Milestone(String label, int worstQualifyingRank) {
            this.label = label;
            this.worstQualifyingRank = worstQualifyingRank;
        }

        public String label() {
            return label;
        }

        public boolean isReachedBy(Placement placement) {
            return placement.worstRank() <= worstQualifyingRank;
        }
    }
}
