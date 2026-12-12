import com.example.gomoku.AI.*;
import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MinMaxStrategyTest {
    @Test
    public void hardDifficultyComputerWins(){
        Evaluator evaluator = new Evaluator();
        MinMaxStrategy minMaxStrategy = new MinMaxStrategy(evaluator);

        Board board = new Board(1000);

        board.placeMove(new Move(ColorType.White, new Position(5, 5)));
        board.placeMove(new Move(ColorType.White, new Position(5, 6)));
        board.placeMove(new Move(ColorType.White, new Position(5, 7)));
        board.placeMove(new Move(ColorType.White, new Position(5, 8)));

        Move computerMove = minMaxStrategy.chooseMove(board, ColorType.White);

        assertTrue(computerMove.getPosition().equals(new Position(5, 9)) || computerMove.getPosition().equals(new Position(5, 4)));
        assertEquals(ColorType.White, computerMove.getColor());
    }

    @Test
    public void hardDifficultComputerDefendsFour(){
        Evaluator evaluator = new Evaluator();
        MinMaxStrategy minMaxStrategy = new MinMaxStrategy(evaluator);

        Board board = new Board(1000);

        board.placeMove(new Move(ColorType.Black, new Position(3, 2)));
        board.placeMove(new Move(ColorType.Black, new Position(3, 3)));
        board.placeMove(new Move(ColorType.Black, new Position(3, 4)));
        board.placeMove(new Move(ColorType.Black, new Position(3, 5)));

        Move computerMove = minMaxStrategy.chooseMove(board, ColorType.White);

        assertTrue(computerMove.getPosition().equals(new Position(3, 6)) || computerMove.getPosition().equals(new Position(3,1)));
        assertEquals(ColorType.White, computerMove.getColor());
    }

    @Test
    void simulateGamesMediumVsHard(){
        Evaluator evaluator = new Evaluator();

        MoveStrategy medium = new RandomStrategy();
        MoveStrategy hard = new HeuristicsStrategy(evaluator);

        int amountOfGames = 10;

        int mediumWins = 0;
        int hardWins = 0;
        int draws = 0;

        for (int i = 0; i < amountOfGames; i++) {
            Map<Position, ColorType> movesInGame = new LinkedHashMap<>();
            Board board = new Board(1000);

            MoveStrategy blackStrategy = null;
            MoveStrategy whiteStrategy = null;

            if (i % 2 == 0){
                blackStrategy = medium;
                whiteStrategy = hard;
            }
            else {
                blackStrategy = hard;
                whiteStrategy = medium;
            }

            ColorType currentColor = ColorType.Black;

            while (!board.isFull()){
                MoveStrategy currentStrategy;

                if (currentColor == ColorType.Black){
                    currentStrategy = blackStrategy;
                }
                else {
                    currentStrategy = whiteStrategy;
                }

                Move move = currentStrategy.chooseMove(board, currentColor);

                board.placeMove(move);

                movesInGame.put(move.getPosition(), currentColor);

                if (board.hasFiveInRow(move)){
                    if (currentStrategy == medium){
                        mediumWins++;
                    }
                    else {
                        hardWins++;
                    }

                    if (blackStrategy == medium){
                        System.out.println("medium = czarny kolor, hard = biały kolor");
                    }
                    else {
                        System.out.println("medium = biały kolor, hard = czarny kolor");
                    }

                    for (Map.Entry<Position, ColorType> entry : movesInGame.entrySet()){
                        System.out.println(entry.getKey() + " " + entry.getValue() + " w grze numer " + i);
                    }
                    break;
                }

                if (currentColor == ColorType.Black){
                    currentColor = ColorType.White;
                }
                else {
                    currentColor = ColorType.Black;
                }


            }

        }

        System.out.println(mediumWins + " " + hardWins + " " + draws);
        assertTrue(hardWins > mediumWins);
    }

}
