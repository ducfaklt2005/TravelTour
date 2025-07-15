package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCustomerId(Long customerId);

    List<Booking> findByCustomerIdAndStatus(Long customerId, String status);

    Page<Booking> findByCustomerId(Long customerId, Pageable pageable);

    Page<Booking> findByCustomerIdAndStatus(Long customerId, String status, Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.status = :status AND b.createdAt < :expiryTime")
    List<Booking> findExpiredBookings(@Param("status") String status,
                                      @Param("expiryTime") LocalDateTime expiryTime);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.customer.id = :customerId AND b.status = 'CONFIRMED'")
    Long countConfirmedBookingsByCustomer(@Param("customerId") Long customerId);

    @Query("SELECT SUM(b.totalAmount) FROM Booking b WHERE b.customer.id = :customerId AND b.status = 'CONFIRMED'")
    Long getTotalSpentByCustomer(@Param("customerId") Long customerId);
}
