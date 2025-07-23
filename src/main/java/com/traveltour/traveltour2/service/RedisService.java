package com.traveltour.traveltour2.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisService {

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Initialize seat availability for a slot
     */
    public void initializeSlotSeats(Long slotId, Set<String> seatCodes) {
        String key = getSlotKey(slotId);
        for (String seatCode : seatCodes) {
            redisTemplate.opsForSet().add(key, seatCode);
        }
        log.info("Initialized {} seats for slot {} in Redis", seatCodes.size(), slotId);
    }

    /**
     * Reserve seats from Redis (SPOP - atomic operation)
     */
    public List<String> reserveSeats(Long slotId, int numberOfSeats) {
        String key = getSlotKey(slotId);
        List<String> reservedSeats = redisTemplate.opsForSet().pop(key, numberOfSeats); // deo hieu kieu gi opsForSet nhung lai tra ve List dit me redis

        if (reservedSeats != null && !reservedSeats.isEmpty()) {
            log.info("Reserved {} seats from slot {}", reservedSeats.size(), slotId);
        }

        return reservedSeats;
    }

    /**
     * Release seats back to Redis (SADD)
     */
    public void releaseSeats(Long slotId, Collection<String> seatCodes) {
        String key = getSlotKey(slotId);
        for (String seatCode : seatCodes) {
            redisTemplate.opsForSet().add(key, seatCode);
        }
        log.info("Released {} seats back to slot {}", seatCodes.size(), slotId);
    }

    /**
     * Get count of available seats
     */
    public Long getAvailableSeatsCount(Long slotId) {
        String key = getSlotKey(slotId);
        return redisTemplate.opsForSet().size(key);
    }

    /**
     * Check if seat exists in available set
     */
    public Boolean isSeatAvailable(Long slotId, String seatCode) {
        String key = getSlotKey(slotId);
        return redisTemplate.opsForSet().isMember(key, seatCode);
    }

    /**
     * Get all available seats for a slot
     */
    public Set<String> getAllAvailableSeats(Long slotId) {
        String key = getSlotKey(slotId);
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * Clear all seats for a slot
     */
    public void clearSlotSeats(Long slotId) {
        String key = getSlotKey(slotId);
        redisTemplate.delete(key);
        log.info("Cleared all seats for slot {}", slotId);
    }

    /**
     * Set expiry time for booking (used for 30-minute reservation)
     */
    public void setBookingExpiry(Long bookingId, long minutes) {
        String key = getBookingKey(bookingId);
        redisTemplate.opsForValue().set(key, "PENDING", minutes, TimeUnit.MINUTES);
        log.info("Set expiry for booking {} - {} minutes", bookingId, minutes);
    }

    /**
     * Check if booking is still valid (not expired)
     */
    public Boolean isBookingValid(Long bookingId) {
        String key = getBookingKey(bookingId);
        return redisTemplate.hasKey(key);
    }

    /**
     * Remove booking expiry (when confirmed or cancelled)
     */
    public void removeBookingExpiry(Long bookingId) {
        String key = getBookingKey(bookingId);
        redisTemplate.delete(key);
        log.info("Removed expiry for booking {}", bookingId);
    }

    private String getSlotKey(Long slotId) {
        return "slot:" + slotId + ":available";
    }

    private String getBookingKey(Long bookingId) {
        return "booking:" + bookingId + ":expiry";
    }
}
