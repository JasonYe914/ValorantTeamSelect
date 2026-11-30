package com.example.Valorant_Team_picker.tournament;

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
