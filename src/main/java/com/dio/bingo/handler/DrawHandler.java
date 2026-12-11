package com.dio.bingo.handler;

import com.dio.bingo.dto.response.BingoCardResponse;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.service.DrawService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Component
@RequiredArgsConstructor
public class DrawHandler {

    private final DrawService drawService;

    public Mono<ServerResponse> drawNumber(ServerRequest request) {
        String roundId = request.pathVariable("roundId");
        return drawService.drawNumber(roundId)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getRoundStatus(ServerRequest request) {
        String roundId = request.pathVariable("roundId");
        return drawService.getRoundStatus(roundId)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getCompletedCards(ServerRequest request) {
        String roundId = request.pathVariable("roundId");
        return drawService.getCompletedCards(roundId)
                .collectList()
                .flatMap(list -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(list))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> getDrawnNumbers(ServerRequest request) {
        String roundId = request.pathVariable("roundId");
        return drawService.getDrawnNumbers(roundId)
                .flatMap(list -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(list))
                .switchIfEmpty(ServerResponse.notFound().build());
    }
}