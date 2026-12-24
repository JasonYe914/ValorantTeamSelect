package com.example.Valorant_Team_picker.team;

import com.example.Valorant_Team_picker.team.TeamScorer.PlayerRating;
import com.example.Valorant_Team_picker.team.TeamScorer.TeamScore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping(path = "/api/v1/team")
public class TeamController {
    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping("/score")
    public TeamScore score(@RequestBody TeamRequest request) {
        List<String> playerNames = request.playerNames();
        validatePlayerNames(playerNames);
        return teamService.scoreByNames(playerNames);
    }

    @GetMapping("/random")
    public TeamScore random(@RequestParam(required = false) Long seed) {
        return teamService.randomTeam(seed);
    }

    @GetMapping("/ratings")
    public List<PlayerRating> ratings() {
        return teamService.rateAllPlayers();
    }

    private void validatePlayerNames(List<String> playerNames) {
        if (playerNames == null || playerNames.isEmpty()) {
            throw badRequest("playerNames must contain at least one name");
        }
        if (playerNames.size() > TeamService.TEAM_SIZE) {
            throw badRequest("A team has at most " + TeamService.TEAM_SIZE + " players");
        }
        Set<String> seen = new HashSet<>();
        for (String name : playerNames) {
            if (name == null || name.isBlank()) {
                throw badRequest("playerNames must not contain blank names");
            }
            if (!seen.add(name.toLowerCase(Locale.ROOT))) {
                throw badRequest("Duplicate player name: " + name);
            }
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    public record TeamRequest(List<String> playerNames) {
    }
}
