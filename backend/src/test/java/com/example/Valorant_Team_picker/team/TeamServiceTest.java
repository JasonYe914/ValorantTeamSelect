package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.Player;
import com.example.Valorant_Team_picker.PlayerRepository;
import com.example.Valorant_Team_picker.team.TeamScorer.PlayerRating;
import com.example.Valorant_Team_picker.team.TeamScorer.Role;
import com.example.Valorant_Team_picker.team.TeamScorer.StatRanges;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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

    @Test
    void ratesEveryPlayerHighestFirst() {
        List<Player> pool = poolWithTwoPerRole();
        for (int index = 0; index < pool.size(); index++) {
            pool.get(index).setAcs(150f + index * 10);
        }
        PlayerRepository repository = mock(PlayerRepository.class);
        when(repository.findAll()).thenReturn(pool);

        List<PlayerRating> ratings = new TeamService(repository).rateAllPlayers();

        TeamScorer scorer = new TeamScorer(StatRanges.fromPlayers(pool));
        List<PlayerRating> expected = new ArrayList<>();
        for (Player player : pool) {
            expected.add(scorer.ratePlayer(player));
        }
        assertThat(ratings).containsExactlyInAnyOrderElementsOf(expected);
        assertThat(ratings).extracting(PlayerRating::rating)
                .isSortedAccordingTo(Comparator.reverseOrder());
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
