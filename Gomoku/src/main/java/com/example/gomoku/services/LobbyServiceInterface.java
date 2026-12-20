package com.example.gomoku.services;

import com.example.gomoku.UsersAuthAndStatistics.UserActivity;
import com.example.gomoku.dto.AccountResponse;

import java.util.List;

public interface LobbyServiceInterface {
    void resetUserActivityOnStartup();
    void markSeen(String nickname);
    void joinLobby(String nickname);
    void leaveLobby(String nickname);
    List<AccountResponse> getOnlineUsers();
    void refreshPresence();
    void broadcastOnlineUsers();
    int getActiveMatchCount();
}
