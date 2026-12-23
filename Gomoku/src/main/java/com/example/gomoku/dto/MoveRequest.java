package com.example.gomoku.dto;

public record MoveRequest(
        String color,
        int x,
        int y
) { }
