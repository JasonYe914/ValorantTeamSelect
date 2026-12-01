package com.example.Valorant_Team_picker.tournament;

import java.util.random.RandomGenerator;

public class MatchModel {
    private final double mapRatingScale;

    public MatchModel(double mapRatingScale) {
        if (mapRatingScale <= 0) {
            throw new IllegalArgumentException("mapRatingScale must be greater than 0");
        }
        this.mapRatingScale = mapRatingScale;
    }

    public double mapWinProbability(double teamScore, double opponentScore) {
        double scoreGap = (opponentScore - teamScore) / mapRatingScale;
        return 1 / (1 + Math.pow(10, scoreGap));
    }

    public double seriesWinProbability(double mapWinProbability, SeriesFormat format) {
        int mapsToWin = format.mapsToWin();
        double probability = 0;
        for (int mapsLost = 0; mapsLost < mapsToWin; mapsLost++) {
            double orderings = binomial(mapsToWin - 1 + mapsLost, mapsLost);
            probability += orderings
                    * Math.pow(mapWinProbability, mapsToWin)
                    * Math.pow(1 - mapWinProbability, mapsLost);
        }
        return probability;
    }

    public SeriesResolver randomResolver(RandomGenerator random) {
        return (first, second, format) -> {
            double mapWinProbability = mapWinProbability(first.score(), second.score());
            int mapsToWin = format.mapsToWin();
            int firstMaps = 0;
            int secondMaps = 0;
            while (firstMaps < mapsToWin && secondMaps < mapsToWin) {
                if (random.nextDouble() < mapWinProbability) {
                    firstMaps++;
                } else {
                    secondMaps++;
                }
            }
            return firstMaps == mapsToWin ? first : second;
        };
    }

    private double binomial(int n, int k) {
        double result = 1;
        for (int step = 1; step <= k; step++) {
            result = result * (n - k + step) / step;
        }
        return result;
    }

    public record Contender(String tag, String name, double score) {
    }

    public enum SeriesFormat {
        BO3(2),
        BO5(3);

        private final int mapsToWin;

        SeriesFormat(int mapsToWin) {
            this.mapsToWin = mapsToWin;
        }

        public int mapsToWin() {
            return mapsToWin;
        }
    }

    @FunctionalInterface
    public interface SeriesResolver {
        Contender winnerOf(Contender first, Contender second, SeriesFormat format);
    }
}
