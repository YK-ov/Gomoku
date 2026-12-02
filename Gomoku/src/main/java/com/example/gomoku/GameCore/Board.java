package com.example.gomoku.GameCore;

import java.util.HashMap;
import java.util.Map;

public class Board {
    private final long size;

    private final Map<Position, ColorType> stones;

    public Board(int size) {
        this.size = size;
        this.stones = new HashMap<>();
    }

    public boolean isValidMove(Move move) {
        if (move.getXCoordinate() == 0 || move.getXCoordinate() >= size){
            return false;
        }

        if (move.getYCoordinate() == 0 || move.getYCoordinate() >= size){
            return false;
        }

        return true;
    }

    public boolean isLegal(Move move) {
        if (stones.containsKey(new Position(move.getXCoordinate(), move.getYCoordinate()))) {
            return false;
        }

        return true;
    }

    public void placeMove(Move move) {
        if (isValidMove(move) && isLegal(move)) {
            stones.put(new Position(move.getXCoordinate(), move.getYCoordinate()), move.getColor());
        }
        else {
            throw new IllegalArgumentException("Niepoprawny ruch");
        }

    }

    public void undoMove(Move move) {
        Position position = new Position(move.getXCoordinate(), move.getYCoordinate());
        ColorType color = stones.get(position);

        if (color != null && stones.containsKey(position) && color.equals(move.getColor())) {
            stones.remove(position);
        }
        else {
            throw new IllegalArgumentException("Nie mozesz usunac nie swoj ruch");
        }
    }

    public boolean hasFiveInRow(Move lastMove) {
        for (Map.Entry<Position, ColorType> entry : stones.entrySet()) {

        }

        // TODO dokonczyc metode

        return false;
    }

    public boolean isFull() {
        if (stones.size() == size * size) {
            return true;
        }

        return false;
    }

}