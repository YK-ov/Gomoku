package com.example.gomoku.web;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.LobbyAndChats.Invitation;
import com.example.gomoku.dto.*;
import com.example.gomoku.services.GroupServiceInterface;
import com.example.gomoku.services.impl.GroupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/group")
public class GroupController {
    private final GroupServiceInterface groupService;

    public GroupController(GroupServiceInterface groupService) {
        this.groupService = groupService;
    }

    @PostMapping("/invitations")
    public ResponseEntity<Void> invite(@RequestBody InvitationRequest invitationRequest, Principal principal) {
        groupService.invite(principal.getName(), invitationRequest.inviteeNickname());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/invitations/{id}/accept")
    public ResponseEntity<Void> acceptInvitation(@PathVariable String id, Principal principal) {
        groupService.respondToInvitation(principal.getName(), id, true);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/invitations/{id}/decline")
    public ResponseEntity<Void> declineInvitation(@PathVariable String id, Principal principal) {
        groupService.respondToInvitation(principal.getName(), id, false);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/settings")
    public ResponseEntity<Void> updateSettings(
            @PathVariable String id,
            @RequestBody GroupSettingsRequest request,
            Principal principal
    ) {
        groupService.updateSettings(principal.getName(), id, request.timePerRoundSeconds(), request.rated());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/color")
    public ResponseEntity<Void> chooseColor(
            @PathVariable String id,
            @RequestBody ColorRequest colorRequest,
            Principal principal
    ) {
        groupService.chooseColor(principal.getName(), id, ColorType.valueOf(colorRequest.color()));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/color")
    public ResponseEntity<Void> dropColor(@PathVariable String id, Principal principal) {
        groupService.dropColor(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<MatchStartedResponse> startGame(@PathVariable String id, Principal principal) {
        return ResponseEntity.ok(groupService.startGame(principal.getName(), id));
    }

    @PostMapping("/{id}/leave")
    public ResponseEntity<Void> leaveGroup(@PathVariable String id, Principal principal) {
        groupService.leaveGroup(principal.getName(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/current")
    public ResponseEntity<GroupResponse> getCurrentGroup(Principal principal) {
        return ResponseEntity.ok(groupService.getGroupByNickname(principal.getName()));
    }

}
