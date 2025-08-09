package com.traveltour.traveltour2.controller;

import com.traveltour.traveltour2.entity.Promotion;
import com.traveltour.traveltour2.repository.PromotionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
@Tag(name = "Promotions", description = "Promotion and discount code APIs")
public class PromotionController {

    private final PromotionRepository promotionRepository;

    @GetMapping("/active")
    @Operation(summary = "Get active valid promotions")
    public ResponseEntity<List<Promotion>> getActivePromotions() {
        return ResponseEntity.ok(promotionRepository.findActiveAndValidPromotions(LocalDateTime.now()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get all promotions")
    public ResponseEntity<List<Promotion>> getAllPromotions() {
        return ResponseEntity.ok(promotionRepository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Create a new promotion code")
    public ResponseEntity<Promotion> createPromotion(@RequestBody Map<String, Object> body) {
        String code = String.valueOf(body.getOrDefault("code", "")).trim().toUpperCase();
        BigDecimal percent = new BigDecimal(String.valueOf(body.getOrDefault("discountPercent", "10")));
        int limit = Integer.parseInt(String.valueOf(body.getOrDefault("usageLimit", "100")));
        int validDays = Integer.parseInt(String.valueOf(body.getOrDefault("validDays", "90")));

        Promotion promo = Promotion.builder()
                .code(code)
                .discountPercent(percent)
                .startDate(LocalDateTime.now().minusDays(1))
                .endDate(LocalDateTime.now().plusDays(validDays))
                .usageLimit(limit)
                .usageCount(0)
                .priority(1)
                .isStackable(false)
                .isActive(true)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(promotionRepository.save(promo));
    }
}
