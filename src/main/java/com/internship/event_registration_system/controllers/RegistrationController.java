package com.internship.event_registration_system.controllers;

import com.internship.event_registration_system.dtos.requests.RegistrationRequest;
import com.internship.event_registration_system.dtos.responses.RegistrationResponse;
import com.internship.event_registration_system.services.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    public ResponseEntity<RegistrationResponse> registerForEvent(
            @Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response =
                registrationService.registerForEvent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping
    public ResponseEntity<List<RegistrationResponse>> getAllRegistrations() {

        List<RegistrationResponse> registrations =
                registrationService.getAllRegistrations();

        return ResponseEntity.ok(registrations);
    }
    @GetMapping("/attendee/{email}")
    public ResponseEntity<List<RegistrationResponse>> getAttendeeRegistrations(
            @PathVariable("email") String email) {

        List<RegistrationResponse> registrations =
                registrationService.getAttendeeRegistrations(email);

        return ResponseEntity.ok(registrations);
    }
    @DeleteMapping("/{registrationId}")
    public ResponseEntity<RegistrationResponse> cancelRegistration(
            @PathVariable("registrationId") Long registrationId) {

        RegistrationResponse response =
                registrationService.cancelRegistration(registrationId);

        return ResponseEntity.ok(response);
    }

}