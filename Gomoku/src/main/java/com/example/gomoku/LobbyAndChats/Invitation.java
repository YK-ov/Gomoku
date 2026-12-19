package com.example.gomoku.LobbyAndChats;

import com.example.gomoku.UsersAuthAndStatistics.User;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class Invitation {
    private User inviter;

    private User invitee;

    private String invitationId;

    private InviteStatus status;

    private LocalDateTime expiresAt;

    public synchronized Group accept(User user) {
        if (isExpired() || status != InviteStatus.Pending){
            throw new IllegalStateException("Takie zaproszenie do grupy nie istnieje");
        }

        if (user != invitee){
            return null;
        }

        status = InviteStatus.Accepted;

        return new Group(inviter, invitee);
    }

    public synchronized void decline(User user) {
        if (user != invitee){
            return;
        }

        status = InviteStatus.Declined;
    }

    public synchronized boolean isExpired() {
        if (status == InviteStatus.Pending && expiresAt.isBefore(LocalDateTime.now())){
            status = InviteStatus.Pending;
        }

        if (status == InviteStatus.Expired) {
            return true;
        }
        else {
            return false;
        }

    }

    public synchronized boolean isPendingBetween(User inviter, User invitee){
        if (inviter == this.inviter && invitee == this.invitee && status == InviteStatus.Pending){
            return true;
        }
        else {
            return false;
        }
    }

    public Invitation(User inviter, User invitee) {
        this.inviter = inviter;
        this.invitee = invitee;

        this.invitationId = UUID.randomUUID().toString();

        this.status = InviteStatus.Pending;
        this.expiresAt = LocalDateTime.now().plusSeconds(45);
    }

}