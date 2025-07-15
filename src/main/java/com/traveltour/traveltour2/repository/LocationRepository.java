package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {

    List<Location> findByCountry(String country);

    List<Location> findByCity(String city);

    @Query("SELECT l FROM Location l WHERE LOWER(l.locationName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(l.country) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(l.city) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Location> searchLocations(@Param("keyword") String keyword, Pageable pageable);
}
