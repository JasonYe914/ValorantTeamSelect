package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.MatchModel.Contender;
import com.example.Valorant_Team_picker.tournament.MatchModel.SeriesFormat;
import com.example.Valorant_Team_picker.tournament.MatchModel.SeriesResolver;
import org.junit.jupiter.api.Test;

import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class MatchModelTest {
    private final MatchModel model = new MatchModel(25);

    @Test
    void equalScoresGiveEvenMapOdds() {
        assertThat(model.mapWinProbability(50, 50)).isCloseTo(0.5, within(1e-6));
    }

    @Test
    void scoreGapOfOneScaleGivesNinetyOnePercent() {
        assertThat(model.mapWinProbability(75, 50)).isCloseTo(0.909091, within(1e-6));
    }

    @Test
    void seriesProbabilityMatchesClosedForm() {
        assertThat(model.seriesWinProbability(0.5, SeriesFormat.BO3)).isCloseTo(0.5, within(1e-6));
        assertThat(model.seriesWinProbability(0.6, SeriesFormat.BO3)).isCloseTo(0.648, within(1e-6));
        assertThat(model.seriesWinProbability(0.6, SeriesFormat.BO5)).isCloseTo(0.68256, within(1e-6));
    }

    @Test
    void randomResolverMatchesSeriesProbability() {
        double scoreGap = 25 * Math.log10(1.5);
        Contender favourite = new Contender("A", "Alpha", scoreGap);
        Contender underdog = new Contender("B", "Beta", 0);
        SeriesResolver resolver = model.randomResolver(new SplittableRandom(1));

        int seriesPlayed = 100_000;
        int favouriteWins = 0;
        for (int series = 0; series < seriesPlayed; series++) {
            if (resolver.winnerOf(favourite, underdog, SeriesFormat.BO3).equals(favourite)) {
                favouriteWins++;
            }
        }

        assertThat((double) favouriteWins / seriesPlayed).isCloseTo(0.648, within(0.01));
    }
}
