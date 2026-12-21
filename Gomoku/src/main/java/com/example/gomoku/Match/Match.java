package com.example.gomoku.Match;

import com.example.gomoku.UsersAuthAndStatistics.MatchRecord;
import com.example.gomoku.UsersAuthAndStatistics.User;
import com.example.gomoku.GameCore.*;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

import lombok.*;

@Getter
@Setter

public abstract class Match {
    protected boolean isRated;

    private List<Player> playersInMatch;

    private volatile MatchStatus status = MatchStatus.NotStarted;

    private ColorType currentTurn;

    private List<Move> moveHistory;

    private List<MatchListener> listeners;

    private LocalDateTime startedAt;

    private LocalDateTime endedAt;

    private MatchEndReason endReason;

    private int maxMissedTurns = 3;

    private Board board;

    private Timer timer;

    private MatchResult result;

    private String matchId;

    private SpectateManager spectateManager;

    private MatchRecord matchRecord;

    private Player disconnectedPlayer;

    private Instant reconnectDeadline;

    private int missedWhiteTurns;

    private int missedBlackTurns;

    private static int BOARD_SIZE = 1000;

    private static final Logger LOGGER = Logger.getLogger(Match.class.getName());  // nie ma na diagramie, szczegol implementacyjny

    public Match(Duration timePerRound, boolean isRated, SpectateManager sMr) {
        this.board = new Board(BOARD_SIZE);
        this.playersInMatch = new CopyOnWriteArrayList<>();
        this.moveHistory = new ArrayList<>();
        this.listeners = new CopyOnWriteArrayList<>();

        this.timer = new Timer(timePerRound);
        this.isRated = isRated;
        this.spectateManager = sMr;
        this.matchId = UUID.randomUUID().toString();
    }

    public synchronized MoveResult submitMove(Player player, Move move) {
        checkTimer();

        if (status == MatchStatus.Finished || status == MatchStatus.Aborted) {
            return MoveResult.MatchOver;
        }

        if (status != MatchStatus.InProgress){
            return MoveResult.Illegal;
        }

        if (currentTurn != player.getColor()) {
            return MoveResult.NotYourTurn;
        }

        if (move.getColor() != player.getColor()){
            return MoveResult.Illegal;
        }

        if (!board.isValidMove(move)){
            return MoveResult.Illegal;
        }

        if (!board.isLegal(move)) {
            return MoveResult.Illegal;
        }

        timer.stop();
        board.placeMove(move);
        moveHistory.add(move);

        for (MatchListener listener : listeners) {
            try {
                listener.onMoveMade(this, move);
            } catch (Exception e) {
                LOGGER.severe("Listener rzucił wyjątek podczas partii " + matchId + e);
            }
        }

        if (board.hasFiveInRow(move)) {
            endReason = MatchEndReason.Normal;

            if (move.getColor() == ColorType.White){
                finish(MatchResult.WhiteWon);
            }
            else {
                finish(MatchResult.BlackWon);
            }

            return MoveResult.MatchOver;
        }

        if (board.isFull()){
            endReason = MatchEndReason.Normal;

            finish(MatchResult.Draw);
            return MoveResult.MatchOver;
        }

        switchTurn(player);
        timer.start();
        afterMove();

        return MoveResult.Accepted;
    }

    public synchronized void finish(MatchResult result) {
        if (status == MatchStatus.NotStarted || status == MatchStatus.Finished || status == MatchStatus.Aborted) {
            return;
        }

        endedAt = LocalDateTime.now();
        status = MatchStatus.Finished;

        this.result = result;

        if (endReason == null){
            if (result == MatchResult.NoResult){
                endReason = MatchEndReason.Kicked;
            }
            else {
                endReason = MatchEndReason.Normal;
            }
        }

        int ratingChange = 0;

        if (isRated && result != MatchResult.NoResult){
            try {
                ratingChange = applyRatings(result);
            } catch (Exception e) {
                LOGGER.severe("Błąd liczenia ratingu w partii " + matchId + e);
            }
        }

        User blackUser = null;
        User whiteUser = null;

        for (Player player : playersInMatch) {
            if (player instanceof HumanPlayer humanPlayer){
                if (humanPlayer.getColor() == ColorType.White){
                    whiteUser = humanPlayer.getUser();
                }
                else if (humanPlayer.getColor() == ColorType.Black){
                    blackUser = humanPlayer.getUser();
                }

            }
        }

        matchRecord = null;

        if (result == MatchResult.WhiteWon){
            matchRecord = new MatchRecord(matchId, whiteUser, blackUser, result, isRated, ratingChange, -ratingChange,
                    List.copyOf(moveHistory), startedAt, endedAt, endReason);
        }
        else if (result == MatchResult.BlackWon){
            matchRecord = new MatchRecord(matchId, whiteUser, blackUser, result, isRated, -ratingChange, ratingChange,
                    List.copyOf(moveHistory), startedAt, endedAt, endReason);
        }
        else if (result == MatchResult.Draw){
            matchRecord = new MatchRecord(matchId, whiteUser, blackUser, result, isRated, 0, 0,
                    List.copyOf(moveHistory), startedAt, endedAt, endReason);
        }
        else if (result == MatchResult.NoResult){
            matchRecord = new MatchRecord(matchId, whiteUser, blackUser, result, isRated, 0, 0,
                    List.copyOf(moveHistory), startedAt, endedAt, endReason);
        }

        for (MatchListener listener : listeners) {
            try {
                listener.onMatchFinished(this, result);
            } catch (Exception e) {
                LOGGER.severe("Listener rzucił wyjątek podczas partii " + matchId + e);
            }
        }

    }

    public void addListener(MatchListener listener) {
        listeners.add(listener);
    }

    public void removeListener(MatchListener listener) {
        listeners.remove(listener);
    }

    public synchronized void handleDisconnect(Player player) {
        if (status == MatchStatus.PausedByDisconnect){
            if (player != disconnectedPlayer){
                endReason = MatchEndReason.Disconnect;
                finish(MatchResult.NoResult);
            }
            return;
        }

        if (status != MatchStatus.InProgress){
            return;
        }

        disconnectedPlayer = player;

        Instant now = Instant.now();

        reconnectDeadline = now.plusSeconds(180);
        timer.stop();
        status = MatchStatus.PausedByDisconnect;

        for (MatchListener listener : listeners) {
            try {
                listener.onStatusChanged(this, MatchStatus.PausedByDisconnect);
            }
            catch (Exception e) {
                LOGGER.severe("Listener rzucił wyjątek podczas partii " + matchId + e);
            }
        }

    }

    public synchronized void handleReconnect(Player player) {
        checkTimer();

        if (status != MatchStatus.PausedByDisconnect || player != disconnectedPlayer){
            return;
        }

        disconnectedPlayer = null;
        reconnectDeadline = null;
        status = MatchStatus.InProgress;

        timer.resume();

        for (MatchListener listener : listeners) {
            try {
                listener.onStatusChanged(this, MatchStatus.InProgress);
            } catch (Exception e) {
                LOGGER.severe("Listener rzucił wyjątek podczas partii " + matchId + e);
            }
        }

        afterMove();
    }

    public synchronized void forfeit(Player player) {
        if (status == MatchStatus.NotStarted || status == MatchStatus.Aborted || status == MatchStatus.Finished){
            return;
        }

        if (player.getColor() == ColorType.White){
            endReason = MatchEndReason.Forfeit;
            finish(MatchResult.BlackWon);
        }
        else if (player.getColor() == ColorType.Black){
            endReason = MatchEndReason.Forfeit;
            finish(MatchResult.WhiteWon);
        }
    }

    public Player getCurrentPlayer() {
        for (Player player: playersInMatch) {
            if (player.getColor() == currentTurn){
                return player;
            }
        }

        return null;
    }

    public Player getPlayerByUser(User user) {
        for (Player player: playersInMatch) {
            if (player instanceof HumanPlayer humanPlayer && humanPlayer.getUser().equals(user)){
                return player;
            }
        }

        return null;
    }

    public String whitePlayerNickname(){
        Player whitePlayer = null;

        for (Player player: playersInMatch) {
            if (player.getColor() == ColorType.White){
                whitePlayer = player;
            }
        }

        if (whitePlayer == null){
            return "";
        }

        return whitePlayer.displayName();
    }

    public String blackPlayerNickname(){
        Player blackPlayer = null;

        for (Player player: playersInMatch) {
            if (player.getColor() == ColorType.Black){
                blackPlayer = player;
            }
        }

        if (blackPlayer == null){
            return "";
        }

        return blackPlayer.displayName();
    }

    public synchronized void switchTurn(Player player) {
        Player firstPlayer = playersInMatch.get(0);
        Player secondPlayer = playersInMatch.get(1);


        if (firstPlayer == player){
            timer.stop();
            currentTurn = secondPlayer.getColor();
        }
        else if (secondPlayer == player){
            timer.stop();
            currentTurn = firstPlayer.getColor();
        }

    }

    protected abstract int applyRatings(MatchResult result);

    protected abstract void afterMove();

    public synchronized void checkTimer() {
        if (status == MatchStatus.PausedByDisconnect){
            if (Instant.now().isAfter(reconnectDeadline)){
                endReason = MatchEndReason.Disconnect;

                if (disconnectedPlayer.getColor() == ColorType.White){
                    finish(MatchResult.BlackWon);
                }
                else {
                    finish(MatchResult.WhiteWon);
                }
            }
        }

        if (status != MatchStatus.InProgress || status == MatchStatus.Finished || status == MatchStatus.Aborted || !timer.isExpired()){
            return;
        }

        if (status == MatchStatus.InProgress){
            if (currentTurn == ColorType.White){
                missedWhiteTurns++;
            }
            else {
                missedBlackTurns++;
            }

            if (missedWhiteTurns >= maxMissedTurns){
                endReason = MatchEndReason.Timeout;

                finish(MatchResult.BlackWon);
            }
            else if (missedBlackTurns >= maxMissedTurns){
                endReason = MatchEndReason.Timeout;

                finish(MatchResult.WhiteWon);
            }
        }

        skipTurn();
    }

    public synchronized void skipTurn() {
        if (status != MatchStatus.InProgress){
            return;
        }

        timer.stop();
        switchTurn(getCurrentPlayer());
        timer.start();
        afterMove();
    }

    public Duration getTimeRemaining() {
        return timer.getRemaining();
    }

    public synchronized void start() {
        if (status != MatchStatus.NotStarted){
            throw new IllegalStateException("Partia juz się zaczełą");
        }

        if (playersInMatch.size() != 2){
            throw new IllegalStateException("Partia musi zawierać dwóch graczy");
        }

        startedAt = LocalDateTime.now();
        currentTurn = ColorType.Black;
        status = MatchStatus.InProgress;
        timer.start();
        spectateManager.registerMatch(this);

        for (MatchListener listener : listeners) {
            try {
                listener.onStatusChanged(this, MatchStatus.InProgress);
            } catch (Exception e){
                LOGGER.severe("Listener rzucił wyjątek podczas partii " + matchId + e);
            }
        }

        afterMove();
    }

    public synchronized void addPlayer(Player player) {
        if (status != MatchStatus.NotStarted){
            throw new IllegalStateException("Nie można dodać gracza do już trwającej partii");
        }

        if (playersInMatch.size() >= 2){
            throw new IllegalStateException("Partia ma już dwóch graczy");
        }

        playersInMatch.add(player);
    }

    public synchronized List<Move> getMoveHistory() {
        return List.copyOf(moveHistory);
    }

    public List<Player> getPlayersInMatch() {
        return List.copyOf(playersInMatch);
    }
}