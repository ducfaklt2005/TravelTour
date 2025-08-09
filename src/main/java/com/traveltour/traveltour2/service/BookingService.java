package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.dto.MessageResponse;
import com.traveltour.traveltour2.dto.booking.request.PassengerInfo;
import com.traveltour.traveltour2.dto.booking.request.PaymentRequest;
import com.traveltour.traveltour2.dto.booking.request.ReserveSeatsRequest;
import com.traveltour.traveltour2.dto.booking.request.UpdatePassengerRequest;
import com.traveltour.traveltour2.dto.booking.response.*;
import com.traveltour.traveltour2.entity.*;
import com.traveltour.traveltour2.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingDetailRepository bookingDetailRepository;
    private final TourSlotRepository tourSlotRepository;
    private final SeatRepository seatRepository;
    private final PromotionRepository promotionRepository;
    private final TourRepository tourRepository;
    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final TicketRepository ticketRepository;
    private final RedisService redisService;
    private final AuditLogService auditLogService;
    private final EmailService emailService;

    @Transactional
    public ReserveSeatsResponse reserveSeats(ReserveSeatsRequest request, User currentUser) {
        log.info("User {} reserving {} seats for slot {}", currentUser.getId(), request.getNumberOfPeople(), request.getSlotId());

        TourSlot slot = tourSlotRepository.findById(request.getSlotId())
            .orElseThrow(() -> new RuntimeException("Tour slot not found"));

        if (!"AVAILABLE".equals(slot.getStatus())) {
            throw new RuntimeException("Tour slot is not available");
        }

        if (slot.getAvailableSeats() < request.getNumberOfPeople()) {
            throw new RuntimeException("Not enough seats available. Only " + slot.getAvailableSeats() + " seats remaining.");
        }

        List<String> reservedSeatCodes = redisService.reserveSeats(request.getSlotId(), request.getNumberOfPeople());

        if (reservedSeatCodes == null || reservedSeatCodes.size() < request.getNumberOfPeople()) {
            throw new RuntimeException("Unable to reserve seats. Race condition detected. Please try again.");
        }

        List<Seat> reservedSeats = seatRepository.findBySeatCodeIn(reservedSeatCodes);
        if (reservedSeats.size() != request.getNumberOfPeople()) {
            redisService.releaseSeats(request.getSlotId(), reservedSeatCodes);
            throw new RuntimeException("Seat data inconsistency. Please try again.");
        }

        Promotion promotion = null;
        BigDecimal discountAmount = BigDecimal.ZERO;

        if (request.getPromotionCode() != null && !request.getPromotionCode().isEmpty()) {
            promotion = validateAndApplyPromotion(request.getPromotionCode(), slot.getTour().getId());

            Tour tour = slot.getTour();
            BigDecimal totalPrice = tour.getPrice().multiply(BigDecimal.valueOf(request.getNumberOfPeople()));
            discountAmount = totalPrice
                .multiply(promotion.getDiscountPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        Tour tour = slot.getTour();
        BigDecimal totalAmount = tour.getPrice().multiply(BigDecimal.valueOf(request.getNumberOfPeople()));
        BigDecimal finalAmount = totalAmount.subtract(discountAmount);

        Booking booking = Booking.builder()
            .customer(currentUser)
            .promotion(promotion)
            .bookingDate(LocalDateTime.now())
            .numberOfPeople(request.getNumberOfPeople())
            .totalAmount(finalAmount)
            .discountAmount(discountAmount)
            .status("PENDING")
            .paymentStatus("UNPAID")
            .build();

        bookingRepository.save(booking);

        List<BookingDetail> details = new ArrayList<>();
        List<ReservedSeatInfo> seatInfos = new ArrayList<>();

        for (Seat seat : reservedSeats) {
            BookingDetail detail = BookingDetail.builder()
                .booking(booking)
                .seat(seat)
                .reservedAt(LocalDateTime.now())
                .status("RESERVED")
                .build();
            bookingDetailRepository.save(detail);
            details.add(detail);

            seatInfos.add(ReservedSeatInfo.builder()
                .seatId(seat.getId())
                .seatCode(seat.getSeatCode())
                .seatNumber(seat.getSeatNumber())
                .detailId(detail.getId())
                .build());
        }

        for (Seat seat : reservedSeats) {
            seat.setStatus("RESERVED");
        }
        seatRepository.saveAll(reservedSeats);

        slot.setAvailableSeats(slot.getAvailableSeats() - request.getNumberOfPeople());
        slot.setBookedSeats(slot.getBookedSeats() + request.getNumberOfPeople());
        tourSlotRepository.save(slot);

        if (promotion != null) {
            promotion.setUsageCount(promotion.getUsageCount() + 1);
            promotionRepository.save(promotion);
        }

        redisService.setBookingExpiry(booking.getId(), 30);
        auditLogService.log("CREATE", "BOOKING", booking.getId().toString(), currentUser);

        log.info("Booking {} created successfully for user {}", booking.getId(), currentUser.getId());

        try {
            sendPaymentReminderEmail(booking, currentUser, slot, 30);
        } catch (Exception e) {
            log.error("Failed to queue payment reminder email for booking {}: {}", booking.getId(), e.getMessage());
        }

        return ReserveSeatsResponse.builder()
            .success(true)
            .bookingId(booking.getId())
            .status(booking.getStatus())
            .reservedSeats(seatInfos)
            .totalAmount(totalAmount)
            .discountAmount(discountAmount)
            .finalAmount(finalAmount)
            .expiresAt(LocalDateTime.now().plusMinutes(30))
            .message("Seats reserved for 30 minutes. Please complete passenger info and payment.")
            .build();
    }

    @Transactional
    public MessageResponse updatePassengerInfo(Long bookingId, UpdatePassengerRequest request, User currentUser) {
        log.info("User {} updating passenger info for booking {}", currentUser.getId(), bookingId);

        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getCustomer().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException("Cannot update confirmed or expired booking");
        }

        if (!redisService.isBookingValid(bookingId)) {
            throw new RuntimeException("Booking has expired");
        }

        List<BookingDetail> existingDetails = bookingDetailRepository.findByBookingId(bookingId);
        if (existingDetails.size() != request.getPassengers().size()) {
            throw new RuntimeException("Passenger count mismatch");
        }

        for (PassengerInfo passenger : request.getPassengers()) {
            BookingDetail detail = bookingDetailRepository.findById(passenger.getDetailId())
                .orElseThrow(() -> new RuntimeException("Booking detail not found"));

            if (!detail.getBooking().getId().equals(bookingId)) {
                throw new RuntimeException("Detail does not belong to this booking");
            }

            detail.setParticipantName(passenger.getParticipantName());
            detail.setParticipantEmail(passenger.getParticipantEmail());
            detail.setParticipantPhone(passenger.getParticipantPhone());
            detail.setAge(passenger.getAge());
            detail.setGender(passenger.getGender());
            detail.setSpecialRequest(passenger.getSpecialRequest());

            bookingDetailRepository.save(detail);
        }

        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        auditLogService.log("UPDATE", "BOOKING", bookingId.toString(), currentUser);

        log.info("Passenger info updated for booking {}", bookingId);

        return MessageResponse.builder()
            .success(true)
            .message("Passenger information updated successfully")
            .build();
    }

    @Transactional(readOnly = true)
    public BookingDetailResponse getBookingDetail(Long bookingId, User currentUser) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getCustomer().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().name().equals("ADMIN") &&
            !currentUser.getRole().name().equals("EMPLOYEE")) {
            throw new RuntimeException("Access denied");
        }

        return buildBookingDetailResponse(booking);
    }

    @Transactional(readOnly = true)
    public Page<BookingDetailResponse> getMyBookings(Long customerId, String status, Pageable pageable) {
        Page<Booking> bookings;

        if (status != null && !status.isEmpty()) {
            bookings = bookingRepository.findByCustomerIdAndStatus(customerId, status, pageable);
        } else {
            bookings = bookingRepository.findByCustomerId(customerId, pageable);
        }

        return bookings.map(this::buildBookingDetailResponse);
    }

    @Transactional(readOnly = true)
    public Page<BookingDetailResponse> getAllBookings(Pageable pageable) {
        return bookingRepository.findAll(pageable).map(this::buildBookingDetailResponse);
    }

    @Transactional
    public BookingDetailResponse processPayment(Long bookingId, PaymentRequest request, User currentUser) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getCustomer().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Access denied");
        }

        if ("PAID".equals(booking.getPaymentStatus()) || "CONFIRMED".equals(booking.getStatus())) {
            throw new RuntimeException("Đơn đặt chỗ này đã được thanh toán trước đó.");
        }

        if ("CANCELLED".equals(booking.getStatus()) || "EXPIRED".equals(booking.getStatus())) {
            throw new RuntimeException("Đơn đặt chỗ đã hủy hoặc hết hạn giữ chỗ.");
        }

        List<BookingDetail> details = bookingDetailRepository.findByBookingId(bookingId);
        if (details.isEmpty()) {
            throw new RuntimeException("Không tìm thấy thông tin ghế cho đơn đặt chỗ.");
        }

        LocalDateTime now = LocalDateTime.now();
        String txRef = "TXN-" + bookingId + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Payment payment = Payment.builder()
            .booking(booking)
            .amount(booking.getTotalAmount())
            .method(request.getMethod())
            .transactionRef(txRef)
            .paymentDate(now)
            .build();
        payment = paymentRepository.save(payment);

        String invoiceNo = String.format("INV-%d-%05d", now.getYear(), payment.getId());
        String customerJson = String.format(
            "{\"fullName\":\"%s\",\"email\":\"%s\",\"phone\":\"%s\"}",
            booking.getCustomer().getFullName(),
            booking.getCustomer().getEmail(),
            booking.getCustomer().getPhoneNumber()
        );
        Invoice invoice = Invoice.builder()
            .payment(payment)
            .invoiceNumber(invoiceNo)
            .issueDate(now)
            .totalAmount(booking.getTotalAmount())
            .customerInfo(customerJson)
            .build();
        invoiceRepository.save(invoice);

        TourSlot slot = details.get(0).getSeat().getSlot();
        for (BookingDetail detail : details) {
            if (detail.getParticipantName() == null || detail.getParticipantName().isBlank()) {
                detail.setParticipantName(booking.getCustomer().getFullName());
                detail.setParticipantEmail(booking.getCustomer().getEmail());
                detail.setParticipantPhone(booking.getCustomer().getPhoneNumber());
            }
            detail.setStatus("CONFIRMED");
            bookingDetailRepository.save(detail);

            Seat seat = detail.getSeat();
            seat.setStatus("BOOKED");
            seatRepository.save(seat);

            String ticketNo = String.format("TKT-%d-%02d", bookingId, seat.getSeatNumber());
            String qrData = String.format("TRAVELTOUR|%s|%s|BOOKING-%d", ticketNo, seat.getSeatCode(), bookingId);
            if (ticketRepository.findByBookingDetailId(detail.getId()).isEmpty()) {
                Ticket ticket = Ticket.builder()
                    .bookingDetail(detail)
                    .ticketNumber(ticketNo)
                    .qrCode(qrData)
                    .issuedAt(now)
                    .validUntil(slot.getEndDateTime())
                    .status("ACTIVE")
                    .build();
                ticketRepository.save(ticket);
            }
        }

        booking.setStatus("CONFIRMED");
        booking.setPaymentStatus("PAID");
        booking.setUpdatedAt(now);
        bookingRepository.save(booking);

        redisService.removeBookingExpiry(bookingId);
        auditLogService.log("PAYMENT", "BOOKING", bookingId.toString(), currentUser);

        try {
            sendBookingConfirmationEmail(bookingId);
        } catch (Exception e) {
            log.warn("Could not queue booking confirmation email for {}: {}", bookingId, e.getMessage());
        }

        return buildBookingDetailResponse(booking);
    }

    @Transactional
    public MessageResponse cancelBooking(Long bookingId, User currentUser) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!booking.getCustomer().getId().equals(currentUser.getId()) &&
            !currentUser.getRole().name().equals("ADMIN")) {
            throw new RuntimeException("Access denied");
        }

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("Đơn đặt chỗ đã được hủy trước đó.");
        }

        List<BookingDetail> details = bookingDetailRepository.findByBookingId(bookingId);
        if (!details.isEmpty()) {
            TourSlot slot = details.get(0).getSeat().getSlot();
            List<String> seatCodes = new ArrayList<>();
            for (BookingDetail detail : details) {
                detail.setStatus("CANCELLED");
                bookingDetailRepository.save(detail);

                Seat seat = detail.getSeat();
                seat.setStatus("AVAILABLE");
                seatRepository.save(seat);
                seatCodes.add(seat.getSeatCode());

                ticketRepository.findByBookingDetailId(detail.getId()).ifPresent(t -> {
                    t.setStatus("CANCELLED");
                    ticketRepository.save(t);
                });
            }
            slot.setAvailableSeats(slot.getAvailableSeats() + details.size());
            slot.setBookedSeats(Math.max(0, slot.getBookedSeats() - details.size()));
            if ("FULL".equals(slot.getStatus()) && slot.getAvailableSeats() > 0) {
                slot.setStatus("AVAILABLE");
            }
            tourSlotRepository.save(slot);
            redisService.releaseSeats(slot.getId(), seatCodes);
        }

        booking.setStatus("CANCELLED");
        if ("PAID".equals(booking.getPaymentStatus())) {
            booking.setPaymentStatus("REFUNDED");
        }
        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);
        redisService.removeBookingExpiry(bookingId);
        auditLogService.log("CANCEL", "BOOKING", bookingId.toString(), currentUser);

        return MessageResponse.builder()
            .success(true)
            .message("Đã hủy đơn đặt chỗ và hoàn trả ghế về hệ thống.")
            .build();
    }

    private Promotion validateAndApplyPromotion(String code, Long tourId) {
        Promotion promotion = promotionRepository.findByCodeAndIsActive(code.trim().toUpperCase(), true)
            .orElseThrow(() -> new RuntimeException("Mã ưu đãi không hợp lệ hoặc đã hết hiệu lực"));

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(promotion.getStartDate()) || now.isAfter(promotion.getEndDate())) {
            throw new RuntimeException("Mã ưu đãi đã hết hạn");
        }

        if (promotion.getUsageCount() >= promotion.getUsageLimit()) {
            throw new RuntimeException("Mã ưu đãi đã hết lượt sử dụng");
        }

        return promotion;
    }

    private BookingDetailResponse buildBookingDetailResponse(Booking booking) {
        List<BookingDetail> details = bookingDetailRepository.findByBookingId(booking.getId());

        List<PassengerDetail> passengers = new ArrayList<>();
        for (BookingDetail detail : details) {
            Seat seat = detail.getSeat();
            Optional<Ticket> ticketOpt = ticketRepository.findByBookingDetailId(detail.getId());

            PassengerDetail passenger = PassengerDetail.builder()
                .detailId(detail.getId())
                .participantName(detail.getParticipantName())
                .participantEmail(detail.getParticipantEmail())
                .participantPhone(detail.getParticipantPhone())
                .age(detail.getAge())
                .gender(detail.getGender())
                .specialRequest(detail.getSpecialRequest())
                .seat(SeatInfo.builder()
                    .seatCode(seat.getSeatCode())
                    .seatNumber(seat.getSeatNumber())
                    .build())
                .ticket(ticketOpt.map(t -> TicketInfo.builder()
                    .ticketId(t.getId())
                    .ticketNumber(t.getTicketNumber())
                    .qrCode(t.getQrCode())
                    .status(t.getStatus())
                    .build()).orElse(null))
                .build();

            passengers.add(passenger);
        }

        Seat firstSeat = details.get(0).getSeat();
        TourSlot slot = firstSeat.getSlot();
        Tour tour = slot.getTour();
        User guide = slot.getAssignedGuide();

        Optional<Payment> paymentOpt = paymentRepository.findByBookingId(booking.getId());
        PaymentInfo paymentInfo = paymentOpt.map(p -> PaymentInfo.builder()
            .paymentId(p.getId())
            .amount(p.getAmount())
            .method(p.getMethod())
            .transactionRef(p.getTransactionRef())
            .paymentDate(p.getPaymentDate())
            .build()).orElse(null);

        InvoiceInfo invoiceInfo = paymentOpt
            .flatMap(p -> invoiceRepository.findByPaymentId(p.getId()))
            .map(inv -> InvoiceInfo.builder()
                .invoiceId(inv.getId())
                .invoiceNumber(inv.getInvoiceNumber())
                .issueDate(inv.getIssueDate())
                .totalAmount(inv.getTotalAmount())
                .build())
            .orElse(null);

        return BookingDetailResponse.builder()
            .bookingId(booking.getId())
            .customer(CustomerInfo.builder()
                .userId(booking.getCustomer().getId())
                .fullName(booking.getCustomer().getFullName())
                .email(booking.getCustomer().getEmail())
                .phone(booking.getCustomer().getPhoneNumber())
                .build())
            .slot(SlotInfo.builder()
                .slotId(slot.getId())
                .tour(TourBasicInfo.builder()
                    .tourId(tour.getId())
                    .tourName(tour.getTourName())
                    .build())
                .startDateTime(slot.getStartDateTime())
                .endDateTime(slot.getEndDateTime())
                .guide(GuideInfo.builder()
                    .guideId(guide.getId())
                    .fullName(guide.getFullName())
                    .phone(guide.getPhoneNumber())
                    .build())
                .build())
            .bookingDate(booking.getBookingDate())
            .numberOfPeople(booking.getNumberOfPeople())
            .totalAmount(booking.getTotalAmount())
            .discountAmount(booking.getDiscountAmount())
            .status(booking.getStatus())
            .paymentStatus(booking.getPaymentStatus())
            .passengers(passengers)
            .payment(paymentInfo)
            .invoice(invoiceInfo)
            .build();
    }

    private void sendPaymentReminderEmail(Booking booking, User customer, TourSlot slot, int minutesRemaining) {
        com.traveltour.traveltour2.dto.email.request.PaymentReminderEmailRequest emailRequest =
                com.traveltour.traveltour2.dto.email.request.PaymentReminderEmailRequest.builder()
                        .customerEmail(customer.getEmail())
                        .customerName(customer.getFullName())
                        .bookingId(booking.getId())
                        .tourName(slot.getTour().getTourName())
                        .finalAmount(booking.getTotalAmount())
                        .expiresAt(LocalDateTime.now().plusMinutes(minutesRemaining))
                        .minutesRemaining(minutesRemaining)
                        .build();

        emailService.sendPaymentReminder(emailRequest);
    }

    public void sendBookingConfirmationEmail(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        List<BookingDetail> details = bookingDetailRepository.findByBookingId(bookingId);
        Seat firstSeat = details.get(0).getSeat();
        TourSlot slot = firstSeat.getSlot();
        Tour tour = slot.getTour();

        List<com.traveltour.traveltour2.dto.email.request.BookingConfirmationEmailRequest.PassengerInfo> passengers = new ArrayList<>();
        for (BookingDetail detail : details) {
            passengers.add(com.traveltour.traveltour2.dto.email.request.BookingConfirmationEmailRequest.PassengerInfo.builder()
                    .name(detail.getParticipantName())
                    .seatNumber(String.valueOf(detail.getSeat().getSeatNumber()))
                    .age(detail.getAge())
                    .gender(detail.getGender())
                    .build());
        }

        com.traveltour.traveltour2.dto.email.request.BookingConfirmationEmailRequest emailRequest =
                com.traveltour.traveltour2.dto.email.request.BookingConfirmationEmailRequest.builder()
                        .customerEmail(booking.getCustomer().getEmail())
                        .customerName(booking.getCustomer().getFullName())
                        .bookingId(booking.getId())
                        .tourName(tour.getTourName())
                        .tourStartDate(slot.getStartDateTime())
                        .tourEndDate(slot.getEndDateTime())
                        .numberOfPeople(booking.getNumberOfPeople())
                        .totalAmount(booking.getTotalAmount().add(booking.getDiscountAmount()))
                        .discountAmount(booking.getDiscountAmount())
                        .finalAmount(booking.getTotalAmount())
                        .paymentStatus(booking.getPaymentStatus())
                        .passengers(passengers)
                        .qrCodeUrl(null)
                        .build();

        emailService.sendBookingConfirmation(emailRequest);
    }
}
