package com.example.gomoku.services;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.dto.GroupResponse;
import com.example.gomoku.dto.MatchStartedResponse;

public interface GroupServiceInterface {
    void invite(String hostNickname, String guestNickname);
    void respondToInvitation(String guestNickname, String invitationId, boolean accept);
    void updateSettings(String hostNickname, String groupId, long timePerRoundSeconds, boolean rated);
    void chooseColor(String nickname, String groupId, ColorType color);
    void dropColor(String nickname, String groupId);
    void leaveGroup(String nickname, String groupId);
    MatchStartedResponse startGame(String hostNickname, String groupId);
    GroupResponse getGroup(String nickname, String groupId);
    public void removeExpiredInvitations();
    public GroupResponse getGroupByNickname(String nickname);
}
