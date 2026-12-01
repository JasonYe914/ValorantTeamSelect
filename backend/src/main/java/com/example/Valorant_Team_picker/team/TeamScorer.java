package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

public final class TeamScorer {
    private final StatRanges ranges;

    public TeamScorer(StatRanges ranges) {
        this.ranges = ranges;
    }

    public PlayerRating ratePlayer(Player player) {
        Role role = Role.ofAgent(player.getAgent());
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

    public record PlayerRating(String name, String team, String agent, Role role, double rating) {
    }

    public record TeamScore(double score, List<PlayerRating> players, List<String> missingPlayers) {
    }

    public enum Role {
        DUELIST(0.25, 0.15, 0.20, 0.05, 0.10),
        INITIATOR(0.15, 0.25, 0.10, 0.25, 0.05),
        CONTROLLER(0.15, 0.30, 0.10, 0.20, 0.05),
        SENTINEL(0.15, 0.25, 0.10, 0.25, 0.05),
        UNKNOWN(0.2, 0.2, 0.2, 0.2, 0.2);

        private static final Map<String, Role> ROLE_BY_AGENT = buildRoleMap();

        private final double acsWeight;
        private final double kastWeight;
        private final double kprWeight;
        private final double adrWeight;
        private final double hsWeight;

        Role(double acsWeight, double kastWeight, double kprWeight, double adrWeight, double hsWeight) {
            this.acsWeight = acsWeight;
            this.kastWeight = kastWeight;
            this.kprWeight = kprWeight;
            this.adrWeight = adrWeight;
            this.hsWeight = hsWeight;
        }

        public double acsWeight() {
            return acsWeight;
        }

        public double kastWeight() {
            return kastWeight;
        }

        public double kprWeight() {
            return kprWeight;
        }

        public double adrWeight() {
            return adrWeight;
        }

        public double hsWeight() {
            return hsWeight;
        }

        public double totalWeight() {
            return acsWeight + kastWeight + kprWeight + adrWeight + hsWeight;
        }

        public static Role ofAgent(String agent) {
            if (agent == null) {
                return UNKNOWN;
            }
            String key = agent.trim().toLowerCase(Locale.ROOT);
            return ROLE_BY_AGENT.getOrDefault(key, UNKNOWN);
        }

        private static Map<String, Role> buildRoleMap() {
            Map<String, Role> roles = new HashMap<>();
            register(roles, DUELIST,
                    List.of("jett", "phoenix", "reyna", "raze", "yoru", "neon", "iso", "waylay"));
            register(roles, INITIATOR,
                    List.of("sova", "breach", "skye", "kay/o", "kayo", "fade", "gekko", "tejo"));
            register(roles, CONTROLLER,
                    List.of("brimstone", "viper", "omen", "astra", "harbor", "clove"));
            register(roles, SENTINEL,
                    List.of("sage", "cypher", "killjoy", "chamber", "deadlock", "vyse", "veto"));
            return roles;
        }

        private static void register(Map<String, Role> roles, Role role, List<String> agents) {
            for (String agent : agents) {
                roles.put(agent, role);
            }
        }
    }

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
}
