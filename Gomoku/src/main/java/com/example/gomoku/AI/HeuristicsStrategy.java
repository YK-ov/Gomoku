package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;

import java.util.*;

public class HeuristicsStrategy implements MoveStrategy {
    private Map<String, Integer> patterns = new LinkedHashMap<>();

    public HeuristicsStrategy() {
        populatePatterns();
    }

    public Move chooseMove(Board board, ColorType color) {
        Set<Position> candidates = board.getCandidatesPositions(2);
        Map<Position, ColorType> stones = board.getStones();

        ColorType playerColor = null;

        if (color == ColorType.White){
            playerColor = ColorType.Black;
        }
        else {
            playerColor = ColorType.White;
        }


        for (Position candidate : candidates) {
            List<String> allLines = new ArrayList<>();

            String straightLinePatterns = buildPatternLine(board, candidate, color, 1, 0);
            String verticalPatterns = buildPatternLine(board, candidate, color, 0, 1);
            String firstDiagonalPatterns = buildPatternLine(board, candidate, color, 1, 1);
            String secondDiagonalPatterns = buildPatternLine(board, candidate, color, 1, -1);

            int totalValue = 0;

            int straightValue = compareWithPattern(straightLinePatterns);
            int verticalValue = compareWithPattern(verticalPatterns);
            int firstDiagonalValue = compareWithPattern(firstDiagonalPatterns);
            int secondDiagonalValue = compareWithPattern(secondDiagonalPatterns);

            totalValue = straightValue + verticalValue + firstDiagonalValue + secondDiagonalValue;





        }





        return null;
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

    public void populatePatterns(){
        patterns.put("XXXXX", 100000);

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

}