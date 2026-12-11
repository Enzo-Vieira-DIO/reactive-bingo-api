package com.dio.bingo.handler;

import com.dio.bingo.dto.request.PlayerRequest;
import com.dio.bingo.dto.response.PageResponse;
import com.dio.bingo.dto.response.PlayerResponse;
import com.dio.bingo.service.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.ServerResponse.ok;

@Component
@RequiredArgsConstructor
public class PlayerHandler {

    private final PlayerService playerService;

    public Mono<ServerResponse> create(ServerRequest request) {
        return request.bodyToMono(PlayerRequest.class)
                .flatMap(req -> playerService.create(req))
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findById(ServerRequest request) {
        String id = request.pathVariable("id");
        return playerService.findById(id)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findAll(ServerRequest request) {
        return playerService.findAll()
                .collectList()
                .flatMap(list -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(list))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> findOnDemand(ServerRequest request) {
        String sentence = request.queryParam("sentence").orElse("");
        int page = Integer.parseInt(request.queryParam("page").orElse("0"));
        int size = Integer.parseInt(request.queryParam("size").orElse("10"));
        String sortBy = request.queryParam("sortBy").orElse("name");
        String direction = request.queryParam("direction").orElse("ASC");

        return playerService.findOnDemand(sentence, page, size, sortBy, direction)
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response));
    }

    public Mono<ServerResponse> update(ServerRequest request) {
        String id = request.pathVariable("id");
        return request.bodyToMono(PlayerRequest.class)
                .flatMap(req -> playerService.update(id, req))
                .flatMap(response -> ok().contentType(MediaType.APPLICATION_JSON).bodyValue(response))
                .switchIfEmpty(ServerResponse.notFound().build());
    }

    public Mono<ServerResponse> delete(ServerRequest request) {
        String id = request.pathVariable("id");
        return playerService.delete(id)
                .then(ServerResponse.noContent().build())
                .switchIfEmpty(ServerResponse.notFound().build());
    }
}