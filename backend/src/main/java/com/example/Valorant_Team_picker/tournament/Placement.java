package com.example.Valorant_Team_picker.tournament;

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
