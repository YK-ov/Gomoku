package com.example.gomoku.web;

import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.dto.ActiveMatchResponse;
import com.example.gomoku.services.AdminServiceInterface;
import com.example.gomoku.services.UserServiceInterface;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminServiceInterface adminService;
    private final UserServiceInterface userService;

    public AdminController(AdminServiceInterface adminService, UserServiceInterface userService) {
        this.adminService = adminService;
        this.userService = userService;
    }

    @GetMapping("/matches")
    public ResponseEntity<List<ActiveMatchResponse>> activeMatches(Principal principal) {
        return ResponseEntity.ok(adminService.getActiveMatches(principal.getName()));
    }

    @GetMapping("matches/user/{nickname}")
    public ResponseEntity<ActiveMatchResponse> matchOfUser(@PathVariable String nickname, Principal principal) {
        return ResponseEntity.ok(adminService.getMatchOf(principal.getName(), nickname));
    }

    @PostMapping("/matches/{matchId}/terminate")
    public ResponseEntity<Void> terminateMatch(@PathVariable String matchId, Principal principal) {
        adminService.terminateMatch(principal.getName(), matchId);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/matches/{matchId}/spectate")
    public ResponseEntity<Void> spectate(@PathVariable String matchId, Principal principal) {
        adminService.spectate(principal.getName(), matchId);
        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/matches/{matchId}/spectate")
    public ResponseEntity<Void> stopSpectating(@PathVariable String matchId, Principal principal) {
        adminService.stopSpectating(principal.getName(), matchId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{nickname}/ban")
    public ResponseEntity<Void> ban(@PathVariable String nickname, Principal principal) {
        adminService.ban(principal.getName(), nickname);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/users/{nickname}/unban")
    public ResponseEntity<Void> unban(@PathVariable String nickname, Principal principal) {
        adminService.unban(principal.getName(), nickname);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/accounts/active")
    public ResponseEntity<List<AccountResponse>> activeAccounts() {
        return ResponseEntity.ok(adminService.getActiveAccounts());
    }

    @GetMapping("/accounts/banned")
    public ResponseEntity<List<AccountResponse>> bannedAccounts() {
        return ResponseEntity.ok(adminService.getBannedAccounts());
    }

    @GetMapping("/account/by-nickname/{nickname}")
    public ResponseEntity<AccountResponse> getAccountByNickname(@PathVariable String nickname, Principal principal) {
        Account account = userService.findByLogin(principal.getName());

        String state = null;
        String activity = null;

        if (account instanceof User user){
            state = user.getState().toString();
            activity = user.getActivity().toString();
        }

        AccountResponse accountResponse = new AccountResponse(account.getNickName(), account.getRole(), state, activity);

        return ResponseEntity.ok(accountResponse);
    }

    @GetMapping("/account/by-id/{accountId}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable String accountId, Principal principal) {
        Account account = userService.findById(principal.getName());

        String state = null;
        String activity = null;

        if (account instanceof User user){
            state = user.getState().toString();
            activity = user.getActivity().toString();
        }

        AccountResponse accountResponse = new AccountResponse(account.getNickName(), account.getRole(), state, activity);

        return ResponseEntity.ok(accountResponse);
    }

}
