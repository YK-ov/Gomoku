package com.example.gomoku.dto;

public record StatisticsResponse(
        String nickname,
        int rating,
        int wins,
        int losses,
        int draws
) { }
