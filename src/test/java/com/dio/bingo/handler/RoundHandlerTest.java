package com.dio.bingo.handler;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.RoundRequest;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.service.RoundService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest
@Import({RouterConfig.class, RoundHandler.class})
class RoundHandlerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private RoundService roundService;

    @Test
    void shouldCreateRound() {
        RoundRequest request = RoundRequest.builder()
                .name("Test Round")
                .description("Test Description")
                .maxPlayers(10)
                .cardSize(5)
                .numbersRange(75)
                .build();

        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.WAITING)
                .build();

        when(roundService.create(any())).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/rounds")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("1")
                .jsonPath("$.name").isEqualTo("Test Round")
                .jsonPath("$.status").isEqualTo("WAITING");
    }

    @Test
    void shouldFindRoundById() {
        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.WAITING)
                .build();

        when(roundService.findById("1")).thenReturn(Mono.just(response));

        webTestClient.get()
                .uri("/rounds/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("1")
                .jsonPath("$.name").isEqualTo("Test Round");
    }

    @Test
    void shouldReturn404WhenRoundNotFound() {
        when(roundService.findById("999")).thenReturn(Mono.empty());

        webTestClient.get()
                .uri("/rounds/999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldStartRound() {
        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.IN_PROGRESS)
                .build();

        when(roundService.startRound("1")).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/rounds/1/start")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("IN_PROGRESS");
    }

    @Test
    void shouldFinishRound() {
        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.FINISHED)
                .build();

        when(roundService.finishRound("1")).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/rounds/1/finish")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("FINISHED");
    }

    @Test
    void shouldFindAllRounds() {
        RoundResponse resp1 = RoundResponse.builder().id("1").name("Round 1").status(RoundDocument.RoundStatus.WAITING).build();
        RoundResponse resp2 = RoundResponse.builder().id("2").name("Round 2").status(RoundDocument.RoundStatus.WAITING).build();

        when(roundService.findAll()).thenReturn(reactor.core.publisher.Flux.just(resp1, resp2));

        webTestClient.get()
                .uri("/rounds")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(RoundResponse.class)
                .hasSize(2);
    }

    @Test
    void shouldUpdateRound() {
        RoundRequest request = RoundRequest.builder()
                .name("Updated Round")
                .description("Updated Description")
                .maxPlayers(20)
                .cardSize(5)
                .numbersRange(75)
                .build();

        RoundResponse response = RoundResponse.builder()
                .id("1")
                .name("Updated Round")
                .maxPlayers(20)
                .build();

        when(roundService.update(any(), any())).thenReturn(Mono.just(response));

        webTestClient.put()
                .uri("/rounds/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("Updated Round")
                .jsonPath("$.maxPlayers").isEqualTo(20);
    }

    @Test
    void shouldDeleteRound() {
        when(roundService.delete("1")).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/rounds/1")
                .exchange()
                .expectStatus().isNoContent();
    }
}