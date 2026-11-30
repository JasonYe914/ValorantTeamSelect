package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

public final class RandomTeamGenerator {
    static final int TEAM_SIZE = 5;
    private static final List<Role> ROLES_TO_COVER =
            List.of(Role.DUELIST, Role.INITIATOR, Role.CONTROLLER, Role.SENTINEL);

    public List<Player> generate(List<Player> pool, RandomGenerator random) {
        if (pool.size() < TEAM_SIZE) {
            throw new IllegalArgumentException("Need at least " + TEAM_SIZE + " players, got " + pool.size());
        }
        List<Player> remaining = new ArrayList<>(pool);
        List<Player> team = new ArrayList<>();
        pickOnePerRole(remaining, team, random);
        fillRemainingSlots(remaining, team, random);
        return team;
    }

    private void pickOnePerRole(List<Player> remaining, List<Player> team, RandomGenerator random) {
        for (Role role : ROLES_TO_COVER) {
            List<Player> candidates = playersWithRole(remaining, role);
            if (candidates.isEmpty()) {
                continue;
            }
            Player picked = candidates.get(random.nextInt(candidates.size()));
            remaining.remove(picked);
            team.add(picked);
        }
    }

    private List<Player> playersWithRole(List<Player> players, Role role) {
        List<Player> matching = new ArrayList<>();
        for (Player player : players) {
            if (AgentRoles.roleOf(player.getAgent()) == role) {
                matching.add(player);
            }
        }
        return matching;
    }

    private void fillRemainingSlots(List<Player> remaining, List<Player> team, RandomGenerator random) {
        while (team.size() < TEAM_SIZE) {
            Player picked = remaining.remove(random.nextInt(remaining.size()));
            team.add(picked);
        }
    }
}
