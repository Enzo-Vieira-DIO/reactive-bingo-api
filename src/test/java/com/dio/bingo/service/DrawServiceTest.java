package com.dio.bingo.service;

import com.dio.bingo.document.BingoCardDocument;
import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.factory.CardFactory;
import com.dio.bingo.factory.RoundFactory;
import com.dio.bingo.mapper.CardMapper;
import com.dio.bingo.mapper.RoundMapper;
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
class DrawServiceTest {

    @Mock
    private RoundRepository roundRepository;

    @Mock
    private BingoCardRepository cardRepository;

    @Mock
    private CardMapper cardMapper;

    @Mock
    private RoundMapper roundMapper;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private DrawService drawService;

    @Test
    void shouldDrawNumber() {
        RoundDocument round = RoundFactory.roundDocumentInProgress("Test Round", 10, 5, 75);
        round.setId("round-1");
        round.getDrawnNumbers().clear();

        BingoCardDocument card1 = CardFactory.bingoCardDocument("round-1", "player-1", round);
        BingoCardDocument card2 = CardFactory.bingoCardDocument("round-1", "player-2", round);

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));
        when(cardRepository.findByRoundId("round-1")).thenReturn(Flux.just(card1, card2));
        when(cardRepository.save(any())).thenReturn(Mono.just(card1), Mono.just(card2));
        when(roundRepository.save(any())).thenReturn(Mono.just(round));
        when(roundMapper.toResponse(any())).thenReturn(RoundResponse.builder()
                .id("round-1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.IN_PROGRESS)
                .build());

        Mono<RoundResponse> result = drawService.drawNumber("round-1");

        StepVerifier.create(result)
                .assertNext(r -> {
                    assertThat(r.getId()).isEqualTo("round-1");
                    assertThat(r.getStatus()).isEqualTo(RoundDocument.RoundStatus.IN_PROGRESS);
                })
                .verifyComplete();
    }

    @Test
    void shouldThrowNotFoundWhenRoundNotExists() {
        when(roundRepository.findById("round-999")).thenReturn(Mono.empty());

        Mono<RoundResponse> result = drawService.drawNumber("round-999");

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("NOT_FOUND"))
                .verify();
    }

    @Test
    void shouldThrowConflictWhenRoundNotInProgress() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        round.setId("round-1");

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));

        Mono<RoundResponse> result = drawService.drawNumber("round-1");

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("CONFLICT"))
                .verify();
    }

    @Test
    void shouldGetRoundStatus() {
        RoundDocument round = RoundFactory.roundDocumentInProgress("Test Round", 10, 5, 75);
        round.setId("round-1");

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));
        when(roundMapper.toResponse(round)).thenReturn(RoundResponse.builder()
                .id("round-1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.IN_PROGRESS)
                .build());

        Mono<RoundResponse> result = drawService.getRoundStatus("round-1");

        StepVerifier.create(result)
                .assertNext(r -> assertThat(r.getStatus()).isEqualTo(RoundDocument.RoundStatus.IN_PROGRESS))
                .verifyComplete();
    }

    @Test
    void shouldGetCompletedCards() {
        RoundDocument round = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        round.setId("round-1");
        BingoCardDocument completed = CardFactory.completedBingoCardDocument("round-1", "player-1", round);

        when(cardRepository.findCompletedCardsByRoundId("round-1")).thenReturn(Flux.just(completed));
        when(cardMapper.toResponse(completed)).thenReturn(BingoCardResponse.builder()
                .id("card-1")
                .completed(true)
                .build());

        var result = drawService.getCompletedCards("round-1").collectList();

        StepVerifier.create(result)
                .assertNext(list -> {
                    assertThat(list).hasSize(1);
                    assertThat(list.get(0).isCompleted()).isTrue();
                })
                .verifyComplete();
    }

    @Test
    void shouldGetDrawnNumbers() {
        RoundDocument round = RoundFactory.roundDocumentInProgress("Test Round", 10, 5, 75);
        round.setId("round-1");
        round.getDrawnNumbers().add(RoundDocument.DrawnNumber.builder().number(42).build());
        round.getDrawnNumbers().add(RoundDocument.DrawnNumber.builder().number(17).build());

        when(roundRepository.findById("round-1")).thenReturn(Mono.just(round));

        Mono<List<Integer>> result = drawService.getDrawnNumbers("round-1");

        StepVerifier.create(result)
                .assertNext(numbers -> {
                    assertThat(numbers).hasSize(2);
                    assertThat(numbers).contains(42, 17);
                })
                .verifyComplete();
    }
}