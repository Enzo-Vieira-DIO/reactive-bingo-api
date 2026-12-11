package com.dio.bingo.service;

import com.dio.bingo.document.PlayerDocument;
import com.dio.bingo.dto.request.PlayerRequest;
import com.dio.bingo.dto.response.PageResponse;
import com.dio.bingo.dto.response.PlayerResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.mapper.PlayerMapper;
import com.dio.bingo.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;

    public Mono<PlayerResponse> create(PlayerRequest request) {
        return playerRepository.findByEmail(request.getEmail())
                .flatMap(existing -> Mono.<PlayerDocument>error(new BusinessException("CONFLICT", "Email already registered")))
                .switchIfEmpty(Mono.defer(() -> {
                    PlayerDocument document = playerMapper.toDocument(request);
                    return playerRepository.save(document)
                            .map(playerMapper::toResponse);
                }));
    }

    public Mono<PlayerResponse> findById(String id) {
        return playerRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Player not found with id: " + id)))
                .map(playerMapper::toResponse);
    }

    public Flux<PlayerResponse> findAll() {
        return playerRepository.findAll()
                .map(playerMapper::toResponse);
    }

    public Mono<PageResponse<PlayerResponse>> findOnDemand(String sentence, int page, int size, String sortBy, String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Flux<PlayerDocument> flux;
        if (sentence != null && !sentence.isBlank()) {
            flux = playerRepository.findByNameContainingIgnoreCase(sentence);
        } else {
            flux = playerRepository.findAll();
        }

        return flux
                .skip(page * size)
                .take(size)
                .map(playerMapper::toResponse)
                .collectList()
                .flatMap(content -> playerRepository.count()
                        .map(total -> PageResponse.<PlayerResponse>builder()
                                .content(content)
                                .page(page)
                                .size(size)
                                .totalElements(total)
                                .totalPages((int) Math.ceil((double) total / size))
                                .first(page == 0)
                                .last(page >= (int) Math.ceil((double) total / size) - 1)
                                .sort(List.of(PageResponse.SortInfo.builder()
                                        .property(sortBy)
                                        .direction(direction)
                                        .ascending(Sort.Direction.ASC.name().equalsIgnoreCase(direction))
                                        .build()))
                                .build()));
    }

    public Mono<PlayerResponse> update(String id, PlayerRequest request) {
        return playerRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Player not found with id: " + id)))
                .flatMap(existing -> {
                    if (!existing.getEmail().equals(request.getEmail())) {
                        return playerRepository.findByEmail(request.getEmail())
                                .flatMap(other -> Mono.<PlayerDocument>error(new BusinessException("CONFLICT", "Email already registered")))
                                .switchIfEmpty(Mono.defer(() -> updatePlayer(existing, request)));
                    }
                    return updatePlayer(existing, request);
                });
    }

    private Mono<PlayerResponse> updatePlayer(PlayerDocument existing, PlayerRequest request) {
        existing.setName(request.getName());
        existing.setEmail(request.getEmail());
        return playerRepository.save(existing)
                .map(playerMapper::toResponse);
    }

    public Mono<Void> delete(String id) {
        return playerRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Player not found with id: " + id)))
                .flatMap(playerRepository::delete);
    }
}