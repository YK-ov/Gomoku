import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.UsersAuthAndStatistics.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RatingCalculatorTest {
    private User whiteAccount;
    private User blackAccount;
    private Statistics whiteAccountStatistics;
    private Statistics blackAccountStatistics;
    private RatingCalculator ratingCalculator;

    @BeforeEach
    void setUp(){
        whiteAccount = new User("firstUser", "password");

        blackAccount = new User("secondUser", "password");

        Leaderboard leaderboard = new Leaderboard();

        whiteAccountStatistics = new Statistics(whiteAccount);
        blackAccountStatistics = new Statistics(blackAccount);

        whiteAccountStatistics.setRating(1500);
        blackAccountStatistics.setRating(1600);

        leaderboard.addStatistics(whiteAccountStatistics);
        leaderboard.addStatistics(blackAccountStatistics);


        int kFactor = 32;

        ratingCalculator = new RatingCalculator(kFactor, leaderboard);
    }

    @Test
    void whiteWon(){
        int change = ratingCalculator.updateRatings(whiteAccount, blackAccount, MatchResult.WhiteWon);

        assertEquals(20, change);
        assertEquals(1520, whiteAccountStatistics.getRating());
        assertEquals(1580, blackAccountStatistics.getRating());
    }

    @Test
    void blackWon(){
        int change = ratingCalculator.updateRatings(whiteAccount, blackAccount, MatchResult.BlackWon);

        assertEquals(-12, change);
        assertEquals(1488, whiteAccountStatistics.getRating());
        assertEquals(1612, blackAccountStatistics.getRating());
    }

    @Test
    void draw(){
        int change = ratingCalculator.updateRatings(whiteAccount, blackAccount, MatchResult.Draw);

        assertEquals(4, change);
        assertEquals(1504, whiteAccountStatistics.getRating());
        assertEquals(1596, blackAccountStatistics.getRating());
    }


}
