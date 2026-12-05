package com.example.gomoku.Match;

import com.example.gomoku.AI.Difficulty;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.UsersAuthAndStatistics.User;

import java.time.Duration;

public class ComputerMatch extends Match {
    public ComputerMatch(Duration timePerRound, boolean isRated, User user, ColorType userColor, ColorType computerColor, Difficulty difficulty, SpectateManager sM) {
        super(timePerRound, isRated, sM);

        HumanPlayer humanPlayer = new HumanPlayer(userColor, user);
        addPlayer(humanPlayer);

        ComputerPlayer computerPlayer = new ComputerPlayer(computerColor, difficulty);
        addPlayer(computerPlayer);
    }

    @Override
    protected int applyRatings(MatchResult result) {
          return 0; // mecz z kompterem nie zmienia ratingu
    }

    @Override
    protected void afterMove() {
        if (getStatus() != MatchStatus.InProgress){
            return;
        }

        Player currentPlayer = getCurrentPlayer();

        if (currentPlayer instanceof ComputerPlayer computerPlayer){
            Move move = computerPlayer.chooseMove(getBoard());
            submitMove(computerPlayer, move);
        }

    }
}