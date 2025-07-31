package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.dto.destination.request.CreateDestinationRequest;
import com.traveltour.traveltour2.dto.destination.request.UpdateDestinationRequest;
import com.traveltour.traveltour2.dto.destination.response.DestinationResponse;
import com.traveltour.traveltour2.entity.Destination;
import com.traveltour.traveltour2.entity.Location;
import com.traveltour.traveltour2.exception.ResourceNotFoundException;
import com.traveltour.traveltour2.repository.DestinationRepository;
import com.traveltour.traveltour2.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class DestinationService {

    @Autowired
    private DestinationRepository destinationRepository;

    @Autowired
    private LocationRepository locationRepository;

    public DestinationResponse getDestinationById(Long id) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", "id", id));
        return DestinationResponse.fromEntity(destination);
    }

    public List<DestinationResponse> getAllDestinations() {
        List<Destination> destinations = destinationRepository.findAll();
        List<DestinationResponse> responses = new ArrayList<>();
        for (Destination destination : destinations) {
            responses.add(DestinationResponse.fromEntity(destination));
        }
        return responses;
    }

    public List<DestinationResponse> getDestinationsByLocation(Long locationId) {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(() -> new ResourceNotFoundException("Location", "id", locationId));
        List<Destination> destinations = destinationRepository.findByLocation(location);
        List<DestinationResponse> responses = new ArrayList<>();
        for (Destination destination : destinations) {
            responses.add(DestinationResponse.fromEntity(destination));
        }
        return responses;
    }

    public List<DestinationResponse> searchDestinations(String keyword) {
        List<Destination> destinations = destinationRepository.searchDestinations(keyword, org.springframework.data.domain.Pageable.unpaged()).getContent();
        List<DestinationResponse> responses = new ArrayList<>();
        for (Destination destination : destinations) {
            responses.add(DestinationResponse.fromEntity(destination));
        }
        return responses;
    }

    public List<DestinationResponse> getTopPopularDestinations(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Destination> destinations = destinationRepository.findTopByPopularity(pageable);
        List<DestinationResponse> responses = new ArrayList<>();
        for (Destination destination : destinations) {
            responses.add(DestinationResponse.fromEntity(destination));
        }
        return responses;
    }

    @Transactional
    public DestinationResponse createDestination(CreateDestinationRequest request) {
        Location location = locationRepository.findById(request.getLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location", "id", request.getLocationId()));

        Destination destination = Destination.builder()
                .destinationName(request.getDestinationName())
                .location(location)
                .description(request.getDescription())
                .imageGallery(request.getImageGallery())
                .popularityScore(request.getPopularityScore())
                .attractions(request.getAttractions())
                .build();

        Destination savedDestination = destinationRepository.save(destination);
        return DestinationResponse.fromEntity(savedDestination);
    }

    @Transactional
    public DestinationResponse updateDestination(Long id, UpdateDestinationRequest request) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", "id", id));

        if (StringUtils.hasText(request.getDestinationName())) {
            destination.setDestinationName(request.getDestinationName());
        }

        if (request.getLocationId() != null) {
            Location location = locationRepository.findById(request.getLocationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Location", "id", request.getLocationId()));
            destination.setLocation(location);
        }

        if (StringUtils.hasText(request.getDescription())) {
            destination.setDescription(request.getDescription());
        }

        if (StringUtils.hasText(request.getImageGallery())) {
            destination.setImageGallery(request.getImageGallery());
        }

        if (request.getPopularityScore() != null) {
            destination.setPopularityScore(request.getPopularityScore());
        }

        if (StringUtils.hasText(request.getAttractions())) {
            destination.setAttractions(request.getAttractions());
        }

        Destination updatedDestination = destinationRepository.save(destination);
        return DestinationResponse.fromEntity(updatedDestination);
    }

    @Transactional
    public void deleteDestination(Long id) {
        Destination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination", "id", id));
        destinationRepository.delete(destination);
    }
}
