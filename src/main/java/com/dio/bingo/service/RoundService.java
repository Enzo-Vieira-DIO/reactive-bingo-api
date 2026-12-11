package com.dio.bingo.service;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.RoundRequest;
import com.dio.bingo.dto.response.PageResponse;
import com.dio.bingo.dto.response.RoundResponse;
import com.dio.bingo.exception.BusinessException;
import com.dio.bingo.mapper.RoundMapper;
import com.dio.bingo.repository.RoundRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoundService {

    private final RoundRepository roundRepository;
    private final RoundMapper roundMapper;

    public Mono<RoundResponse> create(RoundRequest request) {
        RoundDocument document = roundMapper.toDocument(request);
        document.setStatus(RoundDocument.RoundStatus.WAITING);
        return roundRepository.save(document)
                .map(roundMapper::toResponse);
    }

    public Mono<RoundResponse> findById(String id) {
        return roundRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + id)))
                .map(roundMapper::toResponse);
    }

    public Flux<RoundResponse> findAll() {
        return roundRepository.findAll()
                .map(roundMapper::toResponse);
    }

    public Mono<PageResponse<RoundResponse>> findOnDemand(RoundDocument.RoundStatus status, int page, int size, String sortBy, String direction) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        PageRequest pageRequest = PageRequest.of(page, size, sort);

        Flux<RoundDocument> flux;
        if (status != null) {
            flux = roundRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            flux = roundRepository.findAll();
        }

        return flux
                .skip(page * size)
                .take(size)
                .map(roundMapper::toResponse)
                .collectList()
                .flatMap(content -> roundRepository.count()
                        .map(total -> PageResponse.<RoundResponse>builder()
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

    public Mono<RoundResponse> startRound(String id) {
        return roundRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + id)))
                .flatMap(round -> {
                    if (round.getStatus() != RoundDocument.RoundStatus.WAITING) {
                        return Mono.error(new BusinessException("CONFLICT", "Round cannot be started, current status: " + round.getStatus()));
                    }
                    round.setStatus(RoundDocument.RoundStatus.IN_PROGRESS);
                    round.setStartedAt(LocalDateTime.now());
                    return roundRepository.save(round)
                            .map(roundMapper::toResponse);
                });
    }

    public Mono<RoundResponse> finishRound(String id) {
        return roundRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + id)))
                .flatMap(round -> {
                    if (round.getStatus() != RoundDocument.RoundStatus.IN_PROGRESS) {
                        return Mono.error(new BusinessException("CONFLICT", "Round cannot be finished, current status: " + round.getStatus()));
                    }
                    round.setStatus(RoundDocument.RoundStatus.FINISHED);
                    round.setFinishedAt(LocalDateTime.now());
                    return roundRepository.save(round)
                            .map(roundMapper::toResponse);
                });
    }

    public Mono<RoundResponse> update(String id, RoundRequest request) {
        return roundRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + id)))
                .flatMap(existing -> {
                    existing.setName(request.getName());
                    existing.setDescription(request.getDescription());
                    existing.setMaxPlayers(request.getMaxPlayers());
                    existing.setCardSize(request.getCardSize());
                    existing.setNumbersRange(request.getNumbersRange());
                    return roundRepository.save(existing)
                            .map(roundMapper::toResponse);
                });
    }

    public Mono<Void> delete(String id) {
        return roundRepository.findById(id)
                .switchIfEmpty(Mono.error(new BusinessException("NOT_FOUND", "Round not found with id: " + id)))
                .flatMap(roundRepository::delete);
    }
}