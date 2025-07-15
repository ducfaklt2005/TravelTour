package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Category;
import com.traveltour.traveltour2.entity.Destination;
import com.traveltour.traveltour2.entity.Tour;
import com.traveltour.traveltour2.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TourRepository extends JpaRepository<Tour, Long> {

    List<Tour> findByCategory(Category category);

    List<Tour> findByDestination(Destination destination);

    List<Tour> findByStatus(String status);

    List<Tour> findByManagedByStaff(User staff);

    @Query("SELECT t FROM Tour t WHERE t.price BETWEEN :minPrice AND :maxPrice")
    List<Tour> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    @Query("SELECT t FROM Tour t WHERE t.startDate >= :startDate AND t.endDate <= :endDate")
    List<Tour> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    @Query("SELECT t FROM Tour t WHERE LOWER(t.tourName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Tour> searchTours(@Param("keyword") String keyword, Pageable pageable);
}
