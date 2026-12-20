package com.example.gomoku.dto;

public record AccountResponse(
        String nickname,
        String role,
        String state,
        String activity
) { }