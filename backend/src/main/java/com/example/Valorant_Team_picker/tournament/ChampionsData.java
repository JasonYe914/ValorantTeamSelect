package com.example.Valorant_Team_picker.tournament;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

@Component
public class ChampionsData {
    private static final int TEAM_COUNT = 16;
    private static final int TEAMS_PER_GROUP = 4;
    private static final List<String> GROUPS = List.of("A", "B", "C", "D");

    private final List<ChampionsTeam> teams;

    public ChampionsData(ObjectMapper objectMapper) {
        ChampionsDataFile file = read(objectMapper);
        validate(file.teams());
        this.teams = List.copyOf(file.teams());
    }

    public List<ChampionsTeam> teams() {
        return teams;
    }

    public Optional<ChampionsTeam> findByTag(String tag) {
        if (tag == null) {
            return Optional.empty();
        }
        String wanted = tag.trim().toLowerCase(Locale.ROOT);
        for (ChampionsTeam team : teams) {
            if (team.tag().toLowerCase(Locale.ROOT).equals(wanted)) {
                return Optional.of(team);
            }
        }
        return Optional.empty();
    }

    private ChampionsDataFile read(ObjectMapper objectMapper) {
        try (InputStream stream = new ClassPathResource("champions2025.json").getInputStream()) {
            return objectMapper.readValue(stream, ChampionsDataFile.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void validate(List<ChampionsTeam> loaded) {
        if (loaded.size() != TEAM_COUNT) {
            throw new IllegalStateException("Expected " + TEAM_COUNT + " teams, found " + loaded.size());
        }
        for (String group : GROUPS) {
            validateGroup(group, loaded);
        }
    }

    private void validateGroup(String group, List<ChampionsTeam> loaded) {
        List<Integer> seeds = new ArrayList<>();
        for (ChampionsTeam team : loaded) {
            if (group.equals(team.group())) {
                seeds.add(team.seed());
            }
        }
        Set<Integer> distinctSeeds = new TreeSet<>(seeds);
        boolean validSeeds = seeds.size() == TEAMS_PER_GROUP && distinctSeeds.equals(Set.of(1, 2, 3, 4));
        if (!validSeeds) {
            throw new IllegalStateException("Group " + group + " must have seeds 1-4 exactly once");
        }
    }

    public record ChampionsTeam(String tag, String name, String region, String group, int seed,
                                List<String> players, String actualPlacement) {
    }

    private record ChampionsDataFile(String event, List<ChampionsTeam> teams) {
    }
}
