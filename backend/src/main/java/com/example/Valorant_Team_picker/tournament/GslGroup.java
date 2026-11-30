package com.example.Valorant_Team_picker.tournament;

import java.util.List;

public final class GslGroup {

    public record GroupOutcome(Contender first, Contender second, Contender third, Contender fourth) {
    }

    private GslGroup() {
    }

    public static GroupOutcome play(String group, List<Contender> seeded, SeriesResolver resolver,
                                    List<SeriesResult> log) {
        SeriesResult opening1 = playAndLog(Stage.GROUP_OPENING, group, seeded.get(0), seeded.get(3), resolver, log);
        SeriesResult opening2 = playAndLog(Stage.GROUP_OPENING, group, seeded.get(1), seeded.get(2), resolver, log);
        SeriesResult winners = playAndLog(Stage.GROUP_WINNERS, group,
                opening1.winner(), opening2.winner(), resolver, log);
        SeriesResult elimination = playAndLog(Stage.GROUP_ELIMINATION, group,
                opening1.loser(), opening2.loser(), resolver, log);
        SeriesResult decider = playAndLog(Stage.GROUP_DECIDER, group,
                winners.loser(), elimination.winner(), resolver, log);
        return new GroupOutcome(winners.winner(), decider.winner(), decider.loser(), elimination.loser());
    }

    private static SeriesResult playAndLog(Stage stage, String group, Contender first, Contender second,
                                           SeriesResolver resolver, List<SeriesResult> log) {
        SeriesResult result = SeriesResult.play(stage, group, first, second, resolver);
        log.add(result);
        return result;
    }
}
