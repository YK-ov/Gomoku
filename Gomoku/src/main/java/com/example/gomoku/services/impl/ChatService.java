package com.example.gomoku.services.impl;

import com.example.gomoku.LobbyAndChats.*;
import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.UsersAuthAndStatistics.UserActivity;
import com.example.gomoku.dto.MessageResponse;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.services.ChatServiceInterface;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class ChatService implements ChatServiceInterface {
    private final Lobby lobby;
    private final AccountRepository accountRepository;
    private final GroupManager groupManager;
    private final PrivateChatManager privateChatManager;
    private final SimpMessagingTemplate template;

    public ChatService(Lobby lobby, AccountRepository accountRepository, GroupManager groupManager, PrivateChatManager privateChatManager, SimpMessagingTemplate template) {
        this.lobby = lobby;
        this.accountRepository = accountRepository;
        this.groupManager = groupManager;
        this.privateChatManager = privateChatManager;
        this.template = template;
    }

    @Override
    public MessageResponse sendToLobby(String senderNickname, String text) {
        Optional<Account> account = accountRepository.findByNickName(senderNickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + senderNickname + " nie ma w systemie");
        }

        if (!account.get().canLogin()) {
            throw new IllegalArgumentException("Zablokowane konto nie może pisać na czat lobby");
        }

        if (account.get() instanceof User user){
            if (user.getActivity() == UserActivity.Offline){
                throw new IllegalArgumentException("Użytkownik " + senderNickname + " jest offline i nie może wysłać wiadomość");
            }

            if (user.getActivity() == UserActivity.InMatch){
                throw new IllegalArgumentException("Nie można wysyłać wiadomość w lobby podczas aktywnej partii");
            }

            if (!lobby.getLobbyChat().canAccountUseChat(user)) {
                throw new IllegalArgumentException("Konto o nicknamie " + senderNickname + " nie ma uprawnień do tego chatu");
            }

        }

        Message message = lobby.getLobbyChat().send(account.get(), text);

        MessageResponse response = new MessageResponse(message.getSender().getNickName(), message.getText(), message.getSentAt());
        template.convertAndSend("/topic/lobby", response);

        return response;
    }

    @Override
    public MessageResponse sendToGroup(String senderNickname, String groupId, String text) {
        Optional<Account> account = accountRepository.findByNickName(senderNickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + senderNickname + " nie ma w systemie");
        }

        if (!account.get().canLogin()) {
            throw new IllegalArgumentException("Zablokowane konto nie może pisać na czat grupy");
        }

        Group foundGroup = groupManager.getGroup(groupId);

        if (foundGroup == null){
            throw new IllegalArgumentException("Nie istnieje grupy o id " + groupId);
        }

        Message message = foundGroup.getGroupChat().send(account.get(), text);

        MessageResponse response = new MessageResponse(message.getSender().getNickName(), message.getText(), message.getSentAt());
        template.convertAndSend("/topic/group/" + groupId, response);

        return response;
    }

    @Override
    public MessageResponse sendToMatch(String senderNickname, String matchId, String text) {
        Optional<Account> account = accountRepository.findByNickName(senderNickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + senderNickname + " nie ma w systemie");
        }

        if (!account.get().canLogin()) {
            throw new IllegalArgumentException("Zablokowane konto nie może pisać na czat partii");
        }

        MatchChat matchChat = lobby.getMatchChat(matchId);

        if (matchChat == null){
            throw new IllegalArgumentException("Partii o id " + matchId + " nie ma w systemie");
        }

        Message message = matchChat.send(account.get(), text);

        MessageResponse response = new MessageResponse(message.getSender().getNickName(), message.getText(), message.getSentAt());
        template.convertAndSend("/topic/match/" + matchId, response);

        return response;
    }

    @Override
    public MessageResponse whisper(String senderNickname, String receiverNickname, String text) {
        Optional<Account> sender = accountRepository.findByNickName(senderNickname);

        if (sender.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + senderNickname + " nie ma w systemie");
        }

        if (!sender.get().canLogin()) {
            throw new IllegalArgumentException("Zablokowane konto nie może pisać na czat partii");
        }

        Optional<Account> receiver = accountRepository.findByNickName(receiverNickname);

        if (receiver.isEmpty()){
            throw new IllegalArgumentException("Odbiorcy o nicknamie " + receiverNickname + " nie ma w systemie");
        }

        if (!receiver.get().canLogin()) {
            throw new IllegalArgumentException("Nie można pisać do zablokowanego użytkownika");
        }

        Message message = privateChatManager.whisper(sender.get(), receiver.get(), text);
        MessageResponse response = new MessageResponse(message.getSender().getNickName(), message.getText(), message.getSentAt());

        template.convertAndSendToUser(receiverNickname, "/queue/whisper", response);
        template.convertAndSendToUser(senderNickname, "/queue/whisper", response);

        return response;
    }
}
