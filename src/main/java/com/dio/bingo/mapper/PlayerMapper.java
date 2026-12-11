package com.dio.bingo.mapper;

import com.dio.bingo.document.PlayerDocument;
import com.dio.bingo.dto.request.PlayerRequest;
import com.dio.bingo.dto.response.PlayerResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface PlayerMapper {

    PlayerMapper INSTANCE = Mappers.getMapper(PlayerMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    PlayerDocument toDocument(PlayerRequest request);

    PlayerResponse toResponse(PlayerDocument document);
}