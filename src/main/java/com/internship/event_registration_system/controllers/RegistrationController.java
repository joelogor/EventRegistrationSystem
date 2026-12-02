package com.internship.event_registration_system.controllers;

import com.internship.event_registration_system.dtos.requests.RegistrationRequest;
import com.internship.event_registration_system.dtos.responses.RegistrationResponse;
import com.internship.event_registration_system.services.RegistrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
    @Operation(
            summary = "Register an attendee for an event",
            description = "Creates a new registration or reactivates a previously cancelled registration."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Registration created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid registration details"),
            @ApiResponse(responseCode = "404", description = "Event not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate registration or event fully booked")
    })
    @PostMapping
    public ResponseEntity<RegistrationResponse> registerForEvent(
            @Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response =
                registrationService.registerForEvent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @Operation(
            summary = "Get all registrations",
            description = "Retrieves all event registrations in the system."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registrations retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<List<RegistrationResponse>> getAllRegistrations() {

        List<RegistrationResponse> registrations =
                registrationService.getAllRegistrations();

        return ResponseEntity.ok(registrations);
    }
    @Operation(
            summary = "Get registrations by attendee",
            description = "Retrieves all registrations associated with a particular attendee email."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Attendee registrations retrieved successfully")
    })
    @GetMapping("/attendee/{email}")
    public ResponseEntity<List<RegistrationResponse>> getAttendeeRegistrations(
            @PathVariable("email") String email) {

        List<RegistrationResponse> registrations =
                registrationService.getAttendeeRegistrations(email);

        return ResponseEntity.ok(registrations);
    }
    @Operation(
            summary = "Cancel a registration",
            description = "Changes the registration status to CANCELLED without deleting the record."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registration cancelled successfully"),
            @ApiResponse(responseCode = "404", description = "Registration not found")
    })
    @DeleteMapping("/{registrationId}")
    public ResponseEntity<RegistrationResponse> cancelRegistration(
            @PathVariable("registrationId") Long registrationId) {

        RegistrationResponse response =
                registrationService.cancelRegistration(registrationId);

        return ResponseEntity.ok(response);
    }

}