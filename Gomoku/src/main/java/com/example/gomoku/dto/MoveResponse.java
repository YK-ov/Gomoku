package com.example.gomoku.dto;

public record MoveResponse(
        String color,
        int x,
        int y
) { }
