package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.entity.Otp;
import com.traveltour.traveltour2.repository.OtpRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpRepository otpRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final EmailService emailService;
    private static final int OTP_LENGTH = 6;
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final String REDIS_OTP_PREFIX = "otp:";

    @Transactional
    public void generateAndSendOtp(String email, String purpose) {
        otpRepository.deleteByEmailAndPurpose(email, purpose);

        String otpCode = generateOtpCode();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(OTP_EXPIRY_MINUTES);

        Otp otp = Otp.builder()
                .email(email)
                .code(otpCode)
                .purpose(purpose)
                .createdAt(now)
                .expiresAt(expiresAt)
                .verified(false)
                .attempts(0)
                .build();

        otpRepository.save(otp);

        String redisKey = REDIS_OTP_PREFIX + email + ":" + purpose;
        redisTemplate.opsForValue().set(redisKey, otpCode, OTP_EXPIRY_MINUTES, TimeUnit.MINUTES);

        sendOtpEmail(email, otpCode, purpose);

        log.info("OTP generated for email: {} with purpose: {}", email, purpose);
    }

    @Transactional
    public boolean verifyOtp(String email, String code, String purpose) {
        String redisKey = REDIS_OTP_PREFIX + email + ":" + purpose;
        String cachedOtp = redisTemplate.opsForValue().get(redisKey);

        if (cachedOtp != null && cachedOtp.equals(code)) {
            redisTemplate.delete(redisKey);
            markOtpAsVerified(email, code, purpose);
            log.info("OTP verified successfully for email: {}", email);
            return true;
        }

        Otp otp = otpRepository.findByEmailAndCodeAndPurposeAndVerifiedFalse(email, code, purpose)
                .orElse(null);

        if (otp == null) {
            log.warn("Invalid OTP for email: {}", email);
            return false;
        }

        otp.setAttempts(otp.getAttempts() + 1);
        otpRepository.save(otp);

        if (otp.isMaxAttemptsReached()) {
            log.warn("Max OTP attempts reached for email: {}", email);
            otpRepository.delete(otp);
            redisTemplate.delete(redisKey);
            return false;
        }

        if (otp.isExpired()) {
            log.warn("OTP expired for email: {}", email);
            otpRepository.delete(otp);
            redisTemplate.delete(redisKey);
            return false;
        }

        if (otp.getCode().equals(code)) {
            otp.setVerified(true);
            otpRepository.save(otp);
            redisTemplate.delete(redisKey);
            log.info("OTP verified successfully for email: {}", email);
            return true;
        }

        log.warn("Invalid OTP code for email: {}", email);
        return false;
    }

    private void markOtpAsVerified(String email, String code, String purpose) {
        otpRepository.findByEmailAndCodeAndPurposeAndVerifiedFalse(email, code, purpose)
                .ifPresent(otp -> {
                    otp.setVerified(true);
                    otpRepository.save(otp);
                });
    }

    private String generateOtpCode() {
        SecureRandom random = new SecureRandom();
        int otp = random.nextInt(900000) + 100000;
        return String.valueOf(otp);
    }

    private void sendOtpEmail(String email, String otpCode, String purpose) {
        emailService.sendOtpEmail(email, otpCode, purpose);
    }

    @Transactional
    public void cleanupExpiredOtps() {
        otpRepository.deleteByExpiresAtBefore(LocalDateTime.now());
        log.info("Cleaned up expired OTPs");
    }
}
