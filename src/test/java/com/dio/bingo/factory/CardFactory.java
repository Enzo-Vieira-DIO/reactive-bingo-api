package com.dio.bingo.factory;

import com.dio.bingo.document.BingoCardDocument;
import com.dio.bingo.document.RoundDocument;
import com.dio.bingo.dto.request.CardGenerateRequest;
import com.github.javafaker.Faker;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class CardFactory {

    private static final Faker FAKER = new Faker();
    private static final Random RANDOM = new Random();

    public static CardGenerateRequest cardGenerateRequest(String playerId, RoundDocument round) {
        int totalNumbers = round.getCardSize() * round.getCardSize();
        Set<Integer> numbers = new HashSet<>();
        while (numbers.size() < totalNumbers) {
            numbers.add(FAKER.number().numberBetween(1, round.getNumbersRange()));
        }
        return CardGenerateRequest.builder()
                .playerId(playerId)
                .numbers(new ArrayList<>(numbers))
                .build();
    }

    public static CardGenerateRequest cardGenerateRequest(String playerId, int cardSize, int numbersRange) {
        int totalNumbers = cardSize * cardSize;
        Set<Integer> numbers = new HashSet<>();
        while (numbers.size() < totalNumbers) {
            numbers.add(FAKER.number().numberBetween(1, numbersRange));
        }
        return CardGenerateRequest.builder()
                .playerId(playerId)
                .numbers(new ArrayList<>(numbers))
                .build();
    }

    public static BingoCardDocument bingoCardDocument(String roundId, String playerId, RoundDocument round) {
        int totalNumbers = round.getCardSize() * round.getCardSize();
        Set<Integer> numbers = new HashSet<>();
        while (numbers.size() < totalNumbers) {
            numbers.add(FAKER.number().numberBetween(1, round.getNumbersRange()));
        }

        List<List<Integer>> grid = buildGrid(new ArrayList<>(numbers), round.getCardSize());

        BingoCardDocument document = BingoCardDocument.builder()
                .roundId(roundId)
                .playerId(playerId)
                .numbers(new ArrayList<>(numbers))
                .grid(grid)
                .completed(false)
                .markedNumbers(new ArrayList<>())
                .build();
        return document;
    }

    public static BingoCardDocument completedBingoCardDocument(String roundId, String playerId, RoundDocument round) {
        BingoCardDocument document = bingoCardDocument(roundId, playerId, round);
        document.setCompleted(true);
        document.setCompletedAt(java.time.LocalDateTime.now());
        // Mark all numbers in first row to make it complete
        Set<Integer> firstRow = new HashSet<>(document.getGrid().get(0));
        document.setMarkedNumbers(new ArrayList<>(firstRow));
        return document;
    }

    private static List<List<Integer>> buildGrid(List<Integer> numbers, int cardSize) {
        List<Integer> shuffled = new ArrayList<>(numbers);
        Collections.shuffle(shuffled, RANDOM);

        List<List<Integer>> grid = new ArrayList<>();
        int index = 0;
        for (int i = 0; i < cardSize; i++) {
            List<Integer> row = new ArrayList<>();
            for (int j = 0; j < cardSize; j++) {
                row.add(shuffled.get(index++));
            }
            grid.add(row);
        }
        return grid;
    }
}