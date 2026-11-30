package com.example.Valorant_Team_picker.tournament;

@FunctionalInterface
public interface SeriesResolver {
    Contender winnerOf(Contender first, Contender second, SeriesFormat format);
}
