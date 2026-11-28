package com.health.common.service;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.TimeZone;

public class TimestampSerializer extends JsonSerializer<Timestamp> {
    @Override
    public void serialize(Timestamp timestamp, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (timestamp == null) {
            gen.writeNull();
            return;
        }

        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTimeInMillis(timestamp.getTime());

        gen.writeStartObject();
        gen.writeNumberField("date", calendar.get(Calendar.DATE));
        gen.writeNumberField("day", calendar.get(Calendar.DAY_OF_WEEK) - 1);
        gen.writeNumberField("hours", calendar.get(Calendar.HOUR_OF_DAY));
        gen.writeNumberField("minutes", calendar.get(Calendar.MINUTE));
        gen.writeNumberField("month", calendar.get(Calendar.MONTH));
        gen.writeNumberField("nanos", timestamp.getNanos());
        gen.writeNumberField("seconds", calendar.get(Calendar.SECOND));
        gen.writeNumberField("time", timestamp.getTime());
        gen.writeNumberField("timezoneOffset", calendar.getTimeZone().getRawOffset() / (60 * 1000));
        gen.writeNumberField("year", calendar.get(Calendar.YEAR) - 1900);
        gen.writeEndObject();
    }
}

