package com.internship.event_registration_system.controllers;

import com.internship.event_registration_system.dtos.requests.EventRequest;
import com.internship.event_registration_system.dtos.responses.EventResponse;
import com.internship.event_registration_system.models.Event;
import com.internship.event_registration_system.services.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;


@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService ;


    public EventController(EventService eventService) {
        this.eventService = eventService;
    }
    @Operation(
            summary = "Create a new event",
            description = "Creates an event using the supplied event details."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Event created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid event details"),
            @ApiResponse(responseCode = "409", description = "Duplicate event")
    })
    @PostMapping
    public ResponseEntity<EventResponse> createEvent(
            @Valid @RequestBody EventRequest request) {

        EventResponse response = eventService.createEvent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);


    }
    @Operation(
            summary = "Get all events",
            description = "Retrieves all events available in the system."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Events retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No events found")
    })
     @GetMapping
    public ResponseEntity<List<EventResponse>> getAllEvents( ){
        List<EventResponse> responses =  eventService.getAllEvents();

        return ResponseEntity.status(HttpStatus.OK).body(responses);

     }
    @Operation(
            summary = "Get event by ID",
            description = "Retrieves the details of a specific event using its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Event retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
     @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getEventById(
            @PathVariable Long id) {
         EventResponse response = eventService.getEventById(id);

         return ResponseEntity.ok(response);

     }
    @Operation(
            summary = "Update an event",
            description = "Updates the details of an existing event."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Event updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid event details"),
            @ApiResponse(responseCode = "404", description = "Event not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate event")
    })
    @PutMapping ("/{id}")
    public ResponseEntity<EventResponse> updateEvent(@PathVariable Long id, @Valid @RequestBody EventRequest request){
        EventResponse response = eventService.updateEvent(id,request);

        return ResponseEntity.ok(response);
    }
    @Operation(
            summary = "Delete an event",
            description = "Deletes an event from the system using its ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Event deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Event not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id){

         eventService.deleteEventById(id);

        return ResponseEntity.noContent().build();

    }


}
