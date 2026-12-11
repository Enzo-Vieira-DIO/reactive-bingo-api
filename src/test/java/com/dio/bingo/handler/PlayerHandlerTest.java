package com.dio.bingo.handler;

import com.dio.bingo.dto.request.PlayerRequest;
import com.dio.bingo.dto.response.PlayerResponse;
import com.dio.bingo.service.PlayerService;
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
@Import({RouterConfig.class, PlayerHandler.class})
class PlayerHandlerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private PlayerService playerService;

    @Test
    void shouldCreatePlayer() {
        PlayerRequest request = PlayerRequest.builder()
                .name("John Doe")
                .email("john@example.com")
                .build();

        PlayerResponse response = PlayerResponse.builder()
                .id("1")
                .name("John Doe")
                .email("john@example.com")
                .build();

        when(playerService.create(any())).thenReturn(Mono.just(response));

        webTestClient.post()
                .uri("/players")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("1")
                .jsonPath("$.name").isEqualTo("John Doe")
                .jsonPath("$.email").isEqualTo("john@example.com");
    }

    @Test
    void shouldFindPlayerById() {
        PlayerResponse response = PlayerResponse.builder()
                .id("1")
                .name("John Doe")
                .email("john@example.com")
                .build();

        when(playerService.findById("1")).thenReturn(Mono.just(response));

        webTestClient.get()
                .uri("/players/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("1")
                .jsonPath("$.name").isEqualTo("John Doe");
    }

    @Test
    void shouldReturn404WhenPlayerNotFound() {
        when(playerService.findById("999")).thenReturn(Mono.empty());

        webTestClient.get()
                .uri("/players/999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldFindAllPlayers() {
        PlayerResponse resp1 = PlayerResponse.builder().id("1").name("John").email("john@example.com").build();
        PlayerResponse resp2 = PlayerResponse.builder().id("2").name("Jane").email("jane@example.com").build();

        when(playerService.findAll()).thenReturn(reactor.core.publisher.Flux.just(resp1, resp2));

        webTestClient.get()
                .uri("/players")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(PlayerResponse.class)
                .hasSize(2);
    }

    @Test
    void shouldFindOnDemand() {
        PlayerResponse resp1 = PlayerResponse.builder().id("1").name("John").email("john@example.com").build();
        com.dio.bingo.dto.response.PageResponse<PlayerResponse> page = com.dio.bingo.dto.response.PageResponse.<PlayerResponse>builder()
                .content(java.util.List.of(resp1))
                .page(0)
                .size(10)
                .totalElements(1L)
                .totalPages(1)
                .first(true)
                .last(true)
                .build();

        when(playerService.findOnDemand("jo", 0, 10, "name", "ASC")).thenReturn(Mono.just(page));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/players/on-demand")
                        .queryParam("sentence", "jo")
                        .queryParam("page", 0)
                        .queryParam("size", 10)
                        .queryParam("sortBy", "name")
                        .queryParam("direction", "ASC")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content").isArray()
                .jsonPath("$.totalElements").isEqualTo(1);
    }

    @Test
    void shouldUpdatePlayer() {
        PlayerRequest request = PlayerRequest.builder()
                .name("John Updated")
                .email("john@example.com")
                .build();

        PlayerResponse response = PlayerResponse.builder()
                .id("1")
                .name("John Updated")
                .email("john@example.com")
                .build();

        when(playerService.update(any(), any())).thenReturn(Mono.just(response));

        webTestClient.put()
                .uri("/players/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo("John Updated");
    }

    @Test
    void shouldDeletePlayer() {
        when(playerService.delete("1")).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/players/1")
                .exchange()
                .expectStatus().isNoContent();
    }
}