package com.traveltour.traveltour2.controller;

import com.traveltour.traveltour2.dto.response.ApiResponse;
import com.traveltour.traveltour2.dto.tour.request.CreateTourRequest;
import com.traveltour.traveltour2.dto.tour.request.UpdateTourRequest;
import com.traveltour.traveltour2.dto.tour.response.TourResponse;
import com.traveltour.traveltour2.service.TourService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tours")
@Tag(name = "Tour Management", description = "Tour management APIs")
public class TourController {

    @Autowired
    private TourService tourService;

    @GetMapping
    @Operation(summary = "Get all tours", description = "Get list of all tours")
    public ResponseEntity<List<TourResponse>> getAllTours() {
        List<TourResponse> tours = tourService.getAllTours();
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tour by ID", description = "Get tour details by ID")
    public ResponseEntity<TourResponse> getTourById(@PathVariable Long id) {
        TourResponse tour = tourService.getTourById(id);
        return ResponseEntity.ok(tour);
    }

    @GetMapping("/category/{categoryId}")
    @Operation(summary = "Get tours by category", description = "Get list of tours by category ID")
    public ResponseEntity<List<TourResponse>> getToursByCategory(@PathVariable Long categoryId) {
        List<TourResponse> tours = tourService.getToursByCategory(categoryId);
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/destination/{destinationId}")
    @Operation(summary = "Get tours by destination", description = "Get list of tours by destination ID")
    public ResponseEntity<List<TourResponse>> getToursByDestination(@PathVariable Long destinationId) {
        List<TourResponse> tours = tourService.getToursByDestination(destinationId);
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get tours by status", description = "Get list of tours by status (AVAILABLE, FULL, CANCELLED, COMPLETED)")
    public ResponseEntity<List<TourResponse>> getToursByStatus(@PathVariable String status) {
        List<TourResponse> tours = tourService.getToursByStatus(status);
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/staff/{staffId}")
    @Operation(summary = "Get tours by staff", description = "Get list of tours managed by staff")
    public ResponseEntity<List<TourResponse>> getToursByStaff(@PathVariable Long staffId) {
        List<TourResponse> tours = tourService.getToursByStaff(staffId);
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/price-range")
    @Operation(summary = "Get tours by price range", description = "Get list of tours within price range")
    public ResponseEntity<List<TourResponse>> getToursByPriceRange(
            @RequestParam BigDecimal minPrice,
            @RequestParam BigDecimal maxPrice) {
        List<TourResponse> tours = tourService.getToursByPriceRange(minPrice, maxPrice);
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get tours by date range", description = "Get list of tours within date range")
    public ResponseEntity<List<TourResponse>> getToursByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<TourResponse> tours = tourService.getToursByDateRange(startDate, endDate);
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/search")
    @Operation(summary = "Search tours", description = "Search tours by keyword")
    public ResponseEntity<List<TourResponse>> searchTours(@RequestParam String keyword) {
        List<TourResponse> tours = tourService.searchTours(keyword);
        return ResponseEntity.ok(tours);
    }

    @PostMapping
    @Operation(summary = "Create tour", description = "Create a new tour (Admin/Staff only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<TourResponse> createTour(@Valid @RequestBody CreateTourRequest request) {
        TourResponse tour = tourService.createTour(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(tour);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update tour", description = "Update tour information (Admin/Staff only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<TourResponse> updateTour(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTourRequest request) {
        TourResponse tour = tourService.updateTour(id, request);
        return ResponseEntity.ok(tour);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete tour", description = "Delete a tour (Admin only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTour(@PathVariable Long id) {
        tourService.deleteTour(id);
        return ResponseEntity.ok(ApiResponse.success("Tour deleted successfully"));
    }
}
