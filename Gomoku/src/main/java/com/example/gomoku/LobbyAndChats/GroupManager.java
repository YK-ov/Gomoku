package com.example.gomoku.LobbyAndChats;

import com.example.gomoku.UsersAuthAndStatistics.User;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class GroupManager {
    private Map<String, Group> groups = new ConcurrentHashMap<>();
    private Map<String, Invitation> invitations = new ConcurrentHashMap<>();

    public void registerGroup(Group group) {
        groups.put(group.getGroupId(), group);
    }

    public Group getGroup(String groupId) {
        return groups.get(groupId);
    }

    public void remove(String groupId) {
        groups.remove(groupId);
    }

    public Group findGroupOf(User user) {
        for (Group group : groups.values()) {
            if (group.getHostUser().equals(user)){
                return group;
            }

            else if (group.getGuestUser().equals(user)){
                return group;
            }
        }

        return null;
    }

    public void registerInvitation(Invitation invitation) {
        invitations.put(invitation.getInvitationId(), invitation);
    }

    public Invitation getInvitation(String invitationId) {
        return invitations.get(invitationId);
    }

    public void removeInvitation(String invitationId) {
        invitations.remove(invitationId);
    }

    public void removeExpiredInvitations() {
        for (Map.Entry<String, Invitation> entry : invitations.entrySet()) {
            if (entry.getValue().isExpired()) {
                invitations.remove(entry.getKey());
            }
        }
    }

    public Invitation findPendingInvitation(User host, User guest) {
        for (Invitation invitation : invitations.values()) {
            if (invitation.isPendingBetween(host, guest)) {
                return invitation;
            }
        }

        return null;
    }

}
