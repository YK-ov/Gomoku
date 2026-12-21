package com.example.gomoku.services;

import com.example.gomoku.AI.Difficulty;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.dto.MatchResponse;
import com.example.gomoku.dto.MatchStartedResponse;
import com.example.gomoku.Match.Match;

public interface MatchServiceInterface {
    void startComputerMatch(String nickName, Difficulty difficulty, ColorType userColor);
    void launch(Match match);
    MatchResponse getCurrentMatch(String nickName);
    void submitMove(String nickName, String matchId, int x, int y);
    void forfeit(String nickName, String matchId);
    void handleDisconnect(String nickName);
    void handleReconnect(String nickName);
    void checkTimers();
}
