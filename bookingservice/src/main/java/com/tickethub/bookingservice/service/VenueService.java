package com.tickethub.bookingservice.service;

import com.tickethub.bookingservice.dto.ApiResponse;
import com.tickethub.bookingservice.dto.VenueRequestDTO;
import com.tickethub.bookingservice.dto.VenueResponseDTO;
import com.tickethub.bookingservice.entity.Venue;
import com.tickethub.bookingservice.exception.ResourceNotFoundException;
import com.tickethub.bookingservice.repository.VenueRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VenueService {

    private final VenueRepository venueRepository;

    public VenueService(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    public ApiResponse<VenueResponseDTO> createVenue(VenueRequestDTO request) {

        Venue venue = mapToEntity(request);

        Venue savedVenue = venueRepository.save(venue);

        VenueResponseDTO response = mapToResponse(savedVenue);

        return new ApiResponse<>(
                true,
                "Venue created successfully",
                response
        );
    }

    public ApiResponse<VenueResponseDTO> getVenueById(Long id) {

        Venue venue = venueRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Venue not found with id: " + id
                        )
                );

        VenueResponseDTO response = mapToResponse(venue);

        return new ApiResponse<>(
                true,
                "Venue fetched successfully",
                response
        );
    }

    public ApiResponse<List<VenueResponseDTO>> getAllVenues() {

        List<VenueResponseDTO> venues = venueRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();

        return new ApiResponse<>(
                true,
                "Venues fetched successfully",
                venues
        );
    }

    private Venue mapToEntity(VenueRequestDTO request) {

        Venue venue = new Venue();

        venue.setName(request.getName());
        venue.setAddress(request.getAddress());
        venue.setCity(request.getCity());
        venue.setState(request.getState());
        venue.setCountry(request.getCountry());

        return venue;
    }

    private VenueResponseDTO mapToResponse(Venue venue) {

        VenueResponseDTO response = new VenueResponseDTO();

        response.setId(venue.getId());
        response.setName(venue.getName());
        response.setAddress(venue.getAddress());
        response.setCity(venue.getCity());
        response.setState(venue.getState());
        response.setCountry(venue.getCountry());

        return response;
    }
}