package com.example.gomoku.GameCore;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class Move {
    private ColorType color;

    private LocalDateTime playedAt;

    private Position position;

    public Move(ColorType color, Position position) {
        this.color = color;
        this.playedAt = LocalDateTime.now();
        this.position = position;
    }

}