package com.traveltour.traveltour2.repository;

import com.traveltour.traveltour2.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    Optional<Promotion> findByCode(String code);

    Optional<Promotion> findByCodeAndIsActive(String code, Boolean isActive);

    List<Promotion> findByIsActiveTrue();

    @Query("SELECT CASE WHEN COUNT(pt) > 0 THEN true ELSE false END " +
           "FROM PromotionTour pt WHERE pt.promotion.id = :promotionId AND pt.tour.id = :tourId")
    boolean existsByPromotionAndTour(@Param("promotionId") Long promotionId, @Param("tourId") Long tourId);

    @Query("SELECT CASE WHEN COUNT(pc) > 0 THEN true ELSE false END " +
           "FROM PromotionCategory pc JOIN Tour t ON t.category.id = pc.category.id " +
           "WHERE pc.promotion.id = :promotionId AND t.id = :tourId")
    boolean existsByPromotionAndTourCategory(@Param("promotionId") Long promotionId, @Param("tourId") Long tourId);

    @Query("SELECT p FROM Promotion p WHERE p.isActive = true " +
           "AND p.startDate <= :now AND p.endDate >= :now " +
           "AND p.usageCount < p.usageLimit")
    List<Promotion> findActiveAndValidPromotions(@Param("now") LocalDateTime now);
}
