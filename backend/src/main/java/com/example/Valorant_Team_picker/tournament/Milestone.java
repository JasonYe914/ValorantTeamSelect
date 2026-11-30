package com.example.Valorant_Team_picker.tournament;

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
