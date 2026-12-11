package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;

public class MinMaxStrategy implements MoveStrategy {
    private Evaluator evaluator;

    public MinMaxStrategy(Evaluator evaluator) {
        this.evaluator = evaluator;
    }

    public Move chooseMove(Board board, ColorType color) {



        return null;
    }

    public int negamaxWithAlphaBetaPruning(Position position, int alpha, int beta){

        return 0;
    }

}