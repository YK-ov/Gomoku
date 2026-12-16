package com.example.gomoku.dto;

import java.time.LocalDateTime;

public record MessageResponse(
    String senderNickname,
    String text,
    LocalDateTime sentAt
) { }


