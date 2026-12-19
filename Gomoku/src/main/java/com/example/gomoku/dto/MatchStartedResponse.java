package com.example.gomoku.dto;

public record MatchStartedResponse(
        String matchId,
        String whiteNickname,
        String blackNickname
) { }
