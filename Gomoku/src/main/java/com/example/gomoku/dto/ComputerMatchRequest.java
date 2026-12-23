package com.example.gomoku.dto;

public record ComputerMatchRequest(
        String difficulty,
        String color
) { }
