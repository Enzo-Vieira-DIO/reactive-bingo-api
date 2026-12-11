package com.dio.bingo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoundResponse {

    private String id;
    private String name;
    private RoundStatus status;
    private List<DrawnNumberResponse> drawnNumbers;
    private List<String> cardIds;
    private List<String> playerIds;
    private String winnerCardId;
    private String winnerPlayerId;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DrawnNumberResponse {
        private int number;
        private LocalDateTime drawnAt;
    }

    public enum RoundStatus {
        WAITING_CARDS,
        IN_PROGRESS,
        FINISHED
    }
}