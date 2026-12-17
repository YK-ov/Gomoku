package com.example.gomoku.services;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.Match.Match;
import com.example.gomoku.UsersAuthAndStatistics.MatchRecord;
import com.example.gomoku.UsersAuthAndStatistics.Statistics;
import com.example.gomoku.UsersAuthAndStatistics.User;

import java.util.List;

public interface StatisticsServiceInterface {
    void loadLeaderboard();
    Statistics getStatisticsByNickname(String nickname);
    List<Statistics> getTopN(int n);
    List<MatchRecord> getMatchHistory(String nickname, int page, int size);
    void saveMatchResult(Match match, MatchResult result);
    void applyResultToPlayer(User user, MatchResult result, ColorType color, int ratingChange);
}
