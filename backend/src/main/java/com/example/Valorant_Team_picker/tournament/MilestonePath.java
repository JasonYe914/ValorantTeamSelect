package com.example.Valorant_Team_picker.tournament;

import java.util.List;

public record MilestonePath(Milestone milestone, String label, double probability, double pathShare,
                            List<PathStep> path) {
}
