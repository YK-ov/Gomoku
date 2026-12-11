package com.example.gomoku.GameCore;

import java.util.*;

public class Board {
    private final long size;

    private final Map<Position, ColorType> stones;

    public Board(long size) {
        this.size = size;
        this.stones = new LinkedHashMap<>();
    }

    public boolean isValidMove(Move move) {
        int xCoordinate = move.getPosition().getXCoordinate();
        int yCoordinate = move.getPosition().getYCoordinate();

        if (xCoordinate < 0 || xCoordinate >= size){
            return false;
        }

        if (yCoordinate < 0 || yCoordinate >= size){
            return false;
        }

        return true;
    }

    public boolean isLegal(Move move) {
        int xCoordinate = move.getPosition().getXCoordinate();
        int yCoordinate = move.getPosition().getYCoordinate();

        if (stones.containsKey(new Position(xCoordinate, yCoordinate))) {
            return false;
        }

        return true;
    }

    public void placeMove(Move move) {
        int xCoordinate = move.getPosition().getXCoordinate();
        int yCoordinate = move.getPosition().getYCoordinate();

        if (isValidMove(move) && isLegal(move)) {
            stones.put(new Position(xCoordinate, yCoordinate), move.getColor());
        }
        else {
            throw new IllegalArgumentException("Niepoprawny ruch");
        }

    }

    public boolean isEmpty(Position position) {
       if (position.getXCoordinate() < 0 || position.getXCoordinate() >= size || position.getYCoordinate() < 0 || position.getYCoordinate() >= size){
           return false;
       }

       if (!stones.containsKey(position)){
           return true;
       }

       return false;
    }

    public void undoMove(Move move) {
        int xCoordinate = move.getPosition().getXCoordinate();
        int yCoordinate = move.getPosition().getYCoordinate();

        Position position = new Position(xCoordinate, yCoordinate);
        ColorType color = stones.get(position);

        if (color != null && stones.containsKey(position) && color.equals(move.getColor())) {
            stones.remove(position);
        }
        else {
            throw new IllegalArgumentException("Nie mozesz usunac nie swoj ruch");
        }
    }

    public Set<Position> getCandidatesPositionsAround(Position center, int radius) {
        Set<Position> candidates = new HashSet<>();

        for (int i = -radius; i <= radius; i++ ) {
            for (int j = -radius; j <= radius; j++ ) {
                Position position = new Position(center.getXCoordinate() + i, center.getYCoordinate() + j);

                if (isEmpty(position)) {
                    candidates.add(position);
                }
            }
        }

        return candidates;
    }

    public Position getLastPositionOf(ColorType color) {
        Position lastPosition = null;

        for (Map.Entry<Position, ColorType> entry : stones.entrySet()) {
            if (entry.getValue().equals(color)) {
                lastPosition = entry.getKey();
            }
        }

        return lastPosition;
    }

    public Set<Position> getCandidatesPositions(int radius) {
        Set<Position> candidates = new HashSet<>();

        if (stones.isEmpty()){
            candidates.add(new Position((int) size / 2, (int) size / 2)); // srodek planszy
        }

        for (Map.Entry<Position, ColorType> entry : stones.entrySet()) {
            candidates.addAll(getCandidatesPositionsAround(entry.getKey(), radius));
        }

        return candidates;
    }

    public Position findFifthPosition(Set<Position> candidates, ColorType color) {
        for (Position candidate : candidates) {
            Move moveToTest = new Move(color, candidate);

            if (isEmpty(candidate) && hasFiveInRow(moveToTest)) {
                return candidate;
            }
        }

        return null;
    }

    public Position getLastPositionPut() {
        if (stones.isEmpty()) {
            return null;
        }

        Map.Entry<Position, ColorType>[] theArray = new Map.Entry[stones.size()];

        stones.entrySet().toArray(theArray);

        Map.Entry lastEntry = theArray[theArray.length - 1];

        return (Position) lastEntry.getKey();
    }

    public boolean hasFiveInRow(Move lastMove) {
        int xCoordinate = lastMove.getPosition().getXCoordinate();
        int yCoordinate = lastMove.getPosition().getYCoordinate();

        int yUpCounter = 0;
        int yDownCounter = 0;
        boolean keepCountingUp = true;
        boolean keepCountingDown = true;


        for (int i = 1; i < 5; i++) {
            Position positionToCheckUp = new Position(xCoordinate, yCoordinate + i);
            Position positionToCheckDown = new Position(xCoordinate, yCoordinate - i);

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
            Position positionToCheckLeft = new Position(xCoordinate - i, yCoordinate);
            Position positionToCheckRight = new Position(xCoordinate + i, yCoordinate);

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
            Position positionToCheckLeftDown = new Position(xCoordinate - i, yCoordinate - i);
            Position positionToCheckRightUp = new Position(xCoordinate + i, yCoordinate + i);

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
            Position positionToCheckLeftUp = new Position(xCoordinate - i, yCoordinate + i);
            Position positionToCheckRightDown = new Position(xCoordinate + i, yCoordinate - i);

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

    public ColorType getColorAt(Position position){
        if (!stones.containsKey(position)) {
            return null;
        }

        return stones.get(position);
    }

    public Map<Position, ColorType> getStones() {
        Map<Position, ColorType> stonesCopy = new LinkedHashMap<>(stones);

        return stonesCopy;
    }

    public boolean isFull() {
        if (stones.size() == size * size) {
            return true;
        }

        return false;
    }

    public Board copy(){
        Board board = new Board(size);

        board.stones.putAll(stones);

        return board;
    }

}