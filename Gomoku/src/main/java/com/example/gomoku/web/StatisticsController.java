package com.example.gomoku.web;

import com.example.gomoku.dto.MatchRecordResponse;
import com.example.gomoku.dto.StatisticsResponse;
import com.example.gomoku.services.StatisticsServiceInterface;
import com.example.gomoku.services.impl.StatisticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    private final StatisticsServiceInterface statisticsService;

    public StatisticsController(StatisticsServiceInterface statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("{nickname}")
    public ResponseEntity<StatisticsResponse> getStatistics(@PathVariable String nickname) {
        StatisticsResponse statisticsResponse = statisticsService.getStatisticsByNickname(nickname);

        return ResponseEntity.ok(statisticsResponse);
    }

    @GetMapping("/top/")
    public ResponseEntity<List<StatisticsResponse>> getTopStatistics(@RequestParam(defaultValue =  "10") int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("Parametr n musi być większy od 0");
        }

        List <StatisticsResponse> statisticsResponses = statisticsService.getTopN(number);

        return ResponseEntity.ok(statisticsResponses);
    }

    @GetMapping("/{nickname}/history")
    public ResponseEntity<List<MatchRecordResponse>> getHistoryStatistics(@PathVariable String nickname,
                                                                          @RequestParam(defaultValue = "0") int page,
                                                                          @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(statisticsService.getMatchHistory(nickname, page, size));
    }
}
