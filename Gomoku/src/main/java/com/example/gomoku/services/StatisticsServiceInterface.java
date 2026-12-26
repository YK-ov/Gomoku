package com.example.gomoku.services;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.Match.Match;
import com.example.gomoku.UsersAuthAndStatistics.MatchRecord;
import com.example.gomoku.UsersAuthAndStatistics.Statistics;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.dto.MatchRecordResponse;
import com.example.gomoku.dto.StatisticsResponse;

import java.util.List;

public interface StatisticsServiceInterface {
    void loadLeaderboard();
    StatisticsResponse getStatisticsByNickname(String nickname);
    List<StatisticsResponse> getTopN(int n);
    List<MatchRecordResponse> getMatchHistory(String nickname, int page, int size);
    void saveMatchResult(Match match, MatchResult result);
}
