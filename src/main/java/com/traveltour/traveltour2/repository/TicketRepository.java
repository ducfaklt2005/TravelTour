package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByTicketNumber(String ticketNumber);

    Optional<Ticket> findByQrCode(String qrCode);

    Optional<Ticket> findByBookingDetailId(Long bookingDetailId);

    List<Ticket> findByBookingDetailIdIn(List<Long> detailIds);

    @Query("SELECT t FROM Ticket t WHERE t.bookingDetail.booking.customer.id = :customerId")
    List<Ticket> findByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT t FROM Ticket t WHERE t.bookingDetail.booking.id = :bookingId")
    List<Ticket> findByBookingId(@Param("bookingId") Long bookingId);
}
