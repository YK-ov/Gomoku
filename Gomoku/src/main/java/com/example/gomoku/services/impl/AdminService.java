package com.example.gomoku.services.impl;

import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.Match.Match;
import com.example.gomoku.Match.MatchListener;
import com.example.gomoku.Match.MatchStatus;
import com.example.gomoku.Match.SpectateManager;
import com.example.gomoku.UsersAuthAndStatistics.*;
import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.dto.ActiveMatchResponse;
import com.example.gomoku.dto.MatchEventResponse;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.services.AdminServiceInterface;
import com.example.gomoku.services.LobbyServiceInterface;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional
public class AdminService implements AdminServiceInterface {
    private final AccountRepository accountRepository;
    private final SpectateManager spectateManager;
    private final SimpMessagingTemplate messagingTemplate;
    private final LobbyServiceInterface lobbyService;

    public AdminService(AccountRepository accountRepository, SpectateManager spectateManager, SimpMessagingTemplate messagingTemplate, LobbyServiceInterface lobbyService) {
        this.accountRepository = accountRepository;
        this.spectateManager = spectateManager;
        this.messagingTemplate = messagingTemplate;
        this.lobbyService = lobbyService;
    }

    @Override
    public List<ActiveMatchResponse> getActiveMatches(String adminNickname) {
        Admin admin = findAdmin(adminNickname);

        List<Match> activeMatches = spectateManager.getActiveMatches(admin);
        List<ActiveMatchResponse> activeMatchResponses = new ArrayList<>();

        for (Match match : activeMatches){
            ActiveMatchResponse activeMatchResponse = new ActiveMatchResponse(match.getMatchId(), match.whitePlayerNickname(),
                    match.blackPlayerNickname(), match.isRated(), match.getStatus());

            activeMatchResponses.add(activeMatchResponse);
        }

        return activeMatchResponses;
    }

    @Override
    @Transactional
    public void ban(String adminNickname, String userNickname) {
        Admin admin = findAdmin(adminNickname);
        User user = findUser(userNickname);

        admin.banUser(user);
        accountRepository.save(user);

        lobbyService.leaveLobby(userNickname);
    }

    @Override
    @Transactional
    public void unban(String adminNickname, String userNickname) {
       Admin admin = findAdmin(adminNickname);
       User user = findUser(userNickname);

       admin.unbanUser(user);
        accountRepository.save(user);
    }

    @Override
    public ActiveMatchResponse getMatchOf(String adminNickname, String userNickname) {
        Admin admin = findAdmin(adminNickname);
        User user = findUser(userNickname);

        Match match = spectateManager.getMatchOfUser(admin, user);

        if (match == null){
            throw new IllegalArgumentException("Użytkownik " + userNickname + " nie jest w trakcie partii");
        }

        ActiveMatchResponse activeMatchResponse = new ActiveMatchResponse(match.getMatchId(), match.whitePlayerNickname(),
                match.blackPlayerNickname(), match.isRated(), match.getStatus());

        return activeMatchResponse;
    }

    @Override
    public void spectate(String adminNickname, String matchId) {
        Admin admin = findAdmin(adminNickname);

        Match match = spectateManager.getMatchById(matchId);
        if (match == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        MatchListener listener = new MatchListener() {
            @Override
            public void onMoveMade(Match match, Move move) {
                MatchEventResponse event = new MatchEventResponse("MOVE", match.getMatchId(), move.getColor().name(),
                        move.getPosition().getXCoordinate(), move.getPosition().getYCoordinate(), null, null);

                messagingTemplate.convertAndSendToUser(adminNickname, "/queue/spectate", event);
            }

            @Override
            public void onStatusChanged(Match match, MatchStatus status) {
                MatchEventResponse event = new MatchEventResponse("STATUS", match.getMatchId(),
                        null, null, null, status.name(), null);

                messagingTemplate.convertAndSendToUser(adminNickname, "/queue/spectate", event);
            }

            @Override
            public void onMatchFinished(Match match, MatchResult result) {
                MatchEventResponse event = new MatchEventResponse("FINISHED", match.getMatchId(),
                        null, null, null, MatchStatus.Finished.name(), result.name());

                messagingTemplate.convertAndSendToUser(adminNickname, "/queue/spectate", event);
            }
        };

        synchronized (match){
            for (Move move : match.getMoveHistory()){
                listener.onMoveMade(match, move);
            }

            spectateManager.spectate(admin, matchId, listener);
        }

    }

    @Override
    public void stopSpectating(String adminNickname, String matchId) {
        Admin admin = findAdmin(adminNickname);

        Match match = spectateManager.getMatchById(matchId);

        if (match == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        spectateManager.stopSpectating(admin, matchId);
    }

    @Override
    public void terminateMatch(String adminNickname, String matchId) {
        Admin admin = findAdmin(adminNickname);

        Match match = spectateManager.getMatchById(matchId);

        if (match == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        match.finish(MatchResult.NoResult);
    }

    @Override
    public List<AccountResponse> getBannedAccounts() {
        List<AccountResponse> bannedAccountsList = new ArrayList<>();

        for (Account account : accountRepository.findAll()) {
            if (account instanceof User user){
                if (user.getState() == UserState.Banned){
                    AccountResponse accountResponse = new AccountResponse(user.getNickName(), user.getRole(),
                            user.getState().toString(), user.getActivity().toString());

                    bannedAccountsList.add(accountResponse);
                }
            }
        }

        return bannedAccountsList;
    }

    @Override
    public List<AccountResponse> getActiveAccounts() {
        List<AccountResponse> activeAccountsList = new ArrayList<>();

        for (Account account : accountRepository.findAll()) {
            if (account instanceof User user){
                if (user.getState() == UserState.Active){
                    AccountResponse accountResponse = new AccountResponse(user.getNickName(), user.getRole(),
                            user.getState().toString(), user.getActivity().toString());

                    activeAccountsList.add(accountResponse);
                }
            }
        }

        return activeAccountsList;
    }

    private Admin findAdmin(String nickname) {
        Optional<Account> account = accountRepository.findByNickName(nickname);

        if (account.isEmpty()) {
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie ma w systemie");
        }
        if (!(account.get() instanceof Admin admin)) {
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie jest kontem administratora");
        }

        return admin;
    }

    private User findUser(String nickname) {
        Optional<Account> account = accountRepository.findByNickName(nickname);

        if (account.isEmpty()) {
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie ma w systemie");
        }
        if (!(account.get() instanceof User user)) {
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie jest kontem zwykłego użytkownika");
        }

        return user;
    }

}
