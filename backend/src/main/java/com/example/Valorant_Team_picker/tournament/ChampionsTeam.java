package com.example.Valorant_Team_picker.tournament;

import java.util.List;

public record ChampionsTeam(String tag, String name, String region, String group, int seed,
                            List<String> players, String actualPlacement) {
}
