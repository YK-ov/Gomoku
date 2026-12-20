package com.example.gomoku.Match;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;
import com.example.gomoku.UsersAuthAndStatistics.User;

import lombok.*;

@Getter
@Setter

public class HumanPlayer extends Player {
    private User user;

    public HumanPlayer(ColorType color, User user) {
        super(color);
        this.user = user;
    }

    public Move makeMove(int x, int y) {
        return new Move(super.getColor(), new Position(x, y));
    }

    @Override
    public String displayName() {
        return user.getNickName();
    }
}