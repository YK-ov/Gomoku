package com.example.gomoku.services;

import com.example.gomoku.dto.MatchStartedResponse;

public interface MatchServiceInterface {
    void handleDisconnect(String nickName);
    MatchStartedResponse getMatchByNickName(String nickName);
}
