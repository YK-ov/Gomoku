package com.example.gomoku.services;

import com.example.gomoku.Match.Match;
import com.example.gomoku.Match.MatchListener;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.dto.AccountResponse;
import com.example.gomoku.dto.ActiveMatchResponse;

import java.util.List;

public interface AdminServiceInterface {
    List<ActiveMatchResponse> getActiveMatches(String adminNickname);
    void ban(String adminNickname, String userNickname);
    void unban(String adminNickname, String userNickname);
    ActiveMatchResponse getMatchOf(String adminNickname, String userNickname);
    void spectate(String adminNickname, String matchId, MatchListener listener);
    void stopSpectating(String adminNickname, String matchId);
    void terminateMatch(String adminNickname, String matchId);
    List<AccountResponse> getBannedAccounts();
    List<AccountResponse> getActiveAccounts();
}
