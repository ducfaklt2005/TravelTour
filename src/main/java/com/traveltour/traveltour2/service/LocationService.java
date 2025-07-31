package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.dto.location.request.CreateLocationRequest;
import com.traveltour.traveltour2.dto.location.request.UpdateLocationRequest;
import com.traveltour.traveltour2.dto.location.response.LocationResponse;
import com.traveltour.traveltour2.entity.Location;
import com.traveltour.traveltour2.exception.ResourceNotFoundException;
import com.traveltour.traveltour2.repository.LocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationService {

    @Autowired
    private LocationRepository locationRepository;

    public LocationResponse getLocationById(Long id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location", "id", id));
        return LocationResponse.fromEntity(location);
    }

    public List<LocationResponse> getAllLocations() {
        List<Location> locations = locationRepository.findAll();
        List<LocationResponse> responses = new ArrayList<>();
        for (Location location : locations) {
            responses.add(LocationResponse.fromEntity(location));
        }
        return responses;
    }

    public List<LocationResponse> getLocationsByCountry(String country) {
        List<Location> locations = locationRepository.findByCountry(country);
        List<LocationResponse> responses = new ArrayList<>();
        for (Location location : locations) {
            responses.add(LocationResponse.fromEntity(location));
        }
        return responses;
    }

    public List<LocationResponse> getLocationsByCity(String city) {
        List<Location> locations = locationRepository.findByCity(city);
        List<LocationResponse> responses = new ArrayList<>();
        for (Location location : locations) {
            responses.add(LocationResponse.fromEntity(location));
        }
        return responses;
    }

    public List<LocationResponse> searchLocations(String keyword) {
        List<Location> locations = locationRepository.searchLocations(keyword, org.springframework.data.domain.Pageable.unpaged()).getContent();
        List<LocationResponse> responses = new ArrayList<>();
        for (Location location : locations) {
            responses.add(LocationResponse.fromEntity(location));
        }
        return responses;
    }

    @Transactional
    public LocationResponse createLocation(CreateLocationRequest request) {
        Location location = Location.builder()
                .locationName(request.getLocationName())
                .country(request.getCountry())
                .city(request.getCity())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .description(request.getDescription())
                .imageURL(request.getImageURL())
                .build();

        Location savedLocation = locationRepository.save(location);
        return LocationResponse.fromEntity(savedLocation);
    }

    @Transactional
    public LocationResponse updateLocation(Long id, UpdateLocationRequest request) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location", "id", id));

        if (StringUtils.hasText(request.getLocationName())) {
            location.setLocationName(request.getLocationName());
        }

        if (StringUtils.hasText(request.getCountry())) {
            location.setCountry(request.getCountry());
        }

        if (StringUtils.hasText(request.getCity())) {
            location.setCity(request.getCity());
        }

        if (StringUtils.hasText(request.getAddress())) {
            location.setAddress(request.getAddress());
        }

        if (request.getLatitude() != null) {
            location.setLatitude(request.getLatitude());
        }

        if (request.getLongitude() != null) {
            location.setLongitude(request.getLongitude());
        }

        if (StringUtils.hasText(request.getDescription())) {
            location.setDescription(request.getDescription());
        }

        if (StringUtils.hasText(request.getImageURL())) {
            location.setImageURL(request.getImageURL());
        }

        Location updatedLocation = locationRepository.save(location);
        return LocationResponse.fromEntity(updatedLocation);
    }

    @Transactional
    public void deleteLocation(Long id) {
        Location location = locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location", "id", id));
        locationRepository.delete(location);
    }
}
