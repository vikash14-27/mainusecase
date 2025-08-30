package com.training.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Usage {
    private final String usageId;
    private final String subscriptionId;
    private final LocalDateTime timestamp;
    private double dataGb;
    private int voiceMinutes;
    private int smsCount;
    // Usage context flags
    private boolean isRoaming;
    private boolean isInternational;
    private boolean isNightTime;

    public Usage(String subscriptionId, LocalDateTime timestamp, double dataGb, int voiceMinutes, int smsCount, boolean isRoaming, boolean isInternational, boolean isNightTime) {
        this.usageId = UUID.randomUUID().toString();
        this.subscriptionId = subscriptionId;
        this.timestamp = timestamp;
        this.dataGb = dataGb;
        this.voiceMinutes = voiceMinutes;
        this.smsCount = smsCount;
        this.isRoaming = isRoaming;
        this.isInternational = isInternational;
        this.isNightTime = isNightTime;
    }

    // --- Getters ---
    public String getUsageId() { return usageId; }
    public String getSubscriptionId() { return subscriptionId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getDataGb() { return dataGb; }
    public int getVoiceMinutes() { return voiceMinutes; }
    public int getSmsCount() { return smsCount; }
    public boolean isRoaming() { return isRoaming; }
    public boolean isInternational() { return isInternational; }
    public boolean isNightTime() { return isNightTime; }
}