package com.dio.bingo.service;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.RoundRequest;
import com.dio.bingo.dto.response.PageResponse;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.factory.RoundFactory;
import com.dio.bingo.mapper.RoundMapper;
import com.dio.bingo.repository.RoundRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoundServiceTest {

    @Mock
    private RoundRepository roundRepository;

    @Mock
    private RoundMapper roundMapper;

    @InjectMocks
    private RoundService roundService;

    @Test
    void shouldCreateRound() {
        RoundRequest request = RoundFactory.roundRequest("Test Round", 10, 5, 75);
        RoundDocument document = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .maxPlayers(10)
                .cardSize(5)
                .numbersRange(75)
                .status(RoundDocument.RoundStatus.WAITING)
                .build();

        when(roundRepository.save(any())).thenReturn(Mono.just(document));
        when(roundMapper.toResponse(document)).thenReturn(response);

        Mono<RoundResponse> result = roundService.create(request);

        StepVerifier.create(result)
                .assertNext(r -> {
                    assertThat(r.getName()).isEqualTo("Test Round");
                    assertThat(r.getStatus()).isEqualTo(RoundDocument.RoundStatus.WAITING);
                })
                .verifyComplete();
    }

    @Test
    void shouldFindById() {
        RoundDocument document = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.WAITING)
                .build();

        when(roundRepository.findById("1")).thenReturn(Mono.just(document));
        when(roundMapper.toResponse(document)).thenReturn(response);

        Mono<RoundResponse> result = roundService.findById("1");

        StepVerifier.create(result)
                .assertNext(r -> assertThat(r.getName()).isEqualTo("Test Round"))
                .verifyComplete();
    }

    @Test
    void shouldStartRound() {
        RoundDocument document = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        document.setId("1");
        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .build();

        when(roundRepository.findById("1")).thenReturn(Mono.just(document));
        when(roundRepository.save(any())).thenReturn(Mono.just(document));
        when(roundMapper.toResponse(any())).thenReturn(response);

        Mono<RoundResponse> result = roundService.startRound("1");

        StepVerifier.create(result)
                .assertNext(r -> assertThat(r.getStatus()).isEqualTo(RoundDocument.RoundStatus.IN_PROGRESS))
                .verifyComplete();
    }

    @Test
    void shouldThrowConflictWhenStartingNonWaitingRound() {
        RoundDocument document = RoundFactory.roundDocumentInProgress("Test Round", 10, 5, 75);
        document.setId("1");

        when(roundRepository.findById("1")).thenReturn(Mono.just(document));

        Mono<RoundResponse> result = roundService.startRound("1");

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("CONFLICT"))
                .verify();
    }

    @Test
    void shouldFinishRound() {
        RoundDocument document = RoundFactory.roundDocumentInProgress("Test Round", 10, 5, 75);
        document.setId("1");
        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.FINISHED)
                .finishedAt(LocalDateTime.now())
                .build();

        when(roundRepository.findById("1")).thenReturn(Mono.just(document));
        when(roundRepository.save(any())).thenReturn(Mono.just(document));
        when(roundMapper.toResponse(any())).thenReturn(response);

        Mono<RoundResponse> result = roundService.finishRound("1");

        StepVerifier.create(result)
                .assertNext(r -> assertThat(r.getStatus()).isEqualTo(RoundDocument.RoundStatus.FINISHED))
                .verifyComplete();
    }

    @Test
    void shouldThrowConflictWhenFinishingNonInProgressRound() {
        RoundDocument document = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        document.setId("1");

        when(roundRepository.findById("1")).thenReturn(Mono.just(document));

        Mono<RoundResponse> result = roundService.finishRound("1");

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("CONFLICT"))
                .verify();
    }

    @Test
    void shouldFindOnDemand() {
        RoundDocument doc1 = RoundFactory.roundDocument("Round 1", 10, 5, 75);
        RoundDocument doc2 = RoundFactory.roundDocument("Round 2", 10, 5, 75);
        RoundResponse resp1 = RoundResponse.builder().id("1").name("Round 1").status(RoundDocument.RoundStatus.WAITING).build();
        RoundResponse resp2 = RoundResponse.builder().id("2").name("Round 2").status(RoundDocument.RoundStatus.WAITING).build();

        when(roundRepository.findByStatusOrderByCreatedAtDesc(RoundDocument.RoundStatus.WAITING))
                .thenReturn(Flux.just(doc1, doc2));
        when(roundRepository.count()).thenReturn(Mono.just(2L));
        when(roundMapper.toResponse(doc1)).thenReturn(resp1);
        when(roundMapper.toResponse(doc2)).thenReturn(resp2);

        Mono<PageResponse<RoundResponse>> result = roundService.findOnDemand(RoundDocument.RoundStatus.WAITING, 0, 10, "createdAt", "DESC");

        StepVerifier.create(result)
                .assertNext(page -> {
                    assertThat(page.getContent()).hasSize(2);
                    assertThat(page.getTotalElements()).isEqualTo(2);
                })
                .verifyComplete();
    }

    @Test
    void shouldUpdateRound() {
        RoundDocument existing = RoundFactory.roundDocument("Old Name", 10, 5, 75);
        existing.setId("1");
        RoundRequest request = RoundFactory.roundRequest("New Name", 20, 5, 75);
        RoundResponse response = RoundResponse.builder().id("1").name("New Name").maxPlayers(20).build();

        when(roundRepository.findById("1")).thenReturn(Mono.just(existing));
        when(roundRepository.save(any())).thenReturn(Mono.just(existing));
        when(roundMapper.toResponse(any())).thenReturn(response);

        Mono<RoundResponse> result = roundService.update("1", request);

        StepVerifier.create(result)
                .assertNext(r -> {
                    assertThat(r.getName()).isEqualTo("New Name");
                    assertThat(r.getMaxPlayers()).isEqualTo(20);
                })
                .verifyComplete();
    }

    @Test
    void shouldDeleteRound() {
        RoundDocument document = RoundFactory.roundDocument("Test Round", 10, 5, 75);
        document.setId("1");

        when(roundRepository.findById("1")).thenReturn(Mono.just(document));
        when(roundRepository.delete(document)).thenReturn(Mono.empty());

        Mono<Void> result = roundService.delete("1");

        StepVerifier.create(result)
                .verifyComplete();
    }
}