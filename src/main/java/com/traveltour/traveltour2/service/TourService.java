package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.dto.tour.request.CreateTourRequest;
import com.traveltour.traveltour2.dto.tour.request.UpdateTourRequest;
import com.traveltour.traveltour2.dto.tour.response.TourResponse;
import com.traveltour.traveltour2.entity.*;
import com.traveltour.traveltour2.exception.ResourceNotFoundException;
import com.traveltour.traveltour2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class TourService {

    @Autowired
    private TourRepository tourRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private UserRepository userRepository;

    public TourResponse getTourById(Long id) {
        Tour tour = tourRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tour", "id", id));
        return TourResponse.fromEntity(tour);
    }

    public List<TourResponse> getAllTours() {
        List<Tour> tours = tourRepository.findAll();
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    public List<TourResponse> getToursByCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
        List<Tour> tours = tourRepository.findByCategory(category);
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    public List<TourResponse> getToursByDestination(Long destinationId) {
        Destination destination = destinationRepository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", "id", destinationId));
        List<Tour> tours = tourRepository.findByDestination(destination);
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    public List<TourResponse> getToursByStatus(String status) {
        List<Tour> tours = tourRepository.findByStatus(status);
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    public List<TourResponse> getToursByStaff(Long staffId) {
        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", staffId));
        List<Tour> tours = tourRepository.findByManagedByStaff(staff);
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    public List<TourResponse> getToursByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        List<Tour> tours = tourRepository.findByPriceRange(minPrice, maxPrice);
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    public List<TourResponse> getToursByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Tour> tours = tourRepository.findByDateRange(startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    public List<TourResponse> searchTours(String keyword) {
        List<Tour> tours = tourRepository.searchTours(keyword, org.springframework.data.domain.Pageable.unpaged()).getContent();
        List<TourResponse> responses = new ArrayList<>();
        for (Tour tour : tours) {
            responses.add(TourResponse.fromEntity(tour));
        }
        return responses;
    }

    @Transactional
    public TourResponse createTour(CreateTourRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));

        Destination destination = destinationRepository.findById(request.getDestinationId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination", "id", request.getDestinationId()));

        Location departureLocation = locationRepository.findById(request.getDepartureLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location", "id", request.getDepartureLocationId()));

        User managedByStaff = null;
        if (request.getManagedByStaffId() != null) {
            managedByStaff = userRepository.findById(request.getManagedByStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getManagedByStaffId()));
        }

        Tour tour = Tour.builder()
                .tourName(request.getTourName())
                .category(category)
                .destination(destination)
                .departureLocation(departureLocation)
                .managedByStaff(managedByStaff)
                .description(request.getDescription())
                .price(request.getPrice())
                .duration(request.getDuration())
                .maxParticipant(request.getMaxParticipant())
                .startDate(request.getStartDate().atStartOfDay())
                .endDate(request.getEndDate().atTime(23, 59, 59))
                .status(request.getStatus())
                .images(request.getImages())
                .itinerary(request.getItinerary())
                .build();

        Tour savedTour = tourRepository.save(tour);
        return TourResponse.fromEntity(savedTour);
    }

    @Transactional
    public TourResponse updateTour(Long id, UpdateTourRequest request) {
        Tour tour = tourRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tour", "id", id));

        if (StringUtils.hasText(request.getTourName())) {
            tour.setTourName(request.getTourName());
        }

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getCategoryId()));
            tour.setCategory(category);
        }

        if (request.getDestinationId() != null) {
            Destination destination = destinationRepository.findById(request.getDestinationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Destination", "id", request.getDestinationId()));
            tour.setDestination(destination);
        }

        if (request.getDepartureLocationId() != null) {
            Location departureLocation = locationRepository.findById(request.getDepartureLocationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Location", "id", request.getDepartureLocationId()));
            tour.setDepartureLocation(departureLocation);
        }

        if (request.getManagedByStaffId() != null) {
            User managedByStaff = userRepository.findById(request.getManagedByStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", request.getManagedByStaffId()));
            tour.setManagedByStaff(managedByStaff);
        }

        if (StringUtils.hasText(request.getDescription())) {
            tour.setDescription(request.getDescription());
        }

        if (request.getPrice() != null) {
            tour.setPrice(request.getPrice());
        }

        if (request.getDuration() != null) {
            tour.setDuration(request.getDuration());
        }

        if (request.getMaxParticipant() != null) {
            tour.setMaxParticipant(request.getMaxParticipant());
        }

        if (request.getStartDate() != null) {
            tour.setStartDate(request.getStartDate().atStartOfDay());
        }

        if (request.getEndDate() != null) {
            tour.setEndDate(request.getEndDate().atTime(23, 59, 59));
        }

        if (StringUtils.hasText(request.getStatus())) {
            tour.setStatus(request.getStatus());
        }

        if (StringUtils.hasText(request.getImages())) {
            tour.setImages(request.getImages());
        }

        if (StringUtils.hasText(request.getItinerary())) {
            tour.setItinerary(request.getItinerary());
        }

        Tour updatedTour = tourRepository.save(tour);
        return TourResponse.fromEntity(updatedTour);
    }

    @Transactional
    public void deleteTour(Long id) {
        Tour tour = tourRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tour", "id", id));
        tourRepository.delete(tour);
    }
}
