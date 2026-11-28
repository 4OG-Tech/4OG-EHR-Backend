package com.health.common.service;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.health.util.CurrentUserUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class LocalDateTimeSerializer extends JsonSerializer<LocalDateTime> {
    @Override
    public void serialize(LocalDateTime dateTime, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (dateTime == null) {
            gen.writeNull();
            return;
        }

        // Serialize the LocalDateTime without converting it to UTC
        gen.writeStartObject();
        gen.writeNumberField("date", dateTime.getDayOfMonth());
        gen.writeNumberField("day", dateTime.getDayOfWeek().getValue() % 7); // Sunday=0
        gen.writeNumberField("hours", dateTime.getHour());
        gen.writeNumberField("minutes", dateTime.getMinute());
        gen.writeNumberField("month", dateTime.getMonthValue() - 1); // 0-indexed like JS
        gen.writeNumberField("nanos", dateTime.getNano());
        gen.writeNumberField("seconds", dateTime.getSecond());
        gen.writeNumberField("time", dateTime.atZone(ZoneId.of(CurrentUserUtils.getTimeZone())).toInstant().toEpochMilli());
        gen.writeNumberField("timezoneOffset", 0);
        gen.writeNumberField("year", dateTime.getYear() - 1900);
        gen.writeEndObject();
    }
}