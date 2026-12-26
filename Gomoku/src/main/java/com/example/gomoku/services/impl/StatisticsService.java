package com.example.gomoku.services.impl;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.Match.Match;
import com.example.gomoku.UsersAuthAndStatistics.*;
import com.example.gomoku.dto.MatchRecordResponse;
import com.example.gomoku.dto.StatisticsResponse;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.repositories.MatchRecordRepository;
import com.example.gomoku.repositories.StatisticsRepository;
import com.example.gomoku.services.StatisticsServiceInterface;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StatisticsService implements StatisticsServiceInterface {
    private final StatisticsRepository statisticsRepository;
    private final Leaderboard leaderboard;
    private final MatchRecordRepository matchRecordRepository;
    private final AccountRepository accountRepository;
    private final int maxTop = 100;
    private final int maxPageSize = 50;

    public StatisticsService(StatisticsRepository statisticsRepository, Leaderboard leaderboard, MatchRecordRepository matchRecordRepository, AccountRepository accountRepository) {
        this.statisticsRepository = statisticsRepository;
        this.leaderboard = leaderboard;
        this.matchRecordRepository = matchRecordRepository;
        this.accountRepository = accountRepository;
    }


    @EventListener(ApplicationReadyEvent.class)
    @Override
    public void loadLeaderboard() {
        List<Statistics> allStatistics = statisticsRepository.findAll();

        leaderboard.replaceAll(allStatistics);
    }

    @Transactional(readOnly = true)
    @Override
    public StatisticsResponse getStatisticsByNickname(String nickname) {
        Optional<Account> account = accountRepository.findByNickName(nickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie ma w systemie");
        }

        if (!account.get().canLogin()) {
            throw new IllegalArgumentException("Zablokowane konto nie może przeglądać swoje statystyki");
        }

        if (!(account.get() instanceof User user)){
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie jest graczem");
        }

        Optional<Statistics> foundStatistics = statisticsRepository.findByAccountId(account.get().getId());

        if (foundStatistics.isEmpty()){
            throw new IllegalStateException("Brak statystyk gracza " + nickname);
        }

        return new StatisticsResponse(nickname, foundStatistics.get().getRating(), foundStatistics.get().getWins(),
                foundStatistics.get().getLosses(), foundStatistics.get().getDraws());
    }

    @Transactional(readOnly = true)
    @Override
    public List<StatisticsResponse> getTopN(int n) {
        if (n <= 0){
            throw new IllegalArgumentException("Liczba graczy musi być dodatnia");
        }

        int limit = Math.min(n, maxTop);

        List<StatisticsResponse> top = new ArrayList<>();

        for (Statistics statistics: leaderboard.getTopN(limit)){
            top.add(new StatisticsResponse(statistics.getAccount().getNickName(), statistics.getRating(), statistics.getWins(),
            statistics.getLosses(), statistics.getDraws()));
        }

        return top;
    }

    @Transactional(readOnly = true)
    @Override
    public List<MatchRecordResponse> getMatchHistory(String nickname, int page, int size) {
        if (page < 0 || size <= 0 || size > maxPageSize){
            throw new IllegalArgumentException("Niepoprwany numer lub rozmiar strony");
        }

        Optional<Account> account = accountRepository.findByNickName(nickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie ma w systemie");
        }

        if (!(account.get() instanceof User user)){
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie jest graczem");
        }

        List<MatchRecord> matchRecords = matchRecordRepository.findHistoryOf(user, page, size);
        List<MatchRecordResponse> matchRecordResponses = new ArrayList<>();

        for (MatchRecord matchRecord: matchRecords){
            MatchRecordResponse matchRecordResponse = new MatchRecordResponse(matchRecord.getMatchId(), matchRecord.getWhite().getNickName(),
                    matchRecord.getBlack().getNickName(), matchRecord.getResult().toString(), matchRecord.getRatingChangeWhite(),
                    matchRecord.getRatingChangeBlack(), matchRecord.getMoves().size(), matchRecord.getStartedAt(), matchRecord.getEndedAt(),
                    matchRecord.getEndReason().toString());

            matchRecordResponses.add(matchRecordResponse);
        }

        return matchRecordResponses;
    }

    @Transactional
    @Override
    public void saveMatchResult(Match match, MatchResult result) {
        MatchRecord matchRecord = match.getMatchRecord();

        if (matchRecord == null) {
            return;
        }

        matchRecordRepository.save(matchRecord);

        List<Statistics> snapshots = leaderboard.applyMatchResult(
                matchRecord.getWhite(), matchRecord.getBlack(), result,
                matchRecord.getRatingChangeWhite(), matchRecord.getRatingChangeBlack());

        for (Statistics statistics: snapshots){
            statisticsRepository.save(statistics);
        }

    }

}
