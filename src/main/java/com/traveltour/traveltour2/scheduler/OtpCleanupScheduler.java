package com.traveltour.traveltour2.scheduler;

import com.traveltour.traveltour2.service.OtpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OtpCleanupScheduler {

    private final OtpService otpService;

    @Scheduled(cron = "0 */15 * * * *")
    public void cleanupExpiredOtps() {
        log.info("Running OTP cleanup job");
        otpService.cleanupExpiredOtps();
        log.info("OTP cleanup job completed");
    }
}
