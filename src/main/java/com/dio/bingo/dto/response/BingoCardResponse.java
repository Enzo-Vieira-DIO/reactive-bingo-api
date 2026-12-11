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
public class BingoCardResponse {

    private String id;
    private String playerId;
    private String roundId;
    private List<Integer> numbers;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}