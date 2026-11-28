package com.health.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Maps a UTC {@link LocalDateTime} to a string column holding ISO-8601 values such as
 * {@code 2026-09-23T12:30:00Z}. Reads also accept offset values and the legacy
 * {@code yyyy-MM-dd HH:mm:ss} format.
 */
@Converter
public class UtcTimestampStringConverter implements AttributeConverter<LocalDateTime, String> {

    private static final DateTimeFormatter LEGACY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss[.SSSSSS]");

    @Override
    public String convertToDatabaseColumn(LocalDateTime attribute) {
        return attribute == null ? null : DateTimeFormatter.ISO_INSTANT.format(attribute.toInstant(ZoneOffset.UTC));
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        String value = dbData.trim();
        try {
            if (value.endsWith("Z")) {
                return LocalDateTime.ofInstant(Instant.parse(value), ZoneOffset.UTC);
            }
            if (value.indexOf('T') > 0 && (value.lastIndexOf('+') > 10 || value.lastIndexOf('-') > 10)) {
                return OffsetDateTime.parse(value).withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
            }
            if (value.indexOf('T') > 0) {
                return LocalDateTime.parse(value);
            }
            return LocalDateTime.parse(value, LEGACY_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Unparseable UTC timestamp: " + dbData, e);
        }
    }
}
