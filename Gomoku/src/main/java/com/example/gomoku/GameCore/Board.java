package com.example.gomoku.GameCore;

import java.util.HashMap;
import java.util.Map;

public class Board {
    private final int size;

    private final Map<Position, ColorType> stones;

    public Board(int size) {
        this.size = size;
        this.stones = new HashMap<>();
    }

    public boolean isValidMove(Move move) {

        return false;
    }

    public boolean isLegal(Move move) {
        // TODO implement here
        return false;
    }

    public void placeMove(Move move) {
        // TODO implement here

    }

    public void undoMove(Move move) {
        // TODO implement here

    }

    public boolean hasFiveInRow(Move lastMove) {
        // TODO implement here
        return false;
    }

    public boolean isFull() {
        // TODO implement here
        return false;
    }

}