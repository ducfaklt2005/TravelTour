package com.traveltour.traveltour2.controller;

import com.traveltour.traveltour2.dto.destination.request.CreateDestinationRequest;
import com.traveltour.traveltour2.dto.destination.request.UpdateDestinationRequest;
import com.traveltour.traveltour2.dto.destination.response.DestinationResponse;
import com.traveltour.traveltour2.dto.response.ApiResponse;
import com.traveltour.traveltour2.service.DestinationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/destinations")
@Tag(name = "Destination Management", description = "Destination management APIs")
public class DestinationController {

    @Autowired
    private DestinationService destinationService;

    @GetMapping
    @Operation(summary = "Get all destinations", description = "Get list of all destinations")
    public ResponseEntity<List<DestinationResponse>> getAllDestinations() {
        List<DestinationResponse> destinations = destinationService.getAllDestinations();
        return ResponseEntity.ok(destinations);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get destination by ID", description = "Get destination details by ID")
    public ResponseEntity<DestinationResponse> getDestinationById(@PathVariable Long id) {
        DestinationResponse destination = destinationService.getDestinationById(id);
        return ResponseEntity.ok(destination);
    }

    @GetMapping("/location/{locationId}")
    @Operation(summary = "Get destinations by location", description = "Get list of destinations by location ID")
    public ResponseEntity<List<DestinationResponse>> getDestinationsByLocation(@PathVariable Long locationId) {
        List<DestinationResponse> destinations = destinationService.getDestinationsByLocation(locationId);
        return ResponseEntity.ok(destinations);
    }

    @GetMapping("/search")
    @Operation(summary = "Search destinations", description = "Search destinations by keyword")
    public ResponseEntity<List<DestinationResponse>> searchDestinations(@RequestParam String keyword) {
        List<DestinationResponse> destinations = destinationService.searchDestinations(keyword);
        return ResponseEntity.ok(destinations);
    }

    @GetMapping("/popular")
    @Operation(summary = "Get popular destinations", description = "Get top popular destinations")
    public ResponseEntity<List<DestinationResponse>> getPopularDestinations(
            @RequestParam(defaultValue = "10") int limit) {
        List<DestinationResponse> destinations = destinationService.getTopPopularDestinations(limit);
        return ResponseEntity.ok(destinations);
    }

    @PostMapping
    @Operation(summary = "Create destination", description = "Create a new destination (Admin/Staff only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<DestinationResponse> createDestination(@Valid @RequestBody CreateDestinationRequest request) {
        DestinationResponse destination = destinationService.createDestination(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(destination);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update destination", description = "Update destination information (Admin/Staff only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<DestinationResponse> updateDestination(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDestinationRequest request) {
        DestinationResponse destination = destinationService.updateDestination(id, request);
        return ResponseEntity.ok(destination);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete destination", description = "Delete a destination (Admin only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDestination(@PathVariable Long id) {
        destinationService.deleteDestination(id);
        return ResponseEntity.ok(ApiResponse.success("Destination deleted successfully"));
    }
}
