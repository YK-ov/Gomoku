package com.example.gomoku.web;

import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.services.LobbyServiceInterface;
import com.example.gomoku.services.impl.LobbyService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lobby")
public class LobbyController {
    private final LobbyServiceInterface lobbyService;

    public LobbyController(LobbyServiceInterface lobbyService) {
        this.lobbyService = lobbyService;
    }

    @PostMapping("/join")
    public ResponseEntity<Void> joinLobby(Principal principal) {
        lobbyService.joinLobby(principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/leave")
    public ResponseEntity<Void> leaveLobby(Principal principal) {
        lobbyService.leaveLobby(principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/heartbeat")
    public ResponseEntity<Void> heartbeat(Principal principal) {
        lobbyService.markSeen(principal.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/online")
    public ResponseEntity<List<AccountResponse>> onlineUsers() {
        return ResponseEntity.ok(lobbyService.getOnlineUsers());
    }

    @GetMapping("/active-matches/count")
    public ResponseEntity<Integer> getActiveMatchesCount() {
        return ResponseEntity.ok(lobbyService.getActiveMatchCount());
    }

}
