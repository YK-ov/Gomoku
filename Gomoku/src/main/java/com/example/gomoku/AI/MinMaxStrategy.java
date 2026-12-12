package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;

import java.util.*;

public class MinMaxStrategy implements MoveStrategy {
    private Evaluator evaluator;
    private final int infinity = 1000000000;
    private final int negativeInfinity = -1000000000;

    public MinMaxStrategy(Evaluator evaluator) {
        this.evaluator = evaluator;
    }

    public Move chooseMove(Board board, ColorType color) {
        Board copyBoard = board.copy();
        int depth = 3;

        ColorType opponentColor = null;

        if (color == ColorType.White) {
            opponentColor = ColorType.Black;
        }
        else {
            opponentColor = ColorType.White;
        }

        Set<Position> candidates = board.getCandidatesPositions(2);

        Position winPosition = board.findFifthPosition(candidates, color);

        if (winPosition != null) {
            return new Move(color, winPosition);
        }

        Position defendPosition = board.findFifthPosition(candidates, opponentColor);

        if (defendPosition != null) {
            return new Move(color, defendPosition);
        }

        List<Position> bestPositions = sortBestCurrentPositions(board, color);

        Position bestPosition = bestPositions.get(0);

        int alpha = negativeInfinity;

        for (Position position : bestPositions) {
            Move currentMove = new Move(color, position);
            int t;

            copyBoard.placeMove(currentMove);

            try {
                t = -negamaxWithAlphaBetaPruning(copyBoard, opponentColor, color, currentMove, depth - 1, negativeInfinity, -alpha);
            }
            finally {
                copyBoard.undoMove(currentMove);
            }

            if (t > alpha){
                alpha = t;
                bestPosition = position;
            }

        }

        return new Move (color, bestPosition);
    }

    public List<Position> sortBestCurrentPositions(Board board, ColorType color) {
        ColorType opponentColor = null;

        double defenseWeight = 0.85;

        if (color == ColorType.White){
            opponentColor = ColorType.Black;
        }
        else {
            opponentColor = ColorType.White;
        }

        Set<Position> candidates = board.getCandidatesPositions(2);

        int attackScore = 0;
        int defenseScore = 0;

        Map<Position, Double> scores = new HashMap<>();

        for (Position candidate : candidates){
            attackScore = evaluator.scorePosition(board, candidate, color);

            if (attackScore >= evaluator.getMaxScore()){
                List<Position> winningMove = new ArrayList<>();
                winningMove.add(candidate);
                return winningMove;
            }

            defenseScore = evaluator.scorePosition(board, candidate, opponentColor);

            double totalScore = attackScore + defenseScore * defenseWeight;

            scores.put(candidate, totalScore);
        }

        List<Position> sortedPositions = new ArrayList<>(scores.keySet());

        sortedPositions.sort((a,b) -> Double.compare(scores.get(b), scores.get(a)));

        int totalMaxMoves = 20;

        if (sortedPositions.size() > totalMaxMoves){
            return sortedPositions.subList(0, totalMaxMoves);
        }

        return sortedPositions;
    }



    public int negamaxWithAlphaBetaPruning(Board board, ColorType currentPlayer, ColorType opponentPlayer, Move lastMove, int depth, int alpha, int beta) {
        if (lastMove != null && board.hasFiveInRow(lastMove)){
            return -evaluator.getMaxScore();
        }

        if (depth == 0){
            return evaluator.evaluate(board, currentPlayer);
        }

        List<Position> moves = sortBestCurrentPositions(board, currentPlayer);

        int d = moves.size();

        if (d == 0){
            return 0;
        }

        if (board.isFull()){
            return 0;
        }

        int m = alpha;

        for (int i = 0; i < d; i++){
            Move move = new Move(currentPlayer, moves.get(i));
            int t;

            board.placeMove(move);

            try {
                t = -negamaxWithAlphaBetaPruning(board, opponentPlayer, currentPlayer, move, depth -1, -beta, -m);
            }
            finally {
                board.undoMove(move);
            }

            if (t > m){
                m = t;
            }

            if (m >= beta){
                break;
            }
        }

        return m;
    }

}