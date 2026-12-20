package com.example.gomoku.LobbyAndChats;

import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.Match.Match;
import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.Match.MatchStatus;
import com.example.gomoku.Match.MatchListener;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.UsersAuthAndStatistics.UserActivity;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Component
public class Lobby implements MatchListener {
    private List<Match> activeMatches;

    private Map<String, MatchChat> matchChats;

    private LobbyChat lobbyChat;

    private ActiveAccountsBoard activeAccountsBoard;

    public Lobby() {
        this.activeMatches = new CopyOnWriteArrayList<>();
        this.lobbyChat = new LobbyChat();
        this.activeAccountsBoard = new ActiveAccountsBoard();

        this.matchChats = new ConcurrentHashMap<>();
    }

    public void join(Account account) {
        activeAccountsBoard.add(account);
        if (account instanceof User user && user.getActivity() != UserActivity.InMatch) {
            user.setActivity(UserActivity.InLobby);
        }
    }

    public void leave(Account account) {
        activeAccountsBoard.remove(account);
        if (account instanceof User user) {
            user.setActivity(UserActivity.Offline);
        }
    }

    public void onMoveMade(Match match, Move move) {
        // lobby nie zajmuje sie ruchami
    }

    public void onStatusChanged(Match match, MatchStatus status) {
        // lobby nie zajmuje sie zmiana statusu partii, tylko wyswietla aktywne partii

    }

    public void onMatchFinished(Match match, MatchResult result) {
        unregisterMatch(match);
    }

    public MatchChat registerMatch(Match match) {
        activeMatches.add(match);

        MatchChat matchChat = new MatchChat(match);
        matchChats.put(match.getMatchId(), matchChat);

        match.addListener(matchChat);
        match.addListener(this);

        return matchChat;
    }

    public void unregisterMatch(Match match) {
        matchChats.remove(match.getMatchId());

        activeMatches.remove(match);
    }

    public int getActiveMatchCount() {
        return activeMatches.size();
    }

    public LobbyChat getLobbyChat() {
        return lobbyChat;
    }

    public ActiveAccountsBoard getActiveAccountsBoard() {
        return activeAccountsBoard;
    }

    public MatchChat getMatchChat(String matchId){
        for (Map.Entry<String, MatchChat> entry: matchChats.entrySet()){
            if (entry.getKey().equals(matchId)){
                return entry.getValue();
            }
        }

        return null;
    }

}