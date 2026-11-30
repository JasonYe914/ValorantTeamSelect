package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.GslGroup.GroupOutcome;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DoubleEliminationBracket {

    private DoubleEliminationBracket() {
    }

    public static Map<String, Placement> play(Map<String, GroupOutcome> outcomes, SeriesResolver resolver,
                                              List<SeriesResult> log) {
        Map<String, Placement> placements = new HashMap<>();
        GroupOutcome groupA = outcomes.get("A");
        GroupOutcome groupB = outcomes.get("B");
        GroupOutcome groupC = outcomes.get("C");
        GroupOutcome groupD = outcomes.get("D");

        SeriesResult upperQuarter1 = playAndLog(Stage.UPPER_QUARTERFINAL,
                groupA.first(), groupD.second(), resolver, log);
        SeriesResult upperQuarter2 = playAndLog(Stage.UPPER_QUARTERFINAL,
                groupB.first(), groupC.second(), resolver, log);
        SeriesResult upperQuarter3 = playAndLog(Stage.UPPER_QUARTERFINAL,
                groupD.first(), groupB.second(), resolver, log);
        SeriesResult upperQuarter4 = playAndLog(Stage.UPPER_QUARTERFINAL,
                groupC.first(), groupA.second(), resolver, log);

        SeriesResult lowerRound1Top = playAndLog(Stage.LOWER_ROUND_1,
                upperQuarter1.loser(), upperQuarter2.loser(), resolver, log);
        SeriesResult lowerRound1Bottom = playAndLog(Stage.LOWER_ROUND_1,
                upperQuarter3.loser(), upperQuarter4.loser(), resolver, log);
        place(placements, lowerRound1Top.loser(), Placement.SEVENTH_TO_EIGHTH);
        place(placements, lowerRound1Bottom.loser(), Placement.SEVENTH_TO_EIGHTH);

        SeriesResult upperSemi1 = playAndLog(Stage.UPPER_SEMIFINAL,
                upperQuarter1.winner(), upperQuarter2.winner(), resolver, log);
        SeriesResult upperSemi2 = playAndLog(Stage.UPPER_SEMIFINAL,
                upperQuarter3.winner(), upperQuarter4.winner(), resolver, log);

        SeriesResult lowerRound2Top = playAndLog(Stage.LOWER_ROUND_2,
                upperSemi1.loser(), lowerRound1Bottom.winner(), resolver, log);
        SeriesResult lowerRound2Bottom = playAndLog(Stage.LOWER_ROUND_2,
                upperSemi2.loser(), lowerRound1Top.winner(), resolver, log);
        place(placements, lowerRound2Top.loser(), Placement.FIFTH_TO_SIXTH);
        place(placements, lowerRound2Bottom.loser(), Placement.FIFTH_TO_SIXTH);

        SeriesResult upperFinal = playAndLog(Stage.UPPER_FINAL,
                upperSemi1.winner(), upperSemi2.winner(), resolver, log);
        SeriesResult lowerRound3 = playAndLog(Stage.LOWER_ROUND_3,
                lowerRound2Top.winner(), lowerRound2Bottom.winner(), resolver, log);
        place(placements, lowerRound3.loser(), Placement.FOURTH);

        SeriesResult lowerFinal = playAndLog(Stage.LOWER_FINAL,
                upperFinal.loser(), lowerRound3.winner(), resolver, log);
        place(placements, lowerFinal.loser(), Placement.THIRD);

        SeriesResult grandFinal = playAndLog(Stage.GRAND_FINAL,
                upperFinal.winner(), lowerFinal.winner(), resolver, log);
        place(placements, grandFinal.winner(), Placement.CHAMPION);
        place(placements, grandFinal.loser(), Placement.RUNNER_UP);
        return placements;
    }

    private static SeriesResult playAndLog(Stage stage, Contender first, Contender second,
                                           SeriesResolver resolver, List<SeriesResult> log) {
        SeriesResult result = SeriesResult.play(stage, null, first, second, resolver);
        log.add(result);
        return result;
    }

    private static void place(Map<String, Placement> placements, Contender contender, Placement placement) {
        placements.put(contender.tag(), placement);
    }
}
