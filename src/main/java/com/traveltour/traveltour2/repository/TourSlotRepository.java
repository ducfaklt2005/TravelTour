package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.TourSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TourSlotRepository extends JpaRepository<TourSlot, Long> {

    List<TourSlot> findByTourId(Long tourId);

    List<TourSlot> findByTourIdAndStatus(Long tourId, String status);

    List<TourSlot> findByAssignedGuideId(Long guideId);

    @Query("SELECT COUNT(ts) > 0 FROM TourSlot ts WHERE ts.assignedGuide.id = :guideId " +
           "AND ts.status != 'CANCELLED' " +
           "AND ((ts.startDateTime <= :endDateTime AND ts.endDateTime >= :startDateTime))")
    boolean existsByGuideAndDateTimeOverlap(
        @Param("guideId") Long guideId,
        @Param("startDateTime") LocalDateTime startDateTime,
        @Param("endDateTime") LocalDateTime endDateTime
    );

    @Query("SELECT ts FROM TourSlot ts WHERE ts.tour.id = :tourId AND ts.status = 'AVAILABLE' " +
           "AND ts.availableSeats > 0 ORDER BY ts.startDateTime")
    List<TourSlot> findAvailableSlotsByTourId(@Param("tourId") Long tourId);
}
