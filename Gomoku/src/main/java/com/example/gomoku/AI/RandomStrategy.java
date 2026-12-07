package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;

import java.util.*;
import java.util.stream.Collectors;

public class RandomStrategy implements MoveStrategy {
    private Random moveRand = new Random();
    private Random defendRand = new Random();
    private Random positionRand = new Random();

    public Move chooseMove(Board board, ColorType color) {
        defendRand.setSeed(System.currentTimeMillis());

        int currentRadius = 2;

        Set<Position> candidates = board.getCandidatesPositions(currentRadius);

        while (candidates.isEmpty()){
            currentRadius++;

            candidates = board.getCandidatesPositions(currentRadius);
        }

        Position winningPosition = isWinningMove(board, color, candidates);

        if (winningPosition != null){
            return new Move(color, winningPosition);
        }

        ColorType playerColor = null;

        if (color == ColorType.White){
            playerColor = ColorType.Black;
        }
        else {
            playerColor = ColorType.White;
        }

        Position defendingFromFourLineAttackPosition = searchForFourLineDanger(board, playerColor, candidates);

        if (defendingFromFourLineAttackPosition != null){
            int defendRoll = defendRand.nextInt(101);

            if (defendRoll <= 60){
                return new Move (color, defendingFromFourLineAttackPosition);
            }

        }

        Map<Position, ColorType> stones = board.getStones();

        moveRand.setSeed(System.currentTimeMillis());

        int moveRoll = moveRand.nextInt(101);

        Position center = null;


        if (moveRoll <= 70){
            center = board.getLastPositionPut();
        }
        else {
            List<Position> possibleCenters = new ArrayList<>(stones.keySet());

            Collections.shuffle(possibleCenters);

            center = possibleCenters.get(0);
        }

        Set<Position> positionsToMakeMoveOn = board.getCandidatesPositionsAround(center, currentRadius);

        positionRand.setSeed(System.currentTimeMillis());

        int positionIndex = positionRand.nextInt(positionsToMakeMoveOn.size());

        List<Position> positionsToMakeMoveList = new ArrayList<>(positionsToMakeMoveOn);

        return new Move(color, positionsToMakeMoveList.get(positionIndex));
    }

    public Position searchForFourLineDanger(Board board, ColorType playerColor, Set<Position> candidates) {
        Position positionToDefend = board.findFifithPosition(candidates, playerColor);

        if (positionToDefend == null) {
            return null;
        }

        return positionToDefend;
    }

    public Position isWinningMove(Board board, ColorType color, Set<Position> candidates) {
        Position winningPosition = board.findFifithPosition(candidates, color);

        if (winningPosition == null) {
            return null;
        }

        return winningPosition;
    }

}