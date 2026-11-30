package com.example.Valorant_Team_picker.tournament;

import java.util.Map;

public record SlotSummary(String replacedTag, String replacedName, String group, int seed,
                          double expectedPlacement, Map<Milestone, Double> milestoneProbabilities) {
}
