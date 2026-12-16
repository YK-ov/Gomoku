package com.example.gomoku.services;

import com.example.gomoku.dto.MessageResponse;

public interface ChatServiceInterface {
    MessageResponse sendToLobby(String senderNickname, String text);
    MessageResponse sendToGroup(String senderNickname, String groupId, String text);
    MessageResponse sendToMatch(String senderNickname, String matchId, String text);
    MessageResponse whisper(String senderNickname, String receiverNickname, String text);
}
