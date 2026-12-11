package com.dio.bingo.service;

import com.dio.bingo.document.PlayerDocument;
import com.dio.bingo.dto.request.PlayerRequest;
import com.dio.bingo.dto.response.PageResponse;
import com.dio.bingo.dto.response.PlayerResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.factory.PlayerFactory;
import com.dio.bingo.mapper.PlayerMapper;
import com.dio.bingo.repository.PlayerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private PlayerMapper playerMapper;

    @InjectMocks
    private PlayerService playerService;

    @Test
    void shouldCreatePlayer() {
        PlayerRequest request = PlayerFactory.playerRequest("John Doe", "john@example.com");
        PlayerDocument document = PlayerFactory.playerDocument("John Doe", "john@example.com");
        PlayerResponse response = PlayerResponse.builder()
                .id("1")
                .name("John Doe")
                .email("john@example.com")
                .build();

        when(playerRepository.findByEmail("john@example.com")).thenReturn(Mono.empty());
        when(playerMapper.toDocument(request)).thenReturn(document);
        when(playerRepository.save(document)).thenReturn(Mono.just(document));
        when(playerMapper.toResponse(document)).thenReturn(response);

        Mono<PlayerResponse> result = playerService.create(request);

        StepVerifier.create(result)
                .assertNext(r -> {
                    assertThat(r.getName()).isEqualTo("John Doe");
                    assertThat(r.getEmail()).isEqualTo("john@example.com");
                })
                .verifyComplete();
    }

    @Test
    void shouldThrowConflictWhenEmailExists() {
        PlayerRequest request = PlayerFactory.playerRequest("John Doe", "john@example.com");
        PlayerDocument existing = PlayerFactory.playerDocument("Jane Doe", "john@example.com");

        when(playerRepository.findByEmail("john@example.com")).thenReturn(Mono.just(existing));

        Mono<PlayerResponse> result = playerService.create(request);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("CONFLICT"))
                .verify();
    }

    @Test
    void shouldFindById() {
        PlayerDocument document = PlayerFactory.playerDocument("John Doe", "john@example.com");
        PlayerResponse response = PlayerResponse.builder()
                .id("1")
                .name("John Doe")
                .email("john@example.com")
                .build();

        when(playerRepository.findById("1")).thenReturn(Mono.just(document));
        when(playerMapper.toResponse(document)).thenReturn(response);

        Mono<PlayerResponse> result = playerService.findById("1");

        StepVerifier.create(result)
                .assertNext(r -> assertThat(r.getName()).isEqualTo("John Doe"))
                .verifyComplete();
    }

    @Test
    void shouldThrowNotFoundWhenIdNotExists() {
        when(playerRepository.findById("999")).thenReturn(Mono.empty());

        Mono<PlayerResponse> result = playerService.findById("999");

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof BusinessException
                        && throwable.getMessage().contains("NOT_FOUND"))
                .verify();
    }

    @Test
    void shouldFindAll() {
        PlayerDocument doc1 = PlayerFactory.playerDocument("John", "john@example.com");
        PlayerDocument doc2 = PlayerFactory.playerDocument("Jane", "jane@example.com");
        PlayerResponse resp1 = PlayerResponse.builder().id("1").name("John").email("john@example.com").build();
        PlayerResponse resp2 = PlayerResponse.builder().id("2").name("Jane").email("jane@example.com").build();

        when(playerRepository.findAll()).thenReturn(Flux.just(doc1, doc2));
        when(playerMapper.toResponse(doc1)).thenReturn(resp1);
        when(playerMapper.toResponse(doc2)).thenReturn(resp2);

        var result = playerService.findAll().collectList();

        StepVerifier.create(result)
                .assertNext(list -> {
                    assertThat(list).hasSize(2);
                    assertThat(list.get(0).getName()).isEqualTo("John");
                    assertThat(list.get(1).getName()).isEqualTo("Jane");
                })
                .verifyComplete();
    }

    @Test
    void shouldFindOnDemand() {
        PlayerDocument doc1 = PlayerFactory.playerDocument("John", "john@example.com");
        PlayerDocument doc2 = PlayerFactory.playerDocument("Jane", "jane@example.com");
        PlayerResponse resp1 = PlayerResponse.builder().id("1").name("John").email("john@example.com").build();
        PlayerResponse resp2 = PlayerResponse.builder().id("2").name("Jane").email("jane@example.com").build();

        when(playerRepository.findByNameContainingIgnoreCase("jo")).thenReturn(Flux.just(doc1, doc2));
        when(playerRepository.count()).thenReturn(Mono.just(2L));
        when(playerMapper.toResponse(doc1)).thenReturn(resp1);
        when(playerMapper.toResponse(doc2)).thenReturn(resp2);

        Mono<PageResponse<PlayerResponse>> result = playerService.findOnDemand("jo", 0, 10, "name", "ASC");

        StepVerifier.create(result)
                .assertNext(page -> {
                    assertThat(page.getContent()).hasSize(2);
                    assertThat(page.getTotalElements()).isEqualTo(2);
                    assertThat(page.getPage()).isEqualTo(0);
                    assertThat(page.getSize()).isEqualTo(10);
                })
                .verifyComplete();
    }

    @Test
    void shouldUpdatePlayer() {
        PlayerDocument existing = PlayerFactory.playerDocument("John Doe", "john@example.com");
        existing.setId("1");
        PlayerRequest request = PlayerFactory.playerRequest("John Updated", "john@example.com");
        PlayerResponse response = PlayerResponse.builder().id("1").name("John Updated").email("john@example.com").build();

        when(playerRepository.findById("1")).thenReturn(Mono.just(existing));
        when(playerRepository.save(any())).thenReturn(Mono.just(existing));
        when(playerMapper.toResponse(any())).thenReturn(response);

        Mono<PlayerResponse> result = playerService.update("1", request);

        StepVerifier.create(result)
                .assertNext(r -> assertThat(r.getName()).isEqualTo("John Updated"))
                .verifyComplete();
    }

    @Test
    void shouldDeletePlayer() {
        PlayerDocument document = PlayerFactory.playerDocument("John Doe", "john@example.com");
        document.setId("1");

        when(playerRepository.findById("1")).thenReturn(Mono.just(document));
        when(playerRepository.delete(document)).thenReturn(Mono.empty());

        Mono<Void> result = playerService.delete("1");

        StepVerifier.create(result)
                .verifyComplete();
    }
}