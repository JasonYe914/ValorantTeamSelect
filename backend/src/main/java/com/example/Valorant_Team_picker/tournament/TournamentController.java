package com.example.Valorant_Team_picker.tournament;

import com.example.Valorant_Team_picker.tournament.SimulationService.ChampionsTeamScore;
import com.example.Valorant_Team_picker.tournament.SimulationService.SimulationRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/v1/tournament/champions-2025")
public class TournamentController {
    private final SimulationService simulationService;

    public TournamentController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @GetMapping("/teams")
    public List<ChampionsTeamScore> teams() {
        return simulationService.scoreChampionsTeams();
    }

    @PostMapping("/simulate")
    public SimulationReport simulate(@RequestBody SimulationRequest request) {
        return simulationService.simulate(request);
    }
}
