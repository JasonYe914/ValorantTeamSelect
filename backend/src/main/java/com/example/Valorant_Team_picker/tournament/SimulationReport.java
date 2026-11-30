package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.team.TeamScore;

import java.util.List;

public record SimulationReport(TeamScore userTeam, double mapRatingScale, int runsPerSlot, long seed,
                               List<HeadToHead> headToHead, List<SlotSummary> slots, FocusSlot focus) {
}
