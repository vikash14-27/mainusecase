package com.training.service;

import com.training.model.Usage;
import com.training.repository.UsageRepository;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Random;

public class UsageServiceImpl implements UsageService {

    private final UsageRepository usageRepository;
    private final Random random = new Random();

    public UsageServiceImpl(UsageRepository usageRepository) {
        this.usageRepository = usageRepository;
    }

    @Override
    public void addUsageRecord(String subscriptionId, LocalDateTime timestamp, double dataGb, int voiceMinutes, int smsCount, boolean isRoaming, boolean isInternational, boolean isNightTime) {
        Usage usage = new Usage(subscriptionId, timestamp, dataGb, voiceMinutes, smsCount, isRoaming, isInternational, isNightTime);
        // In a real system, you might add validation here
        usageRepository.save(usage);
    }

    @Override
    public void simulateDefaultMonthlyUsage(String subscriptionId, YearMonth billingCycle) {
        // Create 3 to 5 random usage records for the month
        int recordsToCreate = 3 + random.nextInt(3);

        for (int i = 0; i < recordsToCreate; i++) {
            int day = 1 + random.nextInt(billingCycle.lengthOfMonth());
            int hour = random.nextInt(24);
            int minute = random.nextInt(60);
            LocalDateTime timestamp = billingCycle.atDay(day).atTime(hour, minute);

            double dataGb = Math.round(random.nextDouble() * 10 * 100.0) / 100.0; // 0.0 to 10.0 GB
            int voiceMinutes = random.nextInt(120); // 0 to 119 minutes
            int smsCount = random.nextInt(50);

            // Make roaming and international usage less common
            boolean isRoaming = random.nextInt(10) == 0; // 10% chance
            boolean isInternational = isRoaming && random.nextInt(5) == 0; // 2% chance overall
            boolean isNightTime = hour < 6;

            addUsageRecord(subscriptionId, timestamp, dataGb, voiceMinutes, smsCount, isRoaming, isInternational, isNightTime);
        }
    }
    @Override
    public List<Usage> findUsageBySubscription(String subscriptionId) {
        return usageRepository.findBySubscriptionId(subscriptionId);
    }
}