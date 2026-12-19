package com.example.gomoku.dto;

import com.example.gomoku.GameCore.ColorType;

public record GroupResponse(
        String groupId,
        String hostNickname,
        String guestNickname,
        ColorType hostColor,
        ColorType guestColor,
        boolean rated,
        long timePerRoundSeconds
) { }
