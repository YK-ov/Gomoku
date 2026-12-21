package com.example.gomoku.services.impl;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.LobbyAndChats.Group;
import com.example.gomoku.LobbyAndChats.GroupManager;
import com.example.gomoku.LobbyAndChats.Invitation;
import com.example.gomoku.LobbyAndChats.Lobby;
import com.example.gomoku.Match.HumanMatch;
import com.example.gomoku.Match.SpectateManager;
import com.example.gomoku.UsersAuthAndStatistics.*;
import com.example.gomoku.dto.GroupResponse;
import com.example.gomoku.dto.InvitationResponse;
import com.example.gomoku.dto.MatchStartedResponse;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.services.GroupServiceInterface;
import com.example.gomoku.services.MatchServiceInterface;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Optional;

@Service
@Transactional
public class GroupService implements GroupServiceInterface {
    private final AccountRepository accountRepository;
    private final SpectateManager spectateManager;
    private final RatingCalculator ratingCalculator;
    private final SimpMessagingTemplate messagingTemplate;
    private final GroupManager groupManager;

    public GroupService(AccountRepository accountRepository, SpectateManager spectateManager, RatingCalculator ratingCalculator, SimpMessagingTemplate messagingTemplate, GroupManager groupManager) {
        this.accountRepository = accountRepository;
        this.spectateManager = spectateManager;
        this.ratingCalculator = ratingCalculator;
        this.messagingTemplate = messagingTemplate;
        this.groupManager = groupManager;
    }


    @Override
    @Transactional
    public synchronized void invite(String hostNickname, String guestNickname) {
        if (hostNickname.equals(guestNickname)) {
            throw new IllegalArgumentException("Nie można zaprosić samego siebie");
        }

        Optional<Account> host = accountRepository.findByNickName(hostNickname);

        if (host.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + hostNickname + " nie znaleziono");
        }

        Optional<Account> guest = accountRepository.findByNickName(guestNickname);

        if (guest.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + guestNickname + " nie znaleziono");
        }

        if (host.get() instanceof Admin || guest.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }

        User hostUser = (User) host.get();
        User guestUser = (User) guest.get();

        if (hostUser.getActivity() != UserActivity.InLobby) {
            throw new IllegalArgumentException("Zapraszać można tylko będąc w lobby");
        }

        if (guestUser.getActivity() != UserActivity.InLobby) {
            throw new IllegalArgumentException("Gracz " + guestNickname + " nie jest dostępny");
        }

        if (groupManager.findGroupOf(hostUser) != null) {
            throw new IllegalArgumentException("Już jesteś w grupie");
        }

        if (groupManager.findGroupOf(guestUser) != null) {
            throw new IllegalArgumentException("Użytkownik " + guestNickname + " już jest w grupie");
        }

        Invitation invitation = new Invitation(hostUser, guestUser);

        groupManager.registerInvitation(invitation);

        messagingTemplate.convertAndSendToUser(guestNickname, "/queue/invitations", new InvitationResponse(
             invitation.getInvitationId(), invitation.getInviter().getNickName(), invitation.getInvitee().getNickName(), invitation.getExpiresAt()
        ));
    }

    @Override
    @Transactional
    public synchronized void respondToInvitation(String guestNickname, String invitationId, boolean accept) {
        Optional<Account> guest = accountRepository.findByNickName(guestNickname);

        if (guest.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + guestNickname + " nie znaleziono");
        }

        if (guest.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }

        User guestUser = (User) guest.get();

        if (guestUser.getActivity() != UserActivity.InLobby) {
            throw new IllegalArgumentException("Gracz " + guestNickname + " nie jest dostępny");
        }

        Invitation invitation = groupManager.getInvitation(invitationId);

        if (invitation == null){
            throw new IllegalArgumentException("Takie zaproszenie nie istnieje");
        }

        if (!invitation.getInvitee().equals(guestUser)){
            throw new IllegalArgumentException("To zaproszenie jest przeznaczone dla innego gracza");
        }

        groupManager.removeInvitation(invitationId);

        User inviter = invitation.getInviter();

        if (!accept){
            invitation.decline(guestUser);

            messagingTemplate.convertAndSendToUser(inviter.getNickName(), "/queue/invitation-declined", new InvitationResponse(
                    invitationId, inviter.getNickName(), guestUser.getNickName(), invitation.getExpiresAt()
            ));

            return;
        }

        if (inviter.getActivity() != UserActivity.InLobby || groupManager.findGroupOf(inviter) != null ||
        groupManager.findGroupOf(guestUser) != null) {
            throw new IllegalArgumentException("Zaproszenie nie jest już aktualne");
        }

        Group group = invitation.accept(guestUser);
        groupManager.registerGroup(group);

        GroupResponse groupResponse = new GroupResponse(group.getGroupId(), group.getHostUser().getNickName(), group.getGuestUser().getNickName(),
        group.getHostColor().toString(), group.getGuestColor().toString(), group.isRated(), group.getTimePerRound().toSeconds());

        messagingTemplate.convertAndSendToUser(inviter.getNickName(), "/queue/group", groupResponse);
        messagingTemplate.convertAndSendToUser(guestUser.getNickName(), "/queue/group", groupResponse);
    }

    @Override
    @Transactional
    public synchronized void updateSettings(String hostNickname, String groupId, long timePerRoundSeconds, boolean rated) {
        Optional<Account> host = accountRepository.findByNickName(hostNickname);

        if (host.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + hostNickname + " nie znaleziono");
        }

        if (host.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }

        User hostUser = (User) host.get();

        Group group = groupManager.getGroup(groupId);

        if (group == null){
            throw new IllegalArgumentException("Grupa o id " + groupId + " nie znaleziono w systemie");
        }

        if (group.getHostUser() != hostUser){
            throw new IllegalArgumentException("Użytkownik o nicknamie " + hostNickname + " nie jest hostem");
        }

        try {
            group.setTimePerRound(hostUser, Duration.ofSeconds(timePerRoundSeconds));
            group.setRated(hostUser, rated);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }

        GroupResponse groupResponse = new GroupResponse(group.getGroupId(), group.getHostUser().getNickName(), group.getGuestUser().getNickName(),
                group.getHostColor().toString(), group.getGuestColor().toString(), group.isRated(), group.getTimePerRound().toSeconds());

        messagingTemplate.convertAndSendToUser(hostUser.getNickName(), "/queue/group", groupResponse);
    }

    @Override
    @Transactional
    public synchronized void chooseColor(String nickname, String groupId, ColorType color) {
        Optional<Account> host = accountRepository.findByNickName(nickname);

        if (host.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie znaleziono");
        }

        if (host.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }

        User hostUser = (User) host.get();

        Group group = groupManager.getGroup(groupId);

        if (group == null){
            throw new IllegalArgumentException("Grupa o id " + groupId + " nie znaleziono w systemie");
        }

        if (group.getHostUser() != hostUser){
            throw new IllegalArgumentException("Użytkownik o nicknamie " + nickname + " nie jest hostem");
        }

        try {
            group.chooseColor(hostUser, color);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }

        GroupResponse groupResponse = new GroupResponse(group.getGroupId(), group.getHostUser().getNickName(), group.getGuestUser().getNickName(),
                group.getHostColor().toString(), group.getGuestColor().toString(), group.isRated(), group.getTimePerRound().toSeconds());

        messagingTemplate.convertAndSendToUser(hostUser.getNickName(), "/queue/group", groupResponse);
    }

    @Override
    @Transactional
    public synchronized void dropColor(String nickname, String groupId) {
        Optional<Account> host = accountRepository.findByNickName(nickname);

        if (host.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie znaleziono");
        }

        if (host.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }

        User user = (User) host.get();

        Group group = groupManager.getGroup(groupId);

        if (group == null){
            throw new IllegalArgumentException("Grupa o id " + groupId + " nie znaleziono w systemie");
        }

        try {
            group.dropColor(user);
        } catch (IllegalAccessException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }

        GroupResponse groupResponse = new GroupResponse(group.getGroupId(), group.getHostUser().getNickName(), group.getGuestUser().getNickName(),
                group.getHostColor().toString(), group.getGuestColor().toString(), group.isRated(), group.getTimePerRound().toSeconds());

        messagingTemplate.convertAndSendToUser(user.getNickName(), "/queue/group", groupResponse);
    }

    @Override
    @Transactional
    public synchronized void leaveGroup(String nickname, String groupId) {
        Group group = groupManager.getGroup(groupId);

        if (group == null){
            throw new IllegalArgumentException("Nie istnieje grupa o id " + groupId);
        }

        User member = null;

        if (group.getHostUser().getNickName().equals(nickname)){
            member = group.getGuestUser();
        }
        else if (group.getGuestUser().getNickName().equals(nickname)){
            member = group.getHostUser();
        }

        group.leave(member);

        User remaining = group.getHostUser();

        groupManager.remove(groupId);
        group.disband();

        messagingTemplate.convertAndSendToUser(nickname, "/queue/group-closed", group);

        if (remaining != null){
            messagingTemplate.convertAndSendToUser(remaining.getNickName(), "/queue/group-closed", group);
        }

    }

    @Override
    @Transactional
    public synchronized MatchStartedResponse startGame(String hostNickname, String groupId) {
        Optional<Account> host = accountRepository.findByNickName(hostNickname);

        if (host.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + hostNickname + " nie znaleziono");
        }

        if (host.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }


        Group group = groupManager.getGroup(groupId);

        User hostUser = (User) host.get();

        User guestUser = (User) group.getGuestUser();

        if (group == null){
            throw new IllegalArgumentException("Grupa o id " + groupId + " nie znaleziono w systemie");
        }

        if (!hostUser.getNickName().equals(hostNickname)){
            throw new IllegalArgumentException("Użytkownik o nicknamie " + hostNickname + " nie jest hostem");
        }

        if (guestUser == null){
            throw new IllegalStateException("Grupa nie jest pełna");
        }

        if (guestUser.getActivity() != UserActivity.InGroup) {
            throw new IllegalArgumentException("Gość nie jest już dostępny");
        }

        if (hostUser.getActivity() != UserActivity.InGroup) {
            throw new IllegalArgumentException("Host nie jest już dostępny");
        }

        HumanMatch match;

        try {
            match = group.startHostGuestGame(hostUser, spectateManager, ratingCalculator);
        } catch (IllegalAccessException e){
            throw new IllegalStateException(e.getMessage(), e);
        }

        String whiteNickname;
        String blackNickname;

        if (group.getHostColor() == ColorType.White) {
            whiteNickname = hostUser.getNickName();
            blackNickname = guestUser.getNickName();
        }
        else {
            whiteNickname = guestUser.getNickName();
            blackNickname = hostUser.getNickName();
        }

        match.start();

        hostUser.updateActivity(UserActivity.InMatch);
        guestUser.updateActivity(UserActivity.InMatch);

        groupManager.remove(groupId);

        group.disband();

        MatchStartedResponse response = new MatchStartedResponse(match.getMatchId(), whiteNickname, blackNickname);

        messagingTemplate.convertAndSendToUser(hostUser.getNickName(), "/queue/match-started", response);
        messagingTemplate.convertAndSendToUser(guestUser.getNickName(), "/queue/match-started", response);

        return response;
    }

    @Override
    @Transactional
    public GroupResponse getGroup(String nickname, String groupId) {
        Optional<Account> user = accountRepository.findByNickName(nickname);

        if (user.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie znaleziono");
        }

        if (user.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }

        Group group = groupManager.getGroup(groupId);

        if (group == null){
            throw new IllegalArgumentException("Nie istnieje grupa o id " + groupId);
        }

        if (!user.get().equals(group.getHostUser()) && !user.get().equals(group.getGuestUser())) {
            throw new IllegalArgumentException("Nie jesteś w tej grupie");
        }

        GroupResponse groupResponse = new GroupResponse(groupId, group.getHostUser().getNickName(), group.getGuestUser().getNickName(),
                group.getHostColor().toString(), group.getGuestColor().toString(), group.isRated(), group.getTimePerRound().toSeconds());

        return groupResponse;
    }

    @Scheduled(fixedRate = 30000)
    @Transactional
    @Override
    public void removeExpiredInvitations() {
        groupManager.removeExpiredInvitations();
    }

    @Override
    public GroupResponse getGroupByNickname(String nickname) {
        Optional<Account> user = accountRepository.findByNickName(nickname);

        if (user.isEmpty()){
            throw new IllegalArgumentException("Konta o nicknamie " + nickname + " nie znaleziono");
        }

        if (user.get() instanceof Admin){
            throw new IllegalArgumentException("Admin nie może być w grupie");
        }

        User userAccount = (User) user.get();

        Group foundGroup = groupManager.findGroupOf(userAccount);

        if (foundGroup == null){
            throw new IllegalStateException("Użytkownik o nicknamie " + nickname + " obecnie nie jest w żadnej grupie");
        }

        GroupResponse groupResponse = new GroupResponse(foundGroup.getGroupId(), foundGroup.getHostUser().getNickName(),
                foundGroup.getGuestUser().getNickName(), foundGroup.getHostColor().toString(), foundGroup.getGuestColor().toString(), foundGroup.isRated(),
                foundGroup.getTimePerRound().toSeconds());

        return groupResponse;
    }
}
