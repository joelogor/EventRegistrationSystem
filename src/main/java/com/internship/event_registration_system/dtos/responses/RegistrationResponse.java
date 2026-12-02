package com.internship.event_registration_system.dtos.responses;

import com.internship.event_registration_system.models.RegistrationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RegistrationResponse {

    private Long id;
    private String attendeeName;
    private String email;
    private String eventTitle;
    private LocalDateTime registrationDate;
    private RegistrationStatus status;
}