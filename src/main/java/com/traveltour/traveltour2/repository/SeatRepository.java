package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findBySlotId(Long slotId);

    List<Seat> findBySlotIdAndStatus(Long slotId, String status);

    List<Seat> findBySeatCodeIn(Collection<String> seatCodes);

    Optional<Seat> findBySeatCode(String seatCode);

    @Query("SELECT COUNT(s) FROM Seat s WHERE s.slot.id = :slotId AND s.status = :status")
    Long countBySlotIdAndStatus(@Param("slotId") Long slotId, @Param("status") String status);

    @Query("SELECT s FROM Seat s WHERE s.slot.id = :slotId ORDER BY s.seatNumber")
    List<Seat> findBySlotIdOrderBySeatNumber(@Param("slotId") Long slotId);
}
