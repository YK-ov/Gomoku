package com.example.gomoku.services.impl;

import com.example.gomoku.LobbyAndChats.ActiveAccountsBoard;
import com.example.gomoku.LobbyAndChats.Group;
import com.example.gomoku.LobbyAndChats.Lobby;
import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.UsersAuthAndStatistics.UserActivity;
import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.dto.GroupResponse;
import com.example.gomoku.dto.MatchStartedResponse;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.services.GroupServiceInterface;
import com.example.gomoku.services.LobbyServiceInterface;
import com.example.gomoku.services.MatchMakingServiceInterface;
import com.example.gomoku.services.MatchServiceInterface;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LobbyService implements LobbyServiceInterface {
    private final Lobby lobby;
    private final AccountRepository accountRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final MatchServiceInterface matchService;
    private final GroupServiceInterface groupService;
    private final MatchMakingServiceInterface matchMakingService;

    public LobbyService(Lobby lobby, AccountRepository accountRepository, SimpMessagingTemplate messagingTemplate, MatchServiceInterface matchService, GroupServiceInterface groupService, MatchMakingServiceInterface matchMakingService) {
        this.lobby = lobby;
        this.accountRepository = accountRepository;
        this.messagingTemplate = messagingTemplate;

        this.matchService = matchService;
        this.groupService = groupService;
        this.matchMakingService = matchMakingService;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    @Override
    public void resetUserActivityOnStartup() {
        List<Account> accounts = accountRepository.findAll();

        for (Account account : accounts) {
            if (account instanceof User user) {
                user.setActivity(UserActivity.Offline);
            }
        }
    }

    @Override
    public void markSeen(String nickname) {
        ActiveAccountsBoard board = lobby.getActiveAccountsBoard();
        Account account = board.getAccountByNickname(nickname);

        if (account == null){
            throw new IllegalArgumentException("Użytkownik o nicknamie " + nickname + " nie jest w lobby");
        }

        board.markSeen(account);
    }

    @Override
    public synchronized void joinLobby(String nickname) {
        ActiveAccountsBoard board = lobby.getActiveAccountsBoard();
        Account in = board.getAccountByNickname(nickname);

        if (in != null){
            board.markSeen(in);
            return;
        }

        Optional<Account> account = accountRepository.findByNickName(nickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie znaleziono w systemie");
        }

        if (!account.get().canLogin()){
            throw new IllegalArgumentException("Zablokowane konto nie może wejść do lobby");
        }

        lobby.join(account.get());
        broadcastOnlineUsers();
    }

    @Override
    public void leaveLobby(String nickname) {
        Account account = lobby.getActiveAccountsBoard().getAccountByNickname(nickname);

        if (account == null){
            return;
        }

        lobby.leave(account);
        broadcastOnlineUsers();
    }

    @Override
    public List<AccountResponse> getOnlineUsers() {
        List<AccountResponse> onlineUsers = new ArrayList<>();

        for (Account account : lobby.getActiveAccountsBoard().getAccounts()){
            String state = null;
            String activity = null;

            if (account instanceof User user){
                state = user.getState().toString();
                activity = user.getActivity().toString();
            }

            AccountResponse accountResponse = new AccountResponse(account.getNickName(), account.getRole(), state, activity);
        }

        return onlineUsers;
    }

    @Scheduled(fixedDelay = 30000)
    @Override
    public void refreshPresence() {
        List<Account> timedOutUsers = lobby.getActiveAccountsBoard().refresh();

        if (timedOutUsers.isEmpty()){
            return;
        }

        for (Account account : timedOutUsers){
            if (account instanceof User user){
                UserActivity userActivity = user.getActivity();

                if (userActivity == UserActivity.InMatch){
                    matchService.handleDisconnect(account.getNickName());
                }
                else if (userActivity == UserActivity.InGroup){
                    GroupResponse group = groupService.getGroupByNickname(user.getNickName());

                    if (group != null){
                        groupService.leaveGroup(user.getNickName(), group.groupId());
                    }
                }
                else if (userActivity == UserActivity.InQueue){
                    matchMakingService.leaveQueue(user.getNickName());
                }
            }

            lobby.leave(account);
        }

        broadcastOnlineUsers();
    }

    @Override
    public void broadcastOnlineUsers() {
        messagingTemplate.convertAndSend("/topic/lobby/online", getOnlineUsers());
    }

    @Override
    public int getActiveMatchCount() {
        return lobby.getActiveMatchCount();
    }
}
