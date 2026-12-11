package com.dio.bingo.handler;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.RoundRequest;
import com.dio.bingo.dto.response.PageResponse;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.service.RoundService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Component
@RequiredArgsConstructor
public class RoundHandler {

    private final RoundService roundService;

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(RoundRequest.class)
                .flatMap(req -> roundService.create(req))
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findById(ServerRequest request) {
        String id = request.pathVariable("id");
        return roundService.findById(id)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findAll(ServerRequest request) {
        return roundService.findAll()
                .collectList()
                .flatMap(list -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(list))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findOnDemand(ServerRequest request) {
        RoundDocument.RoundStatus status = request.queryParam("status")
                .map(RoundDocument.RoundStatus::valueOf)
                .orElse(null);
        int page = Integer.parseInt(request.queryParam("page").orElse("0"));
        int size = Integer.parseInt(request.queryParam("size").orElse("10"));
        String sortBy = request.queryParam("sortBy").orElse("createdAt");
        String direction = request.queryParam("direction").orElse("DESC");

        return roundService.findOnDemand(status, page, size, sortBy, direction)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response));
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(RoundRequest.class)
                .flatMap(req -> roundService.update(id, req))
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return roundService.delete(id)
                .then(ServerResponse.noContent().build())
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> startRound(ServerRequest request) {
        String id = request.pathVariable("id");
        return roundService.startRound(id)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> finishRound(ServerRequest request) {
        String id = request.pathVariable("id");
        return roundService.finishRound(id)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }
}