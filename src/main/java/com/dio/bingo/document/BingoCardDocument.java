package com.dio.bingo.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "bingo_cards")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BingoCardDocument {

    @Id
    private String id;

    @NotNull
    @Indexed
    private String playerId;

    @NotNull
    @Indexed
    private String roundId;

    @NotNull
    @Size(min = 20, max = 20)
    private List<Integer> numbers;

    @CreatedDate
    private LocalDateTime createdAt;

    private boolean completed = false;
    private LocalDateTime completedAt;
}