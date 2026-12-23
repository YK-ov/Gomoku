package com.example.gomoku.web;

import com.example.gomoku.dto.SendMessageRequest;
import com.example.gomoku.services.ChatServiceInterface;
import com.example.gomoku.services.impl.ChatService;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class ChatController {
    private final ChatServiceInterface chatService;

    public ChatController(ChatServiceInterface chatService) {
        this.chatService = chatService;
    }

    @MessageMapping("/chat.lobby")
    public void sendToLobby(@Payload SendMessageRequest request, Principal principal) {
        chatService.sendToLobby(principal.getName(), request.text());
    }

    @MessageMapping("/chat.group.{matchId}")
    public void sendToMatch(@DestinationVariable String matchId, @Payload SendMessageRequest request, Principal principal) {
        chatService.sendToMatch(principal.getName(), matchId, request.text());
    }

    @MessageMapping("/chat.match.{groupId}")
    public void sendToGroup(@DestinationVariable String groupId, @Payload SendMessageRequest request, Principal principal) {
        chatService.sendToGroup(principal.getName(), groupId, request.text());
    }

    @MessageMapping("/chat.whisper.{receiverNickname}")
    public void sendToUser(@DestinationVariable String receiverNickname, @Payload SendMessageRequest request, Principal principal) {
        chatService.whisper(principal.getName(), receiverNickname, request.text());
    }

    @MessageExceptionHandler(IllegalArgumentException.class)
    @SendToUser("/queue/errors")
    public String handleIllegalArgumentException(IllegalArgumentException exception) {
        return exception.getMessage();
    }
}
