package com.example.gomoku.dto;

import com.example.gomoku.GameCore.ColorType;

public record GroupResponse(
        String groupId,
        String hostNickname,
        String guestNickname,
        String hostColor,
        String guestColor,
        boolean rated,
        long timePerRoundSeconds
) { }
