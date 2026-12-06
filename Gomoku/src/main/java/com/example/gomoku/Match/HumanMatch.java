package com.example.gomoku.Match;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.UsersAuthAndStatistics.RatingCalculator;
import com.example.gomoku.UsersAuthAndStatistics.User;

import java.time.Duration;

public class HumanMatch extends Match {
    private final RatingCalculator ratingCalculator;

    public HumanMatch(Duration timePerRound, boolean isRated, User firstUser, User secondUser, ColorType firstColor, ColorType secondColor, SpectateManager sM, RatingCalculator rT) {
        super(timePerRound, isRated, sM);

        if (firstColor == secondColor){
            throw new IllegalArgumentException("Kolory graczy powinne być rózne");
        }

        HumanPlayer firstPlayer = new HumanPlayer(firstColor, firstUser);
        HumanPlayer secondPlayer = new HumanPlayer(secondColor, secondUser);

        addPlayer(firstPlayer);
        addPlayer(secondPlayer);

        this.ratingCalculator = rT;
    }

    @Override
    protected int applyRatings(MatchResult result) {
        User whiteUser = null;
        User blackUser = null;

        for (Player player: getPlayersInMatch()){
            if (player.getColor() == ColorType.White){
                whiteUser = ((HumanPlayer) player).getUser();
            }
            else if (player.getColor() == ColorType.Black){
                blackUser = ((HumanPlayer) player).getUser();
            }
        }

        return ratingCalculator.updateRatings(whiteUser, blackUser, result);
    }

    @Override
    protected void afterMove() {
        // afterMove() sluzy wylacznie do klasy ComputerMatch
    }

}