package com.example.gomoku.web;

import com.example.gomoku.services.MatchMakingServiceInterface;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/matchmaking")
public class MatchMakingController {
    private final MatchMakingServiceInterface matchMakingService;

    public MatchMakingController(MatchMakingServiceInterface matchMakingService) {
        this.matchMakingService = matchMakingService;
    }

    @PostMapping("/queue")
    public ResponseEntity<Void> joinQueue(Principal principal) {
        matchMakingService.joinQueue(principal.getName());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/queue")
    public ResponseEntity<Void> leaveQueue(Principal principal) {
        matchMakingService.leaveQueue(principal.getName());
        return ResponseEntity.noContent().build();
    }

}
