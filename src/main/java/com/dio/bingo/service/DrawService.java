package com.dio.bingo.service;

import com.dio.bingo.document.BingoCardDocument;
import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.mapper.CardMapper;
import com.dio.bingo.mapper.RoundMapper;
import com.dio.bingo.repository.BingoCardRepository;
import com.dio.bingo.repository.RoundRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DrawService {

    private final RoundRepository roundRepository;
    private final BingoCardRepository cardRepository;
    private final CardMapper cardMapper;
    private final RoundMapper roundMapper;
    private final EmailService emailService;

    private final Map<String, Set<Integer>> drawnNumbersCache = new ConcurrentHashMap<>();

    public Mono<RoundResponse> drawNumber(String roundId) {
        return roundRepository.findById(roundId)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + roundId)))
                .flatMap(round -> {
                    if (round.getStatus() != RoundDocument.RoundStatus.IN_PROGRESS) {
                        return Mono.error(new BusinessException("CONFLICT", "Cannot draw number for round with status: " + round.getStatus()));
                    }

                    Set<Integer> drawn = drawnNumbersCache.computeIfAbsent(roundId, k -> ConcurrentHashMap.newKeySet());
                    Set<Integer> available = new HashSet<>();
                    for (int i = 1; i <= round.getNumbersRange(); i++) {
                        if (!drawn.contains(i)) {
                            available.add(i);
                        }
                    }

                    if (available.isEmpty()) {
                        return Mono.error(new BusinessException("CONFLICT", "All numbers have been drawn"));
                    }

                    List<Integer> availableList = new ArrayList<>(available);
                    int drawnNumber = availableList.get(new Random().nextInt(availableList.size()));
                    drawn.add(drawnNumber);

                    RoundDocument.DrawnNumber drawRecord = RoundDocument.DrawnNumber.builder()
                            .number(drawnNumber)
                            .drawnAt(LocalDateTime.now())
                            .build();

                    round.getDrawnNumbers().add(drawRecord);

                    return cardRepository.findByRoundId(roundId)
                            .flatMap(card -> markNumberOnCard(card, drawnNumber))
                            .then(roundRepository.save(round))
                            .flatMap(savedRound -> {
                                checkWinners(roundId, drawnNumber);
                                return Mono.just(roundMapper.toResponse(savedRound));
                            });
                });
    }

    private Mono<Void> markNumberOnCard(BingoCardDocument card, int number) {
        if (card.isCompleted()) {
            return Mono.empty();
        }
        if (card.getNumbers().contains(number)) {
            card.getMarkedNumbers().add(number);
            checkCardCompletion(card);
            return cardRepository.save(card).then();
        }
        return Mono.empty();
    }

    private void checkCardCompletion(BingoCardDocument card) {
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

        if (completed && !card.isCompleted()) {
            card.setCompleted(true);
            card.setCompletedAt(LocalDateTime.now());
        }
    }

    private void checkWinners(String roundId, int drawnNumber) {
        cardRepository.findCompletedCardsByRoundId(roundId)
                .collectList()
                .subscribe(completedCards -> {
                    if (!completedCards.isEmpty()) {
                        log.info("Round {} has {} winner(s) after drawing number {}", roundId, completedCards.size(), drawnNumber);
                        for (BingoCardDocument card : completedCards) {
                            emailService.sendWinningNotification(card.getPlayerId(), roundId, card.getId())
                                    .subscribe();
                        }
                    }
                });
    }

    public Mono<RoundResponse> getRoundStatus(String roundId) {
        return roundRepository.findById(roundId)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + roundId)))
                .map(roundMapper::toResponse);
    }

    public Flux<BingoCardResponse> getCompletedCards(String roundId) {
        return cardRepository.findCompletedCardsByRoundId(roundId)
                .map(cardMapper::toResponse);
    }

    public Mono<List<Integer>> getDrawnNumbers(String roundId) {
        return roundRepository.findById(roundId)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + roundId)))
                .map(round -> round.getDrawnNumbers().stream()
                        .map(RoundDocument.DrawnNumber::getNumber)
                        .collect(Collectors.toList()));
    }
}