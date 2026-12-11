package com.dio.bingo.mapper;

import com.dio.bingo.document.BingoCardDocument;
import com.dio.bingo.dto.response.BingoCardResponse;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CardMapper {

    CardMapper INSTANCE = Mappers.getMapper(CardMapper.class);

    BingoCardResponse toResponse(BingoCardDocument document);
}