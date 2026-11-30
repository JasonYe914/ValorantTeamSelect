package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;

import java.util.List;
import java.util.function.Function;

public record StatRange(double min, double max) {

    static StatRange of(List<Player> players, Function<Player, Float> stat) {
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (Player player : players) {
            Float value = stat.apply(player);
            if (value == null) {
                continue;
            }
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        if (min > max) {
            return new StatRange(0, 1);
        }
        return new StatRange(min, max);
    }

    double normalize(Float value) {
        if (value == null) {
            return 0;
        }
        if (max == min) {
            return 0.5;
        }
        double fraction = (value - min) / (max - min);
        return Math.max(0, Math.min(1, fraction));
    }
}
