package com.health.calendar.dto;

import java.time.*;

public class DateTimeFields {
    public int date;
    public int hours;
    public int minutes;
    public int seconds;
    public int month;
    public int year;
    public int day;
    public int timezoneOffset;
    public long time;
    public int nanos;

    public DateTimeFields(LocalDateTime ldt, ZoneId zoneId) {
        ZonedDateTime zdt = ldt.atZone(zoneId);
        this.date = ldt.getDayOfMonth();
        this.hours = ldt.getHour();
        this.minutes = ldt.getMinute();
        this.seconds = ldt.getSecond();
        this.month = ldt.getMonthValue();
        this.year = ldt.getYear() - 1900; // JavaScript-style year
        this.day = zdt.getDayOfWeek().getValue(); // 1=Mon, 7=Sun
        this.nanos = ldt.getNano();
        this.timezoneOffset = zoneId.getRules().getOffset(ldt).getTotalSeconds() / 60;
        this.time = zdt.toInstant().toEpochMilli();
    }
}

