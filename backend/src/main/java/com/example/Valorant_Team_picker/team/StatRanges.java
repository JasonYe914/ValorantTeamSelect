package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;

import java.util.List;

public record StatRanges(StatRange acs, StatRange kast, StatRange kpr, StatRange adr, StatRange hs) {

    static StatRanges fromPlayers(List<Player> players) {
        return new StatRanges(
                StatRange.of(players, Player::getAcs),
                StatRange.of(players, Player::getKast),
                StatRange.of(players, Player::getKpr),
                StatRange.of(players, Player::getAdr),
                StatRange.of(players, Player::getHs));
    }
}
