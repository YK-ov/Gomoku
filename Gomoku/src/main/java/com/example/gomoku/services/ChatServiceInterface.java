package com.example.gomoku.services;

import com.example.gomoku.LobbyAndChats.Chat;
import com.example.gomoku.UsersAuthAndStatistics.Account;

public interface ChatServiceInterface {
    void sendMessage(String message, Account sender, Chat chat);
}
