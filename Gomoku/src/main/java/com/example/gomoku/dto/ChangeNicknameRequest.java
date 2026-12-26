package com.example.gomoku.dto;

public record ChangeNicknameRequest(
        String newNickname,
        String password
) { }
