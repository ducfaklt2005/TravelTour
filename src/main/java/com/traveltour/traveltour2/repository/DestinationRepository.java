package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Destination;
import com.traveltour.traveltour2.entity.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByLocation(Location location);

    @Query("SELECT d FROM Destination d WHERE LOWER(d.destinationName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Destination> searchDestinations(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT d FROM Destination d ORDER BY d.popularityScore DESC")
    List<Destination> findTopByPopularity(Pageable pageable);
}
