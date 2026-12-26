package com.example.gomoku.services.impl;

import com.example.gomoku.AI.Difficulty;
import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.GameCore.Position;
import com.example.gomoku.LobbyAndChats.Lobby;
import com.example.gomoku.Match.*;
import com.example.gomoku.UsersAuthAndStatistics.Account;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.UsersAuthAndStatistics.UserActivity;
import com.example.gomoku.dto.MatchEventResponse;
import com.example.gomoku.dto.MatchResponse;
import com.example.gomoku.dto.MatchStartedResponse;
import com.example.gomoku.dto.MoveResponse;
import com.example.gomoku.services.MatchServiceInterface;
import com.example.gomoku.services.StatisticsServiceInterface;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.logging.Logger;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class MatchService implements MatchServiceInterface {
    private final Lobby lobby;
    private final SpectateManager spectateManager;
    private final ComputerMatchMaker computerMatchMaker;
    private final StatisticsServiceInterface statisticsService;
    private final SimpMessagingTemplate messagingTemplate;
    private static final Logger LOGGER = Logger.getLogger(MatchService.class.getName());

    public MatchService(Lobby lobby, SpectateManager spectateManager, ComputerMatchMaker computerMatchMaker, StatisticsServiceInterface statisticsService, SimpMessagingTemplate messagingTemplate) {
        this.lobby = lobby;
        this.spectateManager = spectateManager;
        this.computerMatchMaker = computerMatchMaker;
        this.statisticsService = statisticsService;
        this.messagingTemplate = messagingTemplate;
    }


    @Override
    public synchronized void startComputerMatch(String nickName, Difficulty difficulty, ColorType userColor) {
        Account account = lobby.getActiveAccountsBoard().getAccountByNickname(nickName);

        if (account == null) {
            throw new IllegalArgumentException("Nie znaleziono użytkownika o nicknamie " + nickName);
        }

        if (!(account instanceof User user)){
            throw new IllegalStateException("Tylko zwykły użytkownik może rozpocząć partię");
        }

        if (user.getActivity() != UserActivity.InLobby){
            throw new IllegalStateException("Nie jesteś w lobby");
        }

        Match match = computerMatchMaker.startComputerMatch(false, user, userColor, difficulty, spectateManager);

        launch(match);
    }

    @Override
    public void launch(Match match) {
        lobby.registerMatch(match);

        MatchListener matchListener = new MatchListener() {
            @Override
            public void onMoveMade(Match match, Move move) {
                MatchEventResponse event = new MatchEventResponse("MOVE", match.getMatchId(), move.getColor().toString(),
                        move.getPosition().getXCoordinate(), move.getPosition().getYCoordinate(), null, null);

                messagingTemplate.convertAndSend("/topic/match/" + match.getMatchId(), event);
            }

            @Override
            public void onStatusChanged(Match match, MatchStatus status) {
                MatchEventResponse event = new MatchEventResponse("STATUS", match.getMatchId(),
                        null, null, null, status.name(), null);
                messagingTemplate.convertAndSend("/topic/match/" + match.getMatchId(), event);
            }

            @Override
            public void onMatchFinished(Match match, MatchResult result) {
                MatchEventResponse event = new MatchEventResponse("FINISHED", match.getMatchId(),
                        null, null, null, MatchStatus.Finished.name(), result.name());
                messagingTemplate.convertAndSend("/topic/match/" + match.getMatchId(), event);

                for (Player player : match.getPlayersInMatch()) {
                    if (player instanceof HumanPlayer human) {
                        User user = human.getUser();
                        if (user.getActivity() == UserActivity.InMatch) {
                            user.setActivity(UserActivity.InLobby);
                        }
                    }
                }
                lobby.unregisterMatch(match);
                statisticsService.saveMatchResult(match, match.getResult());
            }
        };

        match.addListener(matchListener);

        match.start();

        MatchStartedResponse matchStartedResponse = new MatchStartedResponse(match.getMatchId(), match.whitePlayerNickname(),
                match.blackPlayerNickname());

        for (Player player : match.getPlayersInMatch()) {
            if (player instanceof HumanPlayer human) {
                human.getUser().setActivity(UserActivity.InMatch);
                messagingTemplate.convertAndSendToUser(human.getUser().getNickName(),
                        "/queue/match-started", matchStartedResponse);
            }
        }
    }

    @Override
    public MatchResponse getCurrentMatch(String nickName) {
        Match match = spectateManager.getMatchByNickname(nickName);

        if (match == null){
            return null;
        }

        synchronized (match) {
            List<MoveResponse> moves = new ArrayList<>();

            for (Move move : match.getMoveHistory()) {
                moves.add(new MoveResponse(move.getColor().name(),
                        move.getPosition().getXCoordinate(), move.getPosition().getYCoordinate()));
            }


            String currentTurn = null;

            if (match.getCurrentTurn() != null) {
                currentTurn = match.getCurrentTurn().toString();
            }

            return new MatchResponse(
                    match.getMatchId(),
                    match.whitePlayerNickname(),
                    match.blackPlayerNickname(),
                    match.isRated(),
                    match.getTimer().getTimerPerRound().toSeconds(),
                    match.getStatus().name(),
                    currentTurn,
                    moves,
                    match.getTimeRemaining().toSeconds());
        }
    }


    @Override
    public void submitMove(String nickName, String matchId, int x, int y) {
        Match match = spectateManager.getMatchById(matchId);

        if (match == null){
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        Player foundPlayer = null;

        for (Player player : match.getPlayersInMatch()) {
            if (player instanceof HumanPlayer human) {
                if (human.getUser().getNickName().equals(nickName)) {
                    foundPlayer = player;
                }
            }
        }

        if (foundPlayer == null) {
            throw new IllegalArgumentException("Użytkownik o nicknamie " + nickName + " nie uczestniczy w tej partii");
        }

        Move move = new Move(foundPlayer.getColor(), new Position(x, y));

        MoveResult moveResult = match.submitMove(foundPlayer, move);

        if (moveResult == MoveResult.NotYourTurn){
            throw new IllegalStateException("Nie twoja tura");
        }
        else if (moveResult == MoveResult.Illegal){
            throw new IllegalStateException("Niedozwolony ruch");
        }
    }

    @Override
    public void forfeit(String nickName, String matchId) {
        Match match = spectateManager.getMatchById(matchId);

        if (match == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }

        Player foundPlayer = null;

        for (Player player : match.getPlayersInMatch()) {
            if (player instanceof HumanPlayer human) {
                if (human.getUser().getNickName().equals(nickName)) {
                    foundPlayer = player;
                }
            }
        }

        if (foundPlayer == null) {
            throw new IllegalArgumentException("Użytkownik o nicknamie " + nickName + " nie uczestniczy w tej partii");
        }

        match.forfeit(foundPlayer);
    }

    @Override
    public void handleDisconnect(String nickName) {
        Match match = spectateManager.getMatchByNickname(nickName);

        if (match == null) {
            return;
        }

        Player foundPlayer = null;

        for (Player player : match.getPlayersInMatch()) {
            if (player instanceof HumanPlayer human) {
                if (human.getUser().getNickName().equals(nickName)) {
                    foundPlayer = player;
                }
            }
        }

        match.handleDisconnect(foundPlayer);
    }

    @Override
    public void handleReconnect(String nickName) {
        Match match = spectateManager.getMatchByNickname(nickName);

        if (match == null) {
            return;
        }

        Player foundPlayer = null;

        for (Player player : match.getPlayersInMatch()) {
            if (player instanceof HumanPlayer human) {
                if (human.getUser().getNickName().equals(nickName)) {
                    foundPlayer = player;
                }
            }
        }

        match.handleReconnect(foundPlayer);
    }

    @Scheduled(fixedDelay = 1000)
    @Override
    public void checkTimers() {
        for (Match match : spectateManager.getAllMatches()) {
            try {
                match.checkTimer();
            } catch (Exception e) {
                LOGGER.severe("Błąd sprawdzania czasu w partii " + match.getMatchId() + e);
            }
        }
    }

}
