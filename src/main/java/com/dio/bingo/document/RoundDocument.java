package com.dio.bingo.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "rounds")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoundDocument {

    @Id
    private String id;

    private String name;

    @Builder.Default
    private List<DrawnNumber> drawnNumbers = new ArrayList<>();

    @Builder.Default
    private List<String> cardIds = new ArrayList<>();

    @Builder.Default
    private List<String> playerIds = new ArrayList<>();

    private RoundStatus status = RoundStatus.WAITING_CARDS;

    private String winnerCardId;
    private String winnerPlayerId;

    @CreatedDate
    private LocalDateTime createdAt;

    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DrawnNumber {
        private int number;
        private LocalDateTime drawnAt;
    }

    public enum RoundStatus {
        WAITING_CARDS,
        IN_PROGRESS,
        FINISHED
    }
}