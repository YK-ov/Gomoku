package com.example.gomoku.dto;

import java.time.LocalDateTime;

public record MatchRecordResponse(
        String matchId,
        String whiteNickname,
        String blackNickname,
        String result,
        int ratingChangeWhite,
        int ratingChangeBlack,
        int moveCount,
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        String endReason
) { }
