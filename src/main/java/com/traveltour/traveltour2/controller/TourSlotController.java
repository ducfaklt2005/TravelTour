package com.traveltour.traveltour2.controller;

import com.traveltour.traveltour2.dto.tourslot.CreateTourSlotRequest;
import com.traveltour.traveltour2.dto.tourslot.TourSlotResponse;
import com.traveltour.traveltour2.entity.Seat;
import com.traveltour.traveltour2.entity.Tour;
import com.traveltour.traveltour2.entity.TourSlot;
import com.traveltour.traveltour2.entity.User;
import com.traveltour.traveltour2.repository.SeatRepository;
import com.traveltour.traveltour2.repository.TourRepository;
import com.traveltour.traveltour2.repository.TourSlotRepository;
import com.traveltour.traveltour2.repository.UserRepository;
import com.traveltour.traveltour2.service.RedisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/tour-slots")
@RequiredArgsConstructor
@Tag(name = "Tour Slots", description = "Departure schedules and seat availability APIs")
public class TourSlotController {

    private final TourSlotRepository tourSlotRepository;
    private final SeatRepository seatRepository;
    private final TourRepository tourRepository;
    private final UserRepository userRepository;
    private final RedisService redisService;

    @GetMapping
    @Operation(summary = "Get all tour slots")
    public ResponseEntity<List<TourSlotResponse>> getAllSlots() {
        List<TourSlotResponse> list = tourSlotRepository.findAll().stream()
                .sorted(Comparator.comparing(TourSlot::getStartDateTime))
                .map(TourSlotResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/tour/{tourId}")
    @Operation(summary = "Get departure slots for a specific tour")
    public ResponseEntity<List<TourSlotResponse>> getSlotsByTour(@PathVariable Long tourId) {
        List<TourSlotResponse> list = tourSlotRepository.findByTourId(tourId).stream()
                .sorted(Comparator.comparing(TourSlot::getStartDateTime))
                .map(TourSlotResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{slotId}/seats")
    @Operation(summary = "Get seat map for a tour slot")
    public ResponseEntity<List<Map<String, Object>>> getSlotSeats(@PathVariable Long slotId) {
        List<Seat> seats = seatRepository.findBySlotIdOrderBySeatNumber(slotId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Seat s : seats) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", s.getId());
            item.put("seatCode", s.getSeatCode());
            item.put("seatNumber", s.getSeatNumber());
            item.put("status", s.getStatus());
            result.add(item);
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Transactional
    @Operation(summary = "Create a new departure slot and initialize seats")
    public ResponseEntity<TourSlotResponse> createSlot(@Valid @RequestBody CreateTourSlotRequest req) {
        Tour tour = tourRepository.findById(req.getTourId())
                .orElseThrow(() -> new RuntimeException("Tour not found"));

        User guide;
        if (req.getAssignedGuideId() != null) {
            guide = userRepository.findById(req.getAssignedGuideId())
                    .orElseThrow(() -> new RuntimeException("Assigned guide not found"));
        } else {
            guide = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == User.Role.TOUR_GUIDE)
                    .findFirst()
                    .orElseGet(() -> userRepository.findAll().stream().findFirst()
                            .orElseThrow(() -> new RuntimeException("No guide user available")));
        }

        TourSlot slot = TourSlot.builder()
                .tour(tour)
                .assignedGuide(guide)
                .startDateTime(req.getStartDateTime())
                .endDateTime(req.getEndDateTime())
                .availableSeats(req.getTotalSeats())
                .bookedSeats(0)
                .status("AVAILABLE")
                .build();
        slot = tourSlotRepository.save(slot);

        Set<String> seatCodes = new LinkedHashSet<>();
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= req.getTotalSeats(); i++) {
            String code = String.format("SLOT-%d-SEAT-%03d", slot.getId(), i);
            seatCodes.add(code);
            seats.add(Seat.builder()
                    .slot(slot)
                    .seatCode(code)
                    .seatNumber(i)
                    .status("AVAILABLE")
                    .build());
        }
        seatRepository.saveAll(seats);
        redisService.initializeSlotSeats(slot.getId(), seatCodes);

        return ResponseEntity.status(HttpStatus.CREATED).body(TourSlotResponse.fromEntity(slot));
    }
}
