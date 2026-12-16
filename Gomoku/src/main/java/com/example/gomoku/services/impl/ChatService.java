package com.example.gomoku.services.impl;

import com.example.gomoku.LobbyAndChats.Chat;
import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.services.ChatServiceInterface;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ChatService implements ChatServiceInterface {

    @Override
    @Transactional
    public void sendMessage(String message, Account sender, Chat chat) {
        chat.send(sender, message);
    }


}
