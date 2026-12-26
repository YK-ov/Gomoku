package com.example.gomoku.web;

import com.example.gomoku.AI.Difficulty;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.Match.Match;
import com.example.gomoku.dto.ComputerMatchRequest;
import com.example.gomoku.dto.MatchResponse;
import com.example.gomoku.dto.MoveRequest;
import com.example.gomoku.services.MatchServiceInterface;
import com.example.gomoku.services.impl.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchServiceInterface matchService;


    public MatchController(MatchServiceInterface matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/computer")
    public ResponseEntity<Void> startComputerMatch(@RequestBody ComputerMatchRequest request, Principal principal) {
        matchService.startComputerMatch(principal.getName(), Difficulty.valueOf(request.difficulty()), ColorType.valueOf(request.color()));
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/current")
    public ResponseEntity<MatchResponse> getCurrentMatch(Principal principal) {
        MatchResponse matchResponse = matchService.getCurrentMatch(principal.getName());

        if (matchResponse == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(matchResponse);
    }

    @PostMapping("/{matchId}/moves")
    public ResponseEntity<Void> submitMove(@PathVariable String matchId, @RequestBody MoveRequest request, Principal principal) {
        matchService.submitMove(principal.getName(), matchId, request.x(), request.y());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{matchId}/forfeit")
    public ResponseEntity<Void> forfeit(@PathVariable String matchId, Principal principal) {
        matchService.forfeit(principal.getName(), matchId);
        return ResponseEntity.noContent().build();
    }


}
