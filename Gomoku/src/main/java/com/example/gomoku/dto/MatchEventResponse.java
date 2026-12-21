package com.example.gomoku.dto;

public record MatchEventResponse(
        String type,
        String matchId,
        String color,
        Integer x,
        Integer y,
        String status,
        String result
) { }
