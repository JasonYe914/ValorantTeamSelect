package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;
import com.example.Valorant_Team_picker.team.TeamScorer.Role;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeamServiceTest {
    @Test
    void picksFiveDistinctPlayersCoveringAllRoles() {
        List<Player> team = TeamService.pickRandomTeam(poolWithTwoPerRole(), new SplittableRandom(42));

        Set<String> names = new HashSet<>();
        Set<Role> roles = new HashSet<>();
        for (Player player : team) {
            names.add(player.getName());
            roles.add(Role.ofAgent(player.getAgent()));
        }
        assertThat(team).hasSize(5);
        assertThat(names).hasSize(5);
        assertThat(roles).contains(Role.DUELIST, Role.INITIATOR, Role.CONTROLLER, Role.SENTINEL);
    }

    @Test
    void sameSeedGivesSameTeam() {
        List<String> first = names(TeamService.pickRandomTeam(poolWithTwoPerRole(), new SplittableRandom(42)));
        List<String> second = names(TeamService.pickRandomTeam(poolWithTwoPerRole(), new SplittableRandom(42)));

        assertThat(first).isEqualTo(second);
    }

    @Test
    void poolSmallerThanTeamThrows() {
        List<Player> pool = poolWithTwoPerRole().subList(0, 4);

        assertThatThrownBy(() -> TeamService.pickRandomTeam(pool, new SplittableRandom(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void poolOfOneRoleStillFillsTheTeam() {
        List<Player> pool = new ArrayList<>();
        for (int index = 0; index < 6; index++) {
            pool.add(player("jett" + index, "Jett"));
        }

        assertThat(TeamService.pickRandomTeam(pool, new SplittableRandom(7))).hasSize(5);
    }

    private static List<String> names(List<Player> players) {
        List<String> names = new ArrayList<>();
        for (Player player : players) {
            names.add(player.getName());
        }
        return names;
    }

    private static List<Player> poolWithTwoPerRole() {
        List<Player> pool = new ArrayList<>();
        String[] agents = {"Jett", "Raze", "Sova", "Fade", "Omen", "Viper", "Sage", "Cypher"};
        for (String agent : agents) {
            pool.add(player(agent.toLowerCase() + "Player", agent));
        }
        return pool;
    }

    private static Player player(String name, String agent) {
        Player player = new Player();
        player.setName(name);
        player.setAgent(agent);
        return player;
    }
}
