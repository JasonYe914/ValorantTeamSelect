package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;

import java.util.ArrayList;
import java.util.List;

public final class TeamScorer {
    private final StatRanges ranges;

    public TeamScorer(StatRanges ranges) {
        this.ranges = ranges;
    }

    public PlayerRating ratePlayer(Player player) {
        Role role = AgentRoles.roleOf(player.getAgent());
        double weightedSum = role.acsWeight() * ranges.acs().normalize(player.getAcs())
                + role.kastWeight() * ranges.kast().normalize(player.getKast())
                + role.kprWeight() * ranges.kpr().normalize(player.getKpr())
                + role.adrWeight() * ranges.adr().normalize(player.getAdr())
                + role.hsWeight() * ranges.hs().normalize(player.getHs());
        // Duelist weights sum to 0.75 and the other roles to 0.80, so dividing by the total keeps every role on 0-100.
        double rating = 100 * weightedSum / role.totalWeight();
        return new PlayerRating(player.getName(), player.getTeam(), player.getAgent(), role, rating);
    }

    public TeamScore scoreTeam(List<Player> players, List<String> missingPlayers) {
        List<PlayerRating> ratings = new ArrayList<>();
        double ratingSum = 0;
        for (Player player : players) {
            PlayerRating rating = ratePlayer(player);
            ratings.add(rating);
            ratingSum += rating.rating();
        }
        if (ratings.isEmpty()) {
            return new TeamScore(0, ratings, missingPlayers);
        }
        return new TeamScore(ratingSum / ratings.size(), ratings, missingPlayers);
    }
}
