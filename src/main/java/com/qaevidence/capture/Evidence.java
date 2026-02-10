package com.qaevidence.capture;

import java.awt.image.BufferedImage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Represents a single piece of QA evidence (screenshot with metadata).
 */
public class Evidence {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    private final String id;
    private final BufferedImage screenshot;
    private final LocalDateTime captureTime;
    private String notes;
    private String stepNumber;

    public Evidence(BufferedImage screenshot) {
        this.id = UUID.randomUUID().toString();
        this.screenshot = screenshot;
        this.captureTime = LocalDateTime.now();
        this.notes = "";
        this.stepNumber = "";
    }

    public String getId() {
        return id;
    }

    public BufferedImage getScreenshot() {
        return screenshot;
    }

    public LocalDateTime getCaptureTime() {
        return captureTime;
    }

    public String getFormattedTime() {
        return captureTime.format(FORMATTER);
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes : "";
    }

    public String getStepNumber() {
        return stepNumber;
    }

    public void setStepNumber(String stepNumber) {
        this.stepNumber = stepNumber != null ? stepNumber : "";
    }

    @Override
    public String toString() {
        return String.format("Evidence[time=%s, notes=%s]", getFormattedTime(), notes);
    }
}
