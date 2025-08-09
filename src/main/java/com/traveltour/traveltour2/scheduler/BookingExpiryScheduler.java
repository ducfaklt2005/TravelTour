package com.traveltour.traveltour2.scheduler;

import com.traveltour.traveltour2.entity.*;
import com.traveltour.traveltour2.repository.*;
import com.traveltour.traveltour2.service.AuditLogService;
import com.traveltour.traveltour2.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingExpiryScheduler {

    private final BookingRepository bookingRepository;
    private final BookingDetailRepository bookingDetailRepository;
    private final SeatRepository seatRepository;
    private final TourSlotRepository tourSlotRepository;
    private final PromotionRepository promotionRepository;
    private final RedisService redisService;
    private final AuditLogService auditLogService;

    /**
     * Run every 5 minutes to release expired bookings
     */
    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void releaseExpiredBookings() {
        log.info("Running booking expiry job...");

        LocalDateTime expiryTime = LocalDateTime.now().minusMinutes(30);

        List<Booking> expiredBookings = bookingRepository.findExpiredBookings("PENDING", expiryTime);

        log.info("Found {} expired bookings", expiredBookings.size());

        for (Booking booking : expiredBookings) {
            try {
                releaseExpiredBooking(booking);
            } catch (Exception e) {
                log.error("Failed to release booking: {}", booking.getId(), e);
            }
        }

        log.info("Booking expiry job completed");
    }

    /**
     * Release a single expired booking
     */
    @Transactional
    public void releaseExpiredBooking(Booking booking) {
        log.info("Releasing expired booking: {}", booking.getId());

        // 1. Get BookingDetails
        List<BookingDetail> details = bookingDetailRepository.findByBookingId(booking.getId());

        if (details.isEmpty()) {
            log.warn("No booking details found for booking: {}", booking.getId());
            return;
        }

        // 2. Get Seats
        List<Long> seatIds = new ArrayList<>();
        for (BookingDetail detail : details) {
            seatIds.add(detail.getSeat().getId());
        }

        List<Seat> seats = seatRepository.findAllById(seatIds);

        if (seats.isEmpty()) {
            log.warn("No seats found for booking: {}", booking.getId());
            return;
        }

        // 3. Get TourSlot
        TourSlot slot = seats.get(0).getSlot();

        // 4. SADD back to Redis
        Set<String> seatCodes = new HashSet<>();
        for (Seat seat : seats) {
            seatCodes.add(seat.getSeatCode());
        }
        redisService.releaseSeats(slot.getId(), seatCodes);

        // 5. Update Seats status
        for (Seat seat : seats) {
            seat.setStatus("AVAILABLE");
        }
        seatRepository.saveAll(seats);

        // 6. Update TourSlot seats count
        slot.setAvailableSeats(slot.getAvailableSeats() + booking.getNumberOfPeople());
        slot.setBookedSeats(slot.getBookedSeats() - booking.getNumberOfPeople());
        tourSlotRepository.save(slot);

        // 7. Update BookingDetails status
        for (BookingDetail detail : details) {
            detail.setStatus("EXPIRED");
        }
        bookingDetailRepository.saveAll(details);

        // 8. Update Booking status
        booking.setStatus("EXPIRED");
        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        // 9. Revert Promotion usage
        if (booking.getPromotion() != null) {
            Promotion promotion = booking.getPromotion();
            promotion.setUsageCount(Math.max(0, promotion.getUsageCount() - 1));
            promotionRepository.save(promotion);
        }

        // 10. Remove booking expiry from Redis
        redisService.removeBookingExpiry(booking.getId());

        // 11. Audit log
        auditLogService.log("EXPIRE", "BOOKING", booking.getId().toString(), null);

        log.info("Released expired booking: {}", booking.getId());
    }
}
