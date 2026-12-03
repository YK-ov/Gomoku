package com.example.gomoku.GameCore;

import java.util.*;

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
        if (stones.size() < 9){
            throw new IllegalStateException("Nie było wystarczająco dużo ruchów, żeby ten ruch był końcowy");
        }

        int yUpCounter = 0;
        int yDownCounter = 0;
        boolean keepCountingUp = true;
        boolean keepCountingDown = true;


        for (int i = 1; i < 5; i++) {
            Position positionToCheckUp = new Position(lastMove.getXCoordinate(), lastMove.getYCoordinate() + i);
            Position positionToCheckDown = new Position(lastMove.getXCoordinate(), lastMove.getYCoordinate() - i);

            ColorType up = stones.get(positionToCheckUp);
            ColorType down = stones.get(positionToCheckDown);

            if (up == null || !up.equals(lastMove.getColor())) {
                keepCountingUp = false;
            }

            if (down == null || !down.equals(lastMove.getColor())) {
                keepCountingDown = false;
            }

            if (!keepCountingUp && !keepCountingDown) {
                break;
            }

            if (keepCountingUp) {
                yUpCounter++;
            }

            if (keepCountingDown) {
                yDownCounter++;
            }

            if (1 + yUpCounter + yDownCounter >= 5){
                return true;
            }
        }

        int leftCounter = 0;
        int rightCounter = 0;

        boolean keepCountingLeft = true;
        boolean keepCountingRight = true;

        for (int i = 1; i < 5; i++) {
            Position positionToCheckLeft = new Position(lastMove.getXCoordinate() - i, lastMove.getYCoordinate());
            Position positionToCheckRight = new Position(lastMove.getXCoordinate() + i, lastMove.getYCoordinate());

            ColorType left = stones.get(positionToCheckLeft);
            ColorType right = stones.get(positionToCheckRight);

            if (left == null || !left.equals(lastMove.getColor())) {
                keepCountingLeft = false;
            }

            if (right == null || !right.equals(lastMove.getColor())) {
                keepCountingRight = false;
            }

            if (!keepCountingLeft && !keepCountingRight) {
                break;
            }

            if (keepCountingLeft) {
                leftCounter++;
            }

            if (keepCountingRight) {
                rightCounter++;
            }

            if (1 + leftCounter + rightCounter >= 5){
                return true;
            }
        }

        int leftDownCounter = 0;
        int rightUpCounter = 0;

        boolean keepCountingLeftDown = true;
        boolean keepCountingRightUp = true;

        for (int i = 1; i < 5; i++){
            Position positionToCheckLeftDown = new Position(lastMove.getXCoordinate() - i, lastMove.getYCoordinate() - i);
            Position positionToCheckRightUp = new Position(lastMove.getXCoordinate() + i, lastMove.getYCoordinate() + i);

            ColorType leftDown = stones.get(positionToCheckLeftDown);
            ColorType rightUp = stones.get(positionToCheckRightUp);

            if (leftDown == null || !leftDown.equals(lastMove.getColor())) {
                keepCountingLeftDown = false;
            }

            if (rightUp == null || !rightUp.equals(lastMove.getColor())) {
                keepCountingRightUp = false;
            }

            if (!keepCountingLeftDown && !keepCountingRightUp) {
                break;
            }

            if (keepCountingLeftDown) {
                leftDownCounter++;
            }

            if (keepCountingRightUp) {
                rightUpCounter++;
            }

            if (1 + leftDownCounter + rightUpCounter >= 5){
                return true;
            }
        }

        int leftUpCounter = 0;
        int rightDownCounter = 0;

        boolean keepCountingLeftUp = true;
        boolean keepCountingRightDown = true;

        for (int i = 1; i < 5; i++){
            Position positionToCheckLeftUp = new Position(lastMove.getXCoordinate() - i, lastMove.getYCoordinate() + i);
            Position positionToCheckRightDown = new Position(lastMove.getXCoordinate() + i, lastMove.getYCoordinate() - i);

            ColorType leftUp = stones.get(positionToCheckLeftUp);
            ColorType rightDown = stones.get(positionToCheckRightDown);

            if (leftUp == null || !leftUp.equals(lastMove.getColor())) {
                keepCountingLeftUp = false;
            }

            if (rightDown == null || !rightDown.equals(lastMove.getColor())) {
                keepCountingRightDown = false;
            }

            if (!keepCountingLeftUp && !keepCountingRightDown) {
                break;
            }

            if (keepCountingLeftUp) {
                leftUpCounter++;
            }

            if (keepCountingRightDown) {
                rightDownCounter++;
            }

            if (1 + leftUpCounter + rightDownCounter >= 5){
                return true;
            }
        }

        return false;
    }

    public boolean isFull() {
        if (stones.size() == size * size) {
            return true;
        }

        return false;
    }

}