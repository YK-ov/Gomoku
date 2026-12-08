import com.example.gomoku.AI.RandomStrategy;
import com.example.gomoku.GameCore.Board;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RandomStrategyTest {
    @Test
    public void easyDifficultyComputerWins() {
        RandomStrategy randomStrategy = new RandomStrategy();

        Board board = new Board(1000);

        Position firstPosition = new Position(0, 0);
        Position secondPosition = new Position(0, 1);
        Position thirdPosition = new Position(0, 2);
        Position fourthPosition = new Position(0, 3);

        Move firstMove = new Move(ColorType.White, firstPosition);
        Move secondMove = new Move(ColorType.White, secondPosition);
        Move thirdMove = new Move(ColorType.White, thirdPosition);
        Move fourthMove = new Move(ColorType.White, fourthPosition);

        board.placeMove(firstMove);
        board.placeMove(secondMove);
        board.placeMove(thirdMove);
        board.placeMove(fourthMove);

        Move computerMove = randomStrategy.chooseMove(board, ColorType.White);

        assertEquals(new Position(0,4), computerMove.getPosition());
        assertEquals(ColorType.White, computerMove.getColor());
    }

    @Test
    public void easyDifficultyComputerFirstMove(){
        RandomStrategy randomStrategy = new RandomStrategy();

        Board board = new Board(1000);

        Move computerMove = randomStrategy.chooseMove(board, ColorType.Black);

        assertEquals(new Position(500, 500), computerMove.getPosition());
        assertEquals(ColorType.Black, computerMove.getColor());
        assertEquals(0, board.getStones().size());
    }


}
