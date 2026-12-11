package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;

import java.util.*;

public class HeuristicsStrategy implements MoveStrategy {
    private Random random = new Random();
    private Evaluator evaluator;

    public HeuristicsStrategy(Evaluator evaluator) {
        this.evaluator = new Evaluator();
    }

    public Move chooseMove(Board board, ColorType color) {
        Set<Position> candidates = board.getCandidatesPositions(2);
        Map<Position, ColorType> stones = board.getStones();

        double defenseWeight = 0.8;

        ColorType playerColor = null;

        if (color == ColorType.White){
            playerColor = ColorType.Black;
        }
        else {
            playerColor = ColorType.White;
        }

        int attackScore = 0;
        int defenseScore = 0;
        double totalBestScore = 0;

        List<Position> bestPositions = new ArrayList<>();

        for (Position candidate : candidates) {
            attackScore = evaluator.scorePosition(board, candidate, color);

            if (attackScore >= 100000){
                return new Move(color, candidate);
            }

            defenseScore = evaluator.scorePosition(board, candidate, playerColor);

            double totalScore = attackScore + defenseScore * defenseWeight;

            if (totalScore > totalBestScore){
                totalBestScore = totalScore;

                bestPositions.clear();
                bestPositions.add(candidate);
            }
            else if (totalScore == totalBestScore){
                bestPositions.add(candidate);
            }

        }

        int indexOfChosenRandomBestMove = random.nextInt(bestPositions.size());

        Position chosenRandomBestPosition = bestPositions.get(indexOfChosenRandomBestMove);

        return new Move(color, chosenRandomBestPosition);
    }

}