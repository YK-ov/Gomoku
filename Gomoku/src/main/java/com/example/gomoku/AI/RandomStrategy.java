package com.example.gomoku.AI;

import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;

import java.util.*;
import java.util.stream.Collectors;

public class RandomStrategy implements MoveStrategy {
    public Move chooseMove(Board board, ColorType color) {
        Map<Position, ColorType> stones = board.getStones();

        for (Map.Entry<Position, ColorType> entry : stones.entrySet()) {
            Position p = entry.getKey();
            ColorType currentColor = entry.getValue();



        }

        return null;
    }

    public Position fourLineOpenDanger(Board board, ColorType color) {
        Map<Position, ColorType> sortedByXAndColor = new LinkedHashMap<>();

        sortedByXAndColor = board.getStones().entrySet().stream()
                .sorted(Comparator.comparingInt((Map.Entry<Position, ColorType> e) -> e.getKey().getXCoordinate())
                        .thenComparing(Map.Entry::getValue)).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));


        int sameXLineCounter = 0;
        int lastX = 0;
        int lastY = 0;
        int i = 0;

        List<Position> fourLineList = new ArrayList<>();

        for (Map.Entry<Position, ColorType> entry : sortedByXAndColor.entrySet()) {
            Position currentPosition = entry.getKey();
            ColorType currentColor = entry.getValue();

            if (i == 0){
                i++;

                lastX = currentPosition.getXCoordinate();
                lastY = currentPosition.getYCoordinate();
            }

            if (currentPosition.getXCoordinate() == lastX && currentColor != color && (currentPosition.getYCoordinate() - lastY == 1) || (currentPosition.getYCoordinate() - lastY == -1)){
                fourLineList.add(currentPosition);
                sameXLineCounter++;
            }
            else if (currentPosition.getXCoordinate() == lastX && currentColor != color && (currentPosition.getYCoordinate() - lastY != 1) || (currentPosition.getYCoordinate() - lastY != -1)){
                fourLineList.clear();

                lastY = currentPosition.getYCoordinate();
            }
            else if (currentPosition.getXCoordinate() != lastX && currentColor != color){
                if (sameXLineCounter <= 4){
                    fourLineList.clear();
                }
                else {
                    break;
                }


                lastX = currentPosition.getXCoordinate();
            }

        }

        boolean dangerFromBothSides = false;
        boolean dangerFromUnder = false;
        boolean dangerFromUp = false;

        Position positionBelow = new Position(fourLineList.get(0).getXCoordinate(), fourLineList.get(0).getYCoordinate() - 1);
        Position positionUp = new Position(fourLineList.getLast().getXCoordinate(), fourLineList.getLast().getYCoordinate() + 1);

        if (board.isEmptyCell(positionBelow, color)){
            dangerFromUnder = true;
        }

        if (board.isEmptyCell(positionUp, color)){
            dangerFromUp = true;
        }

        if (dangerFromUnder && dangerFromUp){
            dangerFromBothSides = true;
        }

        Random random = new Random();
        random.setSeed(System.currentTimeMillis());
        int randomNumber = random.nextInt(10);

        if (dangerFromBothSides){
            if (randomNumber <= 5){
                return positionBelow;
            }
            else {
                return positionUp;
            }
        }

        if (dangerFromUnder){
            if (randomNumber <= 6){
                return positionBelow;
            }
            else {
                return null;
            }
        }

        if (dangerFromUp){
            if (randomNumber <= 6){
                return positionUp;
            }
            else {
                return null;
            }
        }



        return null;
    }

}