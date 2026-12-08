package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;

import java.util.*;

public class RandomStrategy implements MoveStrategy {
    private Random moveRand = new Random();
    private Random defendRand = new Random();
    private Random positionRand = new Random();

    public Move chooseMove(Board board, ColorType color) {

        int radius = 2;

        Set<Position> candidates = board.getCandidatesPositions(radius);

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
            int defendRoll = defendRand.nextInt(100);

            if (defendRoll < 60){
                return new Move (color, defendingFromFourLineAttackPosition);
            }

        }

        Map<Position, ColorType> stones = board.getStones();


        List<Position> centers = new ArrayList<>(stones.keySet());
        Collections.shuffle(centers);

        int moveRoll = moveRand.nextInt(100);

        Position center = board.getLastPositionOf(playerColor);

        if (center != null){
            centers.remove(center);

            if (moveRoll < 70){
                centers.add(0, center);
            }
            else {
                centers.add(center);
            }
        }

        for (Position centerPosition : centers){
            Set<Position> square = board.getCandidatesPositionsAround(centerPosition, radius);

            if (!square.isEmpty()){
                List<Position> positionList = new ArrayList<>(square);

                return new Move(color, positionList.get(positionRand.nextInt(positionList.size())));
            }
        }

        List<Position> poisitonList = new ArrayList<>(candidates);

        return new Move(color, poisitonList.get(positionRand.nextInt(poisitonList.size())));
    }

    public Position searchForFourLineDanger(Board board, ColorType playerColor, Set<Position> candidates) {
        Position positionToDefend = board.findFifthPosition(candidates, playerColor);

        if (positionToDefend == null) {
            return null;
        }

        return positionToDefend;
    }

    public Position isWinningMove(Board board, ColorType color, Set<Position> candidates) {
        Position winningPosition = board.findFifthPosition(candidates, color);

        if (winningPosition == null) {
            return null;
        }

        return winningPosition;
    }

}