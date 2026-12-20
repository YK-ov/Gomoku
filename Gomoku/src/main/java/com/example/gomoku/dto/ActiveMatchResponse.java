package com.example.gomoku.dto;

import com.example.gomoku.Match.MatchStatus;

public record ActiveMatchResponse(
    String matchId,
    String whiteNickname,
    String blackNickname,
    boolean rated,
    MatchStatus status
) { }
