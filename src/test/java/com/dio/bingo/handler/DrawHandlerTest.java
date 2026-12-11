package com.dio.bingo.handler;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.service.DrawService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest
@Import({RouterConfig.class, DrawHandler.class})
class DrawHandlerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private DrawService drawService;

    @Test
    void shouldDrawNumber() {
        RoundResponse response = RoundResponse.builder()
                .id("round-1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.IN_PROGRESS)
                .build();

        when(drawService.drawNumber("round-1")).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/rounds/round-1/draw")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("round-1")
                .jsonPath("$.status").isEqualTo("IN_PROGRESS");
    }

    @Test
    void shouldGetRoundStatus() {
        RoundResponse response = RoundResponse.builder()
                .id("round-1")
                .name("Test Round")
                .status(RoundDocument.RoundStatus.IN_PROGRESS)
                .build();

        when(drawService.getRoundStatus("round-1")).thenReturn(Mono.just(response));

        webTestClient.get()
                .uri("/rounds/round-1/status")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("IN_PROGRESS");
    }

    @Test
    void shouldGetCompletedCards() {
        BingoCardResponse resp1 = BingoCardResponse.builder().id("card-1").completed(true).build();
        BingoCardResponse resp2 = BingoCardResponse.builder().id("card-2").completed(true).build();

        when(drawService.getCompletedCards("round-1")).thenReturn(Flux.just(resp1, resp2));

        webTestClient.get()
                .uri("/rounds/round-1/winners")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(BingoCardResponse.class)
                .hasSize(2);
    }

    @Test
    void shouldGetDrawnNumbers() {
        when(drawService.getDrawnNumbers("round-1")).thenReturn(Mono.just(List.of(42, 17, 88)));

        webTestClient.get()
                .uri("/rounds/round-1/drawn-numbers")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isArray()
                .jsonPath("$[0]").isEqualTo(42)
                .jsonPath("$[1]").isEqualTo(17)
                .jsonPath("$[2]").isEqualTo(88);
    }
}