package com.dio.bingo.service;

import com.dio.bingo.document.BingoCardDocument;
import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.CardGenerateRequest;
import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.mapper.CardMapper;
import com.dio.bingo.repository.BingoCardRepository;
import com.dio.bingo.repository.RoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class CardService {

    private final BingoCardRepository cardRepository;
    private final RoundRepository roundRepository;
    private final CardMapper cardMapper;

    private static final Random RANDOM = new Random();

    public Mono<BingoCardResponse> generateCard(String roundId, CardGenerateRequest request) {
        return roundRepository.findById(roundId)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + roundId)))
                .flatMap(round -> {
                    if (round.getStatus() != RoundDocument.RoundStatus.WAITING) {
                        return Mono.error(new BusinessException("CONFLICT", "Cannot generate card for round with status: " + round.getStatus()));
                    }
                    return cardRepository.findByPlayerIdAndRoundId(request.getPlayerId(), roundId)
                            .flatMap(existing -> Mono.<BingoCardDocument>error(new BusinessException("CONFLICT", "Player already has a card for this round")))
                            .switchIfEmpty(Mono.defer(() -> {
                                Set<Integer> playerNumbers = new HashSet<>(request.getNumbers());
                                if (playerNumbers.size() != request.getNumbers().size()) {
                                    return Mono.error(new BusinessException("BAD_REQUEST", "Duplicate numbers in card"));
                                }
                                if (playerNumbers.size() != round.getCardSize() * round.getCardSize()) {
                                    return Mono.error(new BusinessException("BAD_REQUEST", "Invalid number of numbers for card size"));
                                }
                                if (playerNumbers.stream().anyMatch(n -> n < 1 || n > round.getNumbersRange())) {
                                    return Mono.error(new BusinessException("BAD_REQUEST", "Numbers out of range 1-" + round.getNumbersRange()));
                                }

                                return validateOverlap(roundId, playerNumbers)
                                        .then(createCard(roundId, request.getPlayerId(), playerNumbers, round));
                            }));
                });
    }

    private Mono<Void> validateOverlap(String roundId, Set<Integer> newNumbers) {
        return cardRepository.findByRoundId(roundId)
                .flatMap(existingCard -> {
                    Set<Integer> existingNumbers = new HashSet<>(existingCard.getNumbers());
                    int overlap = (int) newNumbers.stream()
                            .filter(existingNumbers::contains)
                            .count();
                    int maxOverlap = (int) Math.ceil(newNumbers.size() * 0.15);
                    if (overlap > maxOverlap) {
                        return Mono.error(new BusinessException("CONFLICT", "Card overlap exceeds 15% limit with existing card"));
                    }
                    return Mono.empty();
                })
                .then();
    }

    private Mono<BingoCardResponse> createCard(String roundId, String playerId, Set<Integer> numbers, RoundDocument round) {
        List<List<Integer>> grid = buildGrid(numbers, round.getCardSize());

        BingoCardDocument document = BingoCardDocument.builder()
                .roundId(roundId)
                .playerId(playerId)
                .numbers(new ArrayList<>(numbers))
                .grid(grid)
                .completed(false)
                .markedNumbers(new ArrayList<>())
                .build();

        return cardRepository.save(document)
                .map(cardMapper::toResponse);
    }

    private List<List<Integer>> buildGrid(Set<Integer> numbers, int cardSize) {
        List<Integer> shuffled = new ArrayList<>(numbers);
        Collections.shuffle(shuffled, RANDOM);

        List<List<Integer>> grid = new ArrayList<>();
        int index = 0;
        for (int i = 0; i < cardSize; i++) {
            List<Integer> row = new ArrayList<>();
            for (int j = 0; j < cardSize; j++) {
                row.add(shuffled.get(index++));
            }
            grid.add(row);
        }
        return grid;
    }

    public Mono<BingoCardResponse> findById(String id) {
        return cardRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Card not found with id: " + id)))
                .map(cardMapper::toResponse);
    }

    public Flux<BingoCardResponse> findByRoundId(String roundId) {
        return cardRepository.findByRoundId(roundId)
                .map(cardMapper::toResponse);
    }

    public Flux<BingoCardResponse> findByPlayerId(String playerId) {
        return cardRepository.findByPlayerId(playerId)
                .map(cardMapper::toResponse);
    }

    public Mono<BingoCardResponse> markNumber(String cardId, int number) {
        return cardRepository.findById(cardId)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Card not found with id: " + cardId)))
                .flatMap(card -> {
                    if (card.isCompleted()) {
                        return Mono.error(new BusinessException("CONFLICT", "Card already completed"));
                    }
                    if (!card.getNumbers().contains(number)) {
                        return Mono.error(new BusinessException("BAD_REQUEST", "Number not present on card"));
                    }
                    if (card.getMarkedNumbers().contains(number)) {
                        return Mono.error(new BusinessException("CONFLICT", "Number already marked"));
                    }

                    card.getMarkedNumbers().add(number);
                    checkCompletion(card);
                    return cardRepository.save(card)
                            .map(cardMapper::toResponse);
                });
    }

    private void checkCompletion(BingoCardDocument card) {
        int cardSize = (int) Math.sqrt(card.getNumbers().size());
        List<List<Integer>> grid = card.getGrid();
        Set<Integer> marked = new HashSet<>(card.getMarkedNumbers());

        boolean completed = false;

        // Check rows
        for (int i = 0; i < cardSize; i++) {
            boolean rowComplete = true;
            for (int j = 0; j < cardSize; j++) {
                if (!marked.contains(grid.get(i).get(j))) {
                    rowComplete = false;
                    break;
                }
            }
            if (rowComplete) {
                completed = true;
                break;
            }
        }

        // Check columns
        if (!completed) {
            for (int j = 0; j < cardSize; j++) {
                boolean colComplete = true;
                for (int i = 0; i < cardSize; i++) {
                    if (!marked.contains(grid.get(i).get(j))) {
                        colComplete = false;
                        break;
                    }
                }
                if (colComplete) {
                    completed = true;
                    break;
                }
            }
        }

        // Check diagonals
        if (!completed) {
            boolean diag1Complete = true;
            for (int i = 0; i < cardSize; i++) {
                if (!marked.contains(grid.get(i).get(i))) {
                    diag1Complete = false;
                    break;
                }
            }
            if (diag1Complete) {
                completed = true;
            }
        }

        if (!completed) {
            boolean diag2Complete = true;
            for (int i = 0; i < cardSize; i++) {
                if (!marked.contains(grid.get(i).get(cardSize - 1 - i))) {
                    diag2Complete = false;
                    break;
                }
            }
            if (diag2Complete) {
                completed = true;
            }
        }

        if (completed) {
            card.setCompleted(true);
            card.setCompletedAt(java.time.LocalDateTime.now());
        }
    }
}