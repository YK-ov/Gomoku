package com.example.gomoku.dto;

import java.util.List;

public record MatchResponse(
        String matchId,
        String whiteNickname,
        String blackNickname,
        boolean rated,
        long timePerRoundSeconds,
        String status,
        String currentTurn,
        List<MoveResponse> moves,
        long secondsPerRound
) { }
