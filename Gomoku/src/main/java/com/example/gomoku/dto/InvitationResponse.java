package com.example.gomoku.dto;

import java.time.LocalDateTime;

public record InvitationResponse(
    String invitationId,
    String inviterNickname,
    String inviteeNickname,
    LocalDateTime expiresAt
) { }
