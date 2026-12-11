package com.dio.bingo.service;

import com.dio.bingo.document.BingoCardDocument;
import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.CardGenerateRequest;
import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.factory.CardFactory;
import com.dio.bingo.factory.RoundFactory;
import com.dio.bingo.mapper.CardMapper;
import com.dio.bingo.repository.BingoCardRepository;
import com.dio.bingo.repository.RoundRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private BingoCardRepository cardRepository;

    @Mock
    private RoundRepository roundRepository;

    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardService cardService;

    @Test
    void shouldGenerateCard() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        round.setId("round-1");
        CardGenerateRequest request = CardFactory.cardGenerateRequest("player-1", round);
        BingoCardDocument savedCard = CardFactory.bingoCardDocument("round-1", "player-1", round);
        BingoCardResponse response = BingoCardResponse.builder()
                .id("card-1")
                .roundId("round-1")
                .playerId("player-1")
                .completed(false)
                .build();

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));
        when(cardRepository.findByPlayerIdAndRoundId("player-1", "round-1")).thenReturn(Mono.empty());
        when(cardRepository.findByRoundId("round-1")).thenReturn(Flux.empty());
        when(cardRepository.save(any())).thenReturn(Mono.just(savedCard));
        when(cardMapper.toResponse(savedCard)).thenReturn(response);

        Mono<BingoCardResponse> result = cardService.generateCard("round-1", request);

        StepVerifier.create(result)
                .assertNext(r -> {
                    assertThat(r.getRoundId()).isEqualTo("round-1");
                    assertThat(r.getPlayerId()).isEqualTo("player-1");
                    assertThat(r.isCompleted()).isFalse();
                })
                .verifyComplete();
    }

    @Test
    void shouldThrowNotFoundWhenRoundNotExists() {
        CardGenerateRequest request = CardFactory.cardGenerateRequest("player-1", 5, 75);

        when(roundRepository.findById("round-999")).thenReturn(Mono.empty());

        Mono<BingoCardResponse> result = cardService.generateCard("round-999", request);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("NOT_FOUND"))
                .verify();
    }

    @Test
    void shouldThrowConflictWhenRoundNotWaiting() {
        RoundDocument round = RoundFactory.roundDocumentInProgress("Test Round", 10, 5, 75);
        round.setId("round-1");
        CardGenerateRequest request = CardFactory.cardGenerateRequest("player-1", round);

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));

        Mono<BingoCardResponse> result = cardService.generateCard("round-1", request);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("CONFLICT"))
                .verify();
    }

    @Test
    void shouldThrowConflictWhenPlayerAlreadyHasCard() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        round.setId("round-1");
        BingoCardDocument existing = CardFactory.bingoCardDocument("round-1", "player-1", round);
        CardGenerateRequest request = CardFactory.cardGenerateRequest("player-1", round);

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));
        when(cardRepository.findByPlayerIdAndRoundId("player-1", "round-1")).thenReturn(Mono.just(existing));

        Mono<BingoCardResponse> result = cardService.generateCard("round-1", request);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("CONFLICT"))
                .verify();
    }

    @Test
    void shouldThrowBadRequestWhenDuplicateNumbers() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        round.setId("round-1");
        CardGenerateRequest request = CardGenerateRequest.builder()
                .playerId("player-1")
                .numbers(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 1)) // duplicate 1
                .build();

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));
        when(cardRepository.findByPlayerIdAndRoundId("player-1", "round-1")).thenReturn(Mono.empty());

        Mono<BingoCardResponse> result = cardService.generateCard("round-1", request);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("BAD_REQUEST"))
                .verify();
    }

    @Test
    void shouldMarkNumber() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        round.setId("round-1");
        BingoCardDocument card = CardFactory.bingoCardDocument("round-1", "player-1", round);
        card.setId("card-1");
        int numberToMark = card.getNumbers().get(0);
        BingoCardResponse response = BingoCardResponse.builder()
                .id("card-1")
                .markedNumbers(List.of(numberToMark))
                .completed(false)
                .build();

        when(cardRepository.findById("card-1")).thenReturn(Mono.just(card));
        when(cardRepository.save(any())).thenReturn(Mono.just(card));
        when(cardMapper.toResponse(any())).thenReturn(response);

        Mono<BingoCardResponse> result = cardService.markNumber("card-1", numberToMark);

        StepVerifier.create(result)
                .assertNext(r -> {
                    assertThat(r.getMarkedNumbers()).contains(numberToMark);
                    assertThat(r.isCompleted()).isFalse();
                })
                .verifyComplete();
    }

    @Test
    void shouldThrowBadRequestWhenNumberNotOnCard() {
        BingoCardDocument card = CardFactory.bingoCardDocument("round-1", "player-1", RoundFactory.roundDocument("Test", 10, 5, 75));
        card.setId("card-1");

        when(cardRepository.findById("card-1")).thenReturn(Mono.just(card));

        Mono<BingoCardResponse> result = cardService.markNumber("card-1", 999);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("BAD_REQUEST"))
                .verify();
    }

    @Test
    void shouldThrowConflictWhenMarkingAlreadyMarkedNumber() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        BingoCardDocument card = CardFactory.bingoCardDocument("round-1", "player-1", round);
        card.setId("card-1");
        int number = card.getNumbers().get(0);
        card.getMarkedNumbers().add(number);

        when(cardRepository.findById("card-1")).thenReturn(Mono.just(card));

        Mono<BingoCardResponse> result = cardService.markNumber("card-1", number);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("CONFLICT"))
                .verify();
    }
}