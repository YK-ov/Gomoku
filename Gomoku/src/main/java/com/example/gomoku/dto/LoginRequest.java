package com.example.gomoku.dto;

public record LoginRequest(
        String nickName,
        String password
) { }
