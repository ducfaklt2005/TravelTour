package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.BookingDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingDetailRepository extends JpaRepository<BookingDetail, Long> {

    List<BookingDetail> findByBookingId(Long bookingId);

    List<BookingDetail> findByBookingIdAndStatus(Long bookingId, String status);

    @Query("SELECT bd FROM BookingDetail bd WHERE bd.booking.id = :bookingId")
    List<BookingDetail> findAllByBookingId(@Param("bookingId") Long bookingId);

    @Query("SELECT COUNT(bd) FROM BookingDetail bd WHERE bd.booking.id = :bookingId")
    Long countByBookingId(@Param("bookingId") Long bookingId);
}
