package com.example.gomoku.services.impl;

import com.example.gomoku.LobbyAndChats.Lobby;
import com.example.gomoku.Match.HumanMatch;
import com.example.gomoku.Match.RandomMatchMaker;
import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.UsersAuthAndStatistics.UserActivity;
import com.example.gomoku.services.MatchMakingServiceInterface;
import com.example.gomoku.services.MatchServiceInterface;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchMakingService implements MatchMakingServiceInterface {
    private final RandomMatchMaker randomMatchMaker;
    private final MatchServiceInterface matchService;
    private final Lobby lobby;

    public MatchMakingService(RandomMatchMaker randomMatchMaker, MatchServiceInterface matchService, Lobby lobby) {
        this.randomMatchMaker = randomMatchMaker;
        this.matchService = matchService;
        this.lobby = lobby;
    }

    @Override
    public synchronized void joinQueue(String nickname) {
        Account account = lobby.getActiveAccountsBoard().getAccountByNickname(nickname);

        if (account == null) {
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie znaleziono w systemie");
        }

        if (!(account instanceof User user)){
            throw new IllegalArgumentException("Administrator nie może korzystaćz kolejki");
        }

        if (user.getActivity() != UserActivity.InLobby){
            throw new IllegalArgumentException("Nie jesteś w lobby");
        }

        randomMatchMaker.joinQueue(user);
        user.setActivity(UserActivity.InQueue);
    }

    @Override
    public synchronized void leaveQueue(String nickname) {
        Account account = lobby.getActiveAccountsBoard().getAccountByNickname(nickname);

        if (account == null) {
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie znaleziono w systemie");
        }

        if (!(account instanceof User user)){
            return;
        }

        if (user.getActivity() != UserActivity.InQueue){
            return;
        }

        randomMatchMaker.leaveQueue(user);
        user.setActivity(UserActivity.InLobby);
    }

    @Scheduled(fixedDelay = 2000)
    @Override
    public synchronized void findMatches() {
        List<HumanMatch> foundMatches = randomMatchMaker.searchForSimilarRating();

        for (HumanMatch match : foundMatches){
            matchService.launch(match);
        }

    }


}
