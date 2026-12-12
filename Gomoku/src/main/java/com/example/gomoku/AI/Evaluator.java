package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Position;

import java.util.LinkedHashMap;
import java.util.Map;

public class Evaluator {
    private Map<String, Integer> patterns = new LinkedHashMap<>();
    private final int maxScore = 1000000;

    public Evaluator() {
        patterns.put("XXXXX", maxScore);

        patterns.put("_XXXX_", 10000);

        String four = "XXXX_";

        for (int i = 0; i < four.length(); i++){
            String toRotate = four.substring(i) + four.substring(0, i);

            patterns.put(toRotate, 5000);
        }

        patterns.put("__XXX__", 2000);
        patterns.put("_XXX__", 1000);
        patterns.put("__XXX_", 1000);
        patterns.put("_XX_X_", 1000);
        patterns.put("_X_XX_", 1000);

        patterns.put("XXX_", 100);
        patterns.put("_XXX", 100);
        patterns.put("XX_X", 100);
        patterns.put("X_XX", 100);

        patterns.put("__XX__", 50);
        patterns.put("_XX_", 10);
        patterns.put("_X_X_", 10);

        patterns.put("XX_", 1);
        patterns.put("_XX", 1);
    }

    public String buildPatternLine(Board board, Position candidatePosition, ColorType color, int xDirection, int yDirection) {

        StringBuilder patternLine = new StringBuilder();

        for (int i = -4; i <= 4; i++){
            Position currentPosition = new Position(candidatePosition.getXCoordinate() + i * xDirection, candidatePosition.getYCoordinate() + i * yDirection);

            if (i == 0){
                patternLine.append("X");
            }
            else if (board.getColorAt(currentPosition) == color){
                patternLine.append("X");
            }
            else if (board.isEmpty(currentPosition)){
                patternLine.append("_");
            }
            else {
                patternLine.append("O");
            }
        }

        return patternLine.toString();
    }

    public int scorePosition(Board board, Position candidate, ColorType color) {
        int total = 0;

        int straightValue = compareWithPattern(buildPatternLine(board, candidate, color, 1, 0));
        int verticalValue = compareWithPattern(buildPatternLine(board, candidate, color, 0, 1));
        int firstDiagonalValue = compareWithPattern(buildPatternLine(board, candidate, color, 1, 1));
        int secondDiagonalValue = compareWithPattern(buildPatternLine(board, candidate, color, 1, -1));

        total = straightValue + verticalValue + firstDiagonalValue + secondDiagonalValue;

        return total;
    }

    public int compareWithPattern(String patternLine){
        int center = patternLine.length() / 2;

        for (Map.Entry<String, Integer> entry : patterns.entrySet()) {
            String currentPattern = entry.getKey();

            for (int i = 0; i + currentPattern.length() <= patternLine.length(); i++){
                if (i <= center && center < i + currentPattern.length() && patternLine.startsWith(currentPattern, i)){
                    return entry.getValue();
                }

            }
        }

        return 0;
    }

    public int evaluate(Board board, ColorType color) {
        Map<Position, ColorType> stones = board.getStones();

        ColorType opponentColor = null;

        if (color == ColorType.White){
            opponentColor = ColorType.Black;
        }
        else {
            opponentColor = ColorType.White;
        }

        int firstPlayerTotalScore = 0;
        int secondPlayerTotalScore = 0;


        for (Map.Entry<Position, ColorType> entry : stones.entrySet()){
            Position currentPosition = entry.getKey();

            int currentPositionScoreComputer = 0;
            int currentPositionScorePlayer = 0;

            if (entry.getValue() == color){
                currentPositionScoreComputer = scorePosition(board, currentPosition, color);
            }
            else {
                currentPositionScorePlayer = scorePosition(board, currentPosition, opponentColor);
            }

            firstPlayerTotalScore += currentPositionScoreComputer;
            secondPlayerTotalScore += currentPositionScorePlayer;
        }

        return firstPlayerTotalScore - secondPlayerTotalScore;
    }

    public int getMaxScore() {
        return maxScore;
    }
}
