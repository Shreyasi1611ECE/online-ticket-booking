package com.tickethub.bookingservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VenueResponseDTO {

    private Long id;
    private String name;
    private String address;
    private String city;
    private String state;
    private String country;
}