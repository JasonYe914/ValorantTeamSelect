package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.GslGroup.GroupOutcome;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class TournamentSimulator {
    private static final Set<String> GROUP_KEYS = Set.of("A", "B", "C", "D");

    private final SeriesResolver resolver;

    public TournamentSimulator(SeriesResolver resolver) {
        this.resolver = resolver;
    }

    public TournamentResult run(Map<String, List<Contender>> groupsInSeedOrder) {
        if (!GROUP_KEYS.equals(groupsInSeedOrder.keySet())) {
            throw new IllegalArgumentException("Groups must be exactly A, B, C and D");
        }
        List<SeriesResult> log = new ArrayList<>();
        Map<String, Placement> placements = new HashMap<>();
        Map<String, GroupOutcome> outcomes = new LinkedHashMap<>();
        for (Map.Entry<String, List<Contender>> group : new TreeMap<>(groupsInSeedOrder).entrySet()) {
            GroupOutcome outcome = GslGroup.play(group.getKey(), group.getValue(), resolver, log);
            outcomes.put(group.getKey(), outcome);
            placements.put(outcome.third().tag(), Placement.NINTH_TO_TWELFTH);
            placements.put(outcome.fourth().tag(), Placement.THIRTEENTH_TO_SIXTEENTH);
        }
        placements.putAll(DoubleEliminationBracket.play(outcomes, resolver, log));
        return new TournamentResult(log, placements);
    }
}
