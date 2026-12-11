package com.dio.bingo.handler;

import com.dio.bingo.dto.request.CardGenerateRequest;
import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Component
@RequiredArgsConstructor
public class CardHandler {

    private final CardService cardService;

    public Mono<ServerResponse> generateCard(ServerRequest request) {
        String roundId = request.pathVariable("roundId");
        return request.bodyToMono(CardGenerateRequest.class)
                .flatMap(req -> cardService.generateCard(roundId, req))
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findById(ServerRequest request) {
        String id = request.pathVariable("id");
        return cardService.findById(id)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findByRoundId(ServerRequest request) {
        String roundId = request.pathVariable("roundId");
        return cardService.findByRoundId(roundId)
                .collectList()
                .flatMap(list -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(list))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findByPlayerId(ServerRequest request) {
        String playerId = request.pathVariable("playerId");
        return cardService.findByPlayerId(playerId)
                .collectList()
                .flatMap(list -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(list))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> markNumber(ServerRequest request) {
        String cardId = request.pathVariable("id");
        int number = Integer.parseInt(request.pathVariable("number"));
        return cardService.markNumber(cardId, number)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }
}