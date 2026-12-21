package com.example.gomoku.Match;

import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.GameCore.Move;
import com.example.gomoku.UsersAuthAndStatistics.Admin;
import com.example.gomoku.UsersAuthAndStatistics.User;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Component
public class SpectateManager implements MatchListener{
    private Map<String, Map<Admin, MatchListener>> spectators;

    private Map<String, Match> activeMatches;

    private static final Logger LOGGER = Logger.getLogger(SpectateManager.class.getName());  // nie ma na diagramie, szczegol implementacyjny

    public SpectateManager() {
        this.spectators = new ConcurrentHashMap<>();
        this.activeMatches = new ConcurrentHashMap<>();
    }

    public void registerMatch(Match match) {
        spectators.putIfAbsent(match.getMatchId(), new ConcurrentHashMap<>());  // ConcurrentHashMap bo bezpieczna wersja dla wielu watkow, wielu watkow beda mogly robic operacje na mapie
        activeMatches.put(match.getMatchId(), match);
        match.addListener(this);
    }

    public void spectate(Admin admin, String matchId, MatchListener listener) {
        Map<Admin, MatchListener> watchers = spectators.get(matchId);
        if (watchers == null) {
            throw new IllegalArgumentException("Brak partii o id " + matchId);
        }
        watchers.put(admin, listener);
    }

    public void stopSpectating(Admin admin, String matchId) {
        if (admin == null){
            throw new IllegalStateException("Operacja jest dostępna tylko administratorowi");
        }

        Map<Admin, MatchListener> watchers = spectators.get(matchId);
        if (watchers != null) {
            watchers.remove(admin);
        }

    }

    @Override
    public void onMoveMade(Match match, Move move) {
        Map<Admin, MatchListener> watchers = spectators.get(match.getMatchId());

        if (watchers != null) {
            for (MatchListener listener : watchers.values()) {
                try {
                    listener.onMoveMade(match, move);
                } catch (Exception e) {
                    LOGGER.severe("Listener rzucił wyjątek podczas partii" + match.getMatchId() + e);
                }
            }
        }
    }

    @Override
    public void onStatusChanged(Match match, MatchStatus status) {
        Map<Admin, MatchListener> watchers = spectators.get(match.getMatchId());

        if (watchers != null) {
            for (MatchListener listener : spectators.get(match.getMatchId()).values()) {
                try {
                    listener.onStatusChanged(match, status);
                } catch (Exception e) {
                    LOGGER.severe("Listener rzucił wyjątek podczas partii" + match.getMatchId() + e);
                }
            }
        }
    }

    @Override
    public void onMatchFinished(Match match, MatchResult result) {
        Map<Admin, MatchListener> watchers = spectators.get(match.getMatchId());

        if (watchers != null) {
            for (MatchListener listener : watchers.values()) {
                try {
                    listener.onMatchFinished(match, result);
                } catch (Exception e) {
                    LOGGER.severe("Listener rzucił wyjątek podczas partii" + match.getMatchId() + e);
                }
            }
        }

        activeMatches.remove(match.getMatchId());
        spectators.remove(match.getMatchId());
    }

    public List<Match> getActiveMatches(Admin admin) {
        if (admin == null) {
            throw new IllegalArgumentException("Operacja jest dostępna tylko administratorowi");
        }

        return List.copyOf(activeMatches.values());
    }

    public List<Match> getAllMatches() {
        return List.copyOf(activeMatches.values());
    }

    public Match getMatchOfUser(Admin admin, User user) {
        if (admin == null || user == null) {
            throw new IllegalArgumentException("Nie znaleziono administratora lub użytkownika");
        }

        Match foundMatch = null;

        for (Match match : activeMatches.values()) {
            if (Objects.equals(match.whitePlayerNickname(), user.getNickName()) ||
                    Objects.equals(match.blackPlayerNickname(), user.getNickName())){
                foundMatch = match;

                return foundMatch;
            }
        }

        return foundMatch;
    }

    public Match getMatchByNickname(String nickname) {
        for (Match match : activeMatches.values()) {
            for (Player player : match.getPlayersInMatch()){
                if (player instanceof HumanPlayer humanPlayer){
                    if (humanPlayer.displayName().equals(nickname)){
                        return match;
                    }
                }
            }
        }

        return null;
    }

    public Match getMatchById(String matchId) {
        return activeMatches.get(matchId);
    }

}