package com.example.Valorant_Team_picker.tournament;

import static com.example.Valorant_Team_picker.tournament.SeriesFormat.BO3;
import static com.example.Valorant_Team_picker.tournament.SeriesFormat.BO5;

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
