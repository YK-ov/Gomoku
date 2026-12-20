package com.example.gomoku.UsersAuthAndStatistics;

import com.example.gomoku.GameCore.MatchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class RatingCalculator {
    private int kFactor;
    private Leaderboard leaderboard;

    public RatingCalculator(@Value("${gomoku.rating.k-factor:32}") int kFactor, Leaderboard leaderboard) {
        this.kFactor = kFactor;
        this.leaderboard = leaderboard;
    }

    public int updateRatings(Account whiteAccount, Account blackAccount, MatchResult result) {
        if (result == MatchResult.NoResult) {
            return 0;
        }

        int Row = leaderboard.getStatisticsOf(whiteAccount).getRating();
        int Rob = leaderboard.getStatisticsOf(blackAccount).getRating();

        double Dw = Row - Rob;

        double Pw = 1 / (1 + Math.pow(10, (-Dw/400)));

        double Db = Rob - Row;

        double Pb = 1 - Pw;

        int Rnw = 0;
        int Rnb = 0;

        if (result == MatchResult.Draw){
            double RnwDouble = Row + kFactor * (0.5 - Pw);
            Rnw = (int) Math.round(RnwDouble);

            double RnbDouble = Rob + kFactor * (0.5 - Pb);
            Rnb = (int) Math.round(RnbDouble);
        }
        else if (result == MatchResult.WhiteWon){
            double RnwDouble = Row + kFactor * (1 - Pw);
            Rnw = (int) Math.round(RnwDouble);

            double RnbDouble = Rob + kFactor * (0 - Pb);
            Rnb = (int) Math.round(RnbDouble);
        }
        else if (result == MatchResult.BlackWon){
            double RnwDouble = Row + kFactor * (0 - Pw);
            Rnw = (int) Math.round(RnwDouble);

            double RnbDouble = Rob + kFactor * (1 - Pb);
            Rnb = (int) Math.round(RnbDouble);
        }

        int change = Rnw - Row;

        Statistics whiteStatistics = leaderboard.getStatisticsOf(whiteAccount);
        Statistics blackStatistics = leaderboard.getStatisticsOf(blackAccount);

        if (result == MatchResult.WhiteWon){
            whiteStatistics.recordWin(change);
            blackStatistics.recordLoss(-change);
        }
        else if (result == MatchResult.BlackWon){
            whiteStatistics.recordLoss(change);
            blackStatistics.recordWin(-change);
        }
        else {
            whiteStatistics.recordDraw(change);
            blackStatistics.recordDraw(-change);
        }

        leaderboard.refresh();


        return change;
    }

}