package com.dio.bingo.mapper;

import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.RoundRequest;
import com.dio.bingo.dto.response.RoundResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface RoundMapper {

    RoundMapper INSTANCE = Mappers.getMapper(RoundMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "drawnNumbers", ignore = true)
    @Mapping(target = "cardIds", ignore = true)
    @Mapping(target = "playerIds", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "winnerCardId", ignore = true)
    @Mapping(target = "winnerPlayerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "finishedAt", ignore = true)
    RoundDocument toDocument(RoundRequest request);

    RoundResponse toResponse(RoundDocument document);

    default RoundResponse.DrawnNumberResponse mapDrawnNumber(RoundDocument.DrawnNumber source) {
        if (source == null) return null;
        return RoundResponse.DrawnNumberResponse.builder()
                .number(source.getNumber())
                .drawnAt(source.getDrawnAt())
                .build();
    }

    default List<RoundResponse.DrawnNumberResponse> mapDrawnNumbers(List<RoundDocument.DrawnNumber> source) {
        if (source == null) return List.of();
        return source.stream().map(this::mapDrawnNumber).collect(Collectors.toList());
    }
}