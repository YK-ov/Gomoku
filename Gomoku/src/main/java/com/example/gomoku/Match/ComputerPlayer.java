package com.example.gomoku.Match;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.AI.*;

import lombok.*;

@Getter
@Setter

public class ComputerPlayer extends Player {
    private Difficulty difficulty;
    private MoveStrategy strategy;

    public ComputerPlayer(ColorType color, Difficulty difficulty) {
        super(color);

        this.difficulty = difficulty;
        addStrategyBasedOnDifficulty();
    }

    public Move chooseMove(Board board) {
        return strategy.chooseMove(board, super.getColor());
    }

    private void addStrategyBasedOnDifficulty() {
        Evaluator evaluator = new Evaluator();

        if (difficulty == Difficulty.Easy){
            this.strategy = new RandomStrategy();
        }
        else if (difficulty == Difficulty.Medium){
            this.strategy = new HeuristicsStrategy(evaluator);
        }
        else if (difficulty == Difficulty.Hard){
            this.strategy = new MinMaxStrategy(evaluator);
        }
    }

    @Override
    public String displayName() {
        String difficultyLabel = null;

        if (difficulty == Difficulty.Easy){
            difficultyLabel = "łatwy";
        }
        else if (difficulty == Difficulty.Medium){
            difficultyLabel = "średni";
        }
        else if (difficulty == Difficulty.Hard){
            difficultyLabel = "trudny";
        }

        return "Komputer (" + difficultyLabel + ")";
    }
}