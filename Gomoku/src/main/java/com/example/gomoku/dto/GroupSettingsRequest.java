package com.example.gomoku.dto;

public record GroupSettingsRequest(
        long timePerRoundSeconds,
        boolean rated
) { }
