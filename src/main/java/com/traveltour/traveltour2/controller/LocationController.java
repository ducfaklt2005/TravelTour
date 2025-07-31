package com.traveltour.traveltour2.controller;

import com.traveltour.traveltour2.dto.location.request.CreateLocationRequest;
import com.traveltour.traveltour2.dto.location.request.UpdateLocationRequest;
import com.traveltour.traveltour2.dto.location.response.LocationResponse;
import com.traveltour.traveltour2.dto.response.ApiResponse;
import com.traveltour.traveltour2.service.LocationService;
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
@RequestMapping("/api/locations")
@Tag(name = "Location Management", description = "Location management APIs")
public class LocationController {

    @Autowired
    private LocationService locationService;

    @GetMapping
    @Operation(summary = "Get all locations", description = "Get list of all locations")
    public ResponseEntity<List<LocationResponse>> getAllLocations() {
        List<LocationResponse> locations = locationService.getAllLocations();
        return ResponseEntity.ok(locations);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get location by ID", description = "Get location details by ID")
    public ResponseEntity<LocationResponse> getLocationById(@PathVariable Long id) {
        LocationResponse location = locationService.getLocationById(id);
        return ResponseEntity.ok(location);
    }

    @GetMapping("/country/{country}")
    @Operation(summary = "Get locations by country", description = "Get list of locations by country")
    public ResponseEntity<List<LocationResponse>> getLocationsByCountry(@PathVariable String country) {
        List<LocationResponse> locations = locationService.getLocationsByCountry(country);
        return ResponseEntity.ok(locations);
    }

    @GetMapping("/city/{city}")
    @Operation(summary = "Get locations by city", description = "Get list of locations by city")
    public ResponseEntity<List<LocationResponse>> getLocationsByCity(@PathVariable String city) {
        List<LocationResponse> locations = locationService.getLocationsByCity(city);
        return ResponseEntity.ok(locations);
    }

    @GetMapping("/search")
    @Operation(summary = "Search locations", description = "Search locations by keyword")
    public ResponseEntity<List<LocationResponse>> searchLocations(@RequestParam String keyword) {
        List<LocationResponse> locations = locationService.searchLocations(keyword);
        return ResponseEntity.ok(locations);
    }

    @PostMapping
    @Operation(summary = "Create location", description = "Create a new location (Admin/Staff only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<LocationResponse> createLocation(@Valid @RequestBody CreateLocationRequest request) {
        LocationResponse location = locationService.createLocation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(location);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update location", description = "Update location information (Admin/Staff only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    public ResponseEntity<LocationResponse> updateLocation(
            @PathVariable Long id,
            @Valid @RequestBody UpdateLocationRequest request) {
        LocationResponse location = locationService.updateLocation(id, request);
        return ResponseEntity.ok(location);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete location", description = "Delete a location (Admin only)")
    @SecurityRequirement(name = "Bearer Authentication")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(@PathVariable Long id) {
        locationService.deleteLocation(id);
        return ResponseEntity.ok(ApiResponse.success("Location deleted successfully"));
    }
}
