package com.dio.bingo.config;

import com.mongodb.reactivestreams.client.MongoClients;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractReactiveMongoConfiguration;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.mapping.event.ValidatingMongoEventListener;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoAuditing;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;

@Configuration
@EnableReactiveMongoAuditing
public class MongoConfig extends AbstractReactiveMongoConfiguration {

    @Override
    protected String getDatabaseName() {
        return "bingo";
    }

    @Override
    public MongoClients reactiveMongoClient() {
        return MongoClients.create();
    }

    @Override
    public MongoCustomConversions customConversions() {
        return new MongoCustomConversions(Arrays.asList(
                new LocalDateTimeToOffsetDateTimeConverter(),
                new OffsetDateTimeToLocalDateTimeConverter()
        ));
    }

    @Override
    public ValidatingMongoEventListener validatingMongoEventListener() {
        return new ValidatingMongoEventListener(validator());
    }

    static class LocalDateTimeToOffsetDateTimeConverter implements org.springframework.core.convert.converter.Converter<LocalDateTime, OffsetDateTime> {
        @Override
        public OffsetDateTime convert(LocalDateTime source) {
            return source != null ? source.atOffset(ZoneOffset.UTC) : null;
        }
    }

    static class OffsetDateTimeToLocalDateTimeConverter implements org.springframework.core.convert.converter.Converter<OffsetDateTime, LocalDateTime> {
        @Override
        public LocalDateTime convert(OffsetDateTime source) {
            return source != null ? source.toLocalDateTime() : null;
        }
    }
}