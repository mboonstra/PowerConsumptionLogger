package com.example.powerconsumption.common;

import java.time.LocalDateTime;

/**
 * DTO for requesting data within a time range.
 */
public class TimeRangeRequest {
    private LocalDateTime from;
    private LocalDateTime to;

    public TimeRangeRequest() {
    }

    public TimeRangeRequest(LocalDateTime from, LocalDateTime to) {
        this.from = from;
        this.to = to;
    }

    public LocalDateTime getFrom() {
        return from;
    }

    public void setFrom(LocalDateTime from) {
        this.from = from;
    }

    public LocalDateTime getTo() {
        return to;
    }

    public void setTo(LocalDateTime to) {
        this.to = to;
    }
}
