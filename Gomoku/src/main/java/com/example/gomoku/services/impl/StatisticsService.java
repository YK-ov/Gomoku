package com.example.gomoku.services.impl;

import com.example.gomoku.GameCore.ColorType;
import com.example.gomoku.GameCore.MatchResult;
import com.example.gomoku.Match.Match;
import com.example.gomoku.UsersAuthAndStatistics.*;
import com.example.gomoku.repositories.AccountRepository;
import com.example.gomoku.repositories.MatchRecordRepository;
import com.example.gomoku.repositories.StatisticsRepository;
import com.example.gomoku.services.StatisticsServiceInterface;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StatisticsService implements StatisticsServiceInterface {
    private final StatisticsRepository statisticsRepository;
    private final Leaderboard leaderboard;
    private final MatchRecordRepository matchRecordRepository;
    private final AccountRepository accountRepository;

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
        leaderboard.getStatisticsList().clear();
        leaderboard.getStatisticsList().addAll(allStatistics);
        leaderboard.refresh();
    }

    @Transactional(readOnly = true)
    @Override
    public Statistics getStatisticsByNickname(String nickname) {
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

        if (foundStatistics.isEmpty()) {
            try {
                Statistics newStatistics = new Statistics(account.get());
                return statisticsRepository.save(newStatistics);
            } catch (DataIntegrityViolationException e) {
                Optional<Statistics> retryStatistics = statisticsRepository.findByAccountId(account.get().getId());
                if (retryStatistics.isPresent()) {
                    return retryStatistics.get();
                }
                throw e;
            }
        }

        return foundStatistics.get();
    }

    @Transactional(readOnly = true)
    @Override
    public List<Statistics> getTopN(int n) {
        return leaderboard.getTopN(n);
    }

    @Transactional(readOnly = true)
    @Override
    public List<MatchRecord> getMatchHistory(String nickname, int page, int size) {
        Optional<Account> account = accountRepository.findByNickName(nickname);

        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie ma w systemie");
        }

        if (!(account.get() instanceof User user)){
            throw new IllegalArgumentException("Konto o nicknamie " + nickname + " nie jest graczem");
        }

        return matchRecordRepository.findHistoryOf(user, page, size);
    }

    @Transactional
    @Override
    public void saveMatchResult(Match match, MatchResult result) {
        MatchRecord matchRecord = match.getMatchRecord();

        if (matchRecord == null) {
            return;
        }

        matchRecordRepository.save(matchRecord);

        User white = matchRecord.getWhite();
        User black = matchRecord.getBlack();

        if (white != null){
            applyResultToPlayer(white, result, ColorType.White, matchRecord.getRatingChangeWhite());
        }

        if (black != null){
            applyResultToPlayer(black, result, ColorType.Black, matchRecord.getRatingChangeBlack());
        }

        leaderboard.refresh();
    }

    @Transactional
    @Override
    public void applyResultToPlayer(User user, MatchResult result, ColorType color, int ratingChange) {
        Optional<Account> account = accountRepository.findByNickName(user.getNickName());
        if (account.isEmpty()){
            throw new IllegalArgumentException("Konto o nicknamie " + user.getNickName() + " nie ma w systemie");
        }

        if (!account.get().canLogin()) {
            throw new IllegalArgumentException("Zablokowany gracz nie otrzymuje rating");
        }

        Optional<Statistics> foundStatistics = statisticsRepository.findByAccountId(account.get().getId());

        if (foundStatistics.isEmpty()) {
            Statistics newStatistics = new Statistics();

            statisticsRepository.save(new Statistics(account.get()));
        }

        if (result == MatchResult.Draw){
            foundStatistics.get().recordDraw(ratingChange);
        }
        else if (result == MatchResult.WhiteWon && color == ColorType.White){
            foundStatistics.get().recordWin(ratingChange);
        }
        else if (result == MatchResult.BlackWon && color == ColorType.Black){
            foundStatistics.get().recordWin(ratingChange);
        }
        else if (result == MatchResult.WhiteWon && color == ColorType.Black){
            foundStatistics.get().recordLoss(ratingChange);
        }
        else if (result == MatchResult.BlackWon && color == ColorType.White){
            foundStatistics.get().recordLoss(ratingChange);
        }

        statisticsRepository.save(foundStatistics.get());

        if (leaderboard.getStatisticsOf(user) == null){
            leaderboard.getStatisticsList().add(foundStatistics.get());
        }

    }
}
