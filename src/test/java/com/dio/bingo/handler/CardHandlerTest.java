package com.dio.bingo.handler;

import com.dio.bingo.dto.request.CardGenerateRequest;
import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.service.CardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest
@Import({RouterConfig.class, CardHandler.class})
class CardHandlerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CardService cardService;

    @Test
    void shouldGenerateCard() {
        CardGenerateRequest request = CardGenerateRequest.builder()
                .playerId("player-1")
                .numbers(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25))
                .build();

        BingoCardResponse response = BingoCardResponse.builder()
                .id("card-1")
                .roundId("round-1")
                .playerId("player-1")
                .completed(false)
                .build();

        when(cardService.generateCard(anyString(), any())).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/rounds/round-1/cards")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("card-1")
                .jsonPath("$.roundId").isEqualTo("round-1")
                .jsonPath("$.playerId").isEqualTo("player-1");
    }

    @Test
    void shouldFindCardById() {
        BingoCardResponse response = BingoCardResponse.builder()
                .id("card-1")
                .roundId("round-1")
                .playerId("player-1")
                .completed(false)
                .build();

        when(cardService.findById("card-1")).thenReturn(Mono.just(response));

        webTestClient.get()
                .uri("/cards/card-1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("card-1");
    }

    @Test
    void shouldFindCardsByRoundId() {
        BingoCardResponse resp1 = BingoCardResponse.builder().id("card-1").roundId("round-1").playerId("player-1").build();
        BingoCardResponse resp2 = BingoCardResponse.builder().id("card-2").roundId("round-1").playerId("player-2").build();

        when(cardService.findByRoundId("round-1")).thenReturn(reactor.core.publisher.Flux.just(resp1, resp2));

        webTestClient.get()
                .uri("/rounds/round-1/cards")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(BingoCardResponse.class)
                .hasSize(2);
    }

    @Test
    void shouldMarkNumber() {
        BingoCardResponse response = BingoCardResponse.builder()
                .id("card-1")
                .markedNumbers(List.of(42))
                .completed(false)
                .build();

        when(cardService.markNumber("card-1", 42)).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/cards/card-1/mark/42")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.markedNumbers").isArray()
                .jsonPath("$.markedNumbers[0]").isEqualTo(42);
    }
}