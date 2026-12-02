package com.internship.event_registration_system.controllers;

import com.internship.event_registration_system.controllers.EventController;
import com.internship.event_registration_system.dtos.requests.EventRequest;
import com.internship.event_registration_system.dtos.responses.EventResponse;
import com.internship.event_registration_system.exceptions.EventNotFoundException;
import com.internship.event_registration_system.services.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(EventController.class)
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EventService eventService;


    @Test
    void testCreateEventSuccessfully() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Java Conference");
        request.setDescription("Java development conference");
        request.setLocation("Enugu");
        request.setEventDate(LocalDateTime.of(2026, 12, 20, 10, 0));
        request.setDurationHours(5.0);
        request.setCapacity(100);

        EventResponse response = new EventResponse();
        response.setId(1L);
        response.setTitle(request.getTitle());
        response.setDescription(request.getDescription());
        response.setLocation(request.getLocation());
        response.setEventDate(request.getEventDate());
        response.setDurationHours(request.getDurationHours());
        response.setCapacity(request.getCapacity());

        when(eventService.createEvent(any(EventRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Conference"));

        verify(eventService, times(1)).createEvent(any(EventRequest.class));
    }
    @Test
    void testGetAllEventsSuccessfully() throws Exception {

        EventResponse event1 = new EventResponse();
        event1.setId(1L);
        event1.setTitle("Java Conference");

        EventResponse event2 = new EventResponse();
        event2.setId(2L);
        event2.setTitle("Spring Boot Workshop");

        when(eventService.getAllEvents())
                .thenReturn(List.of(event1, event2));

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Java Conference"))
                .andExpect(jsonPath("$[1].title").value("Spring Boot Workshop"));

        verify(eventService, times(1)).getAllEvents();
    }
    @Test
    void testGetEventByIdSuccessfully() throws Exception {

        EventResponse response = new EventResponse();
        response.setId(1L);
        response.setTitle("Java Conference");
        response.setDescription("Java development conference");
        response.setLocation("Enugu");

        when(eventService.getEventById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Java Conference"))
                .andExpect(jsonPath("$.location").value("Enugu"));

        verify(eventService, times(1)).getEventById(1L);
    }
    @Test
    void testGetEventByIdWhenEventDoesNotExist() throws Exception {

        when(eventService.getEventById(99L))
                .thenThrow(new EventNotFoundException("Event Not Found"));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Event Not Found"));

        verify(eventService, times(1)).getEventById(99L);
    }
    @Test
    void testUpdateEventSuccessfully() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Updated Java Conference");
        request.setDescription("Advanced Java development");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.now().plusDays(10));
        request.setCapacity(150);
        request.setDurationHours(5.0);

        EventResponse response = new EventResponse();
        response.setId(1L);
        response.setTitle("Updated Java Conference");
        response.setDescription("Advanced Java development");
        response.setLocation("Lagos");
        response.setEventDate(request.getEventDate());
        response.setCapacity(150);
        response.setDurationHours(5.0);

        when(eventService.updateEvent(eq(1L), any(EventRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/events/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Java Conference"))
                .andExpect(jsonPath("$.capacity").value(150));

        verify(eventService, times(1))
                .updateEvent(eq(1L), any(EventRequest.class));
    }
    @Test
    void testUpdateEventWhenEventDoesNotExist() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Updated Java Conference");
        request.setDescription("Advanced Java development");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.now().plusDays(10));
        request.setCapacity(150);
        request.setDurationHours(5.0);

        when(eventService.updateEvent(eq(99L), any(EventRequest.class)))
                .thenThrow(new EventNotFoundException("Event Not Found"));

        mockMvc.perform(put("/api/events/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Event Not Found"));

        verify(eventService, times(1))
                .updateEvent(eq(99L), any(EventRequest.class));
    }
    @Test
    void testDeleteEventSuccessfully() throws Exception {

        doNothing().when(eventService).deleteEventById(1L);

        mockMvc.perform(delete("/api/events/1"))
                .andExpect(status().isNoContent());

        verify(eventService, times(1)).deleteEventById(1L);
    }
    @Test
    void testDeleteEventWhenEventDoesNotExist() throws Exception {

        doThrow(new EventNotFoundException("Event Not Found"))
                .when(eventService).deleteEventById(99L);

        mockMvc.perform(delete("/api/events/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Event Not Found"));

        verify(eventService, times(1)).deleteEventById(99L);
    }
    @Test
    void testCreateEventWithBlankTitle() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("");
        request.setDescription("Java development conference");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.now().plusDays(10));
        request.setCapacity(100);
        request.setDurationHours(4.0);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title")
                        .value("Title is required"));

        verify(eventService, never()).createEvent(any(EventRequest.class));
    }
    @Test
    void testCreateEventWithEventCapacityLessThanOne() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Java Conference");
        request.setDescription("Java development conference");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.now().plusDays(10));
        request.setCapacity(0);
        request.setDurationHours(4.0);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.capacity")
                        .value("Capacity must be greater than zero"));

        verify(eventService, never()).createEvent(any(EventRequest.class));
    }
    @Test
    void testCreateEventWithDurationHoursZeroOrLessThanZero() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Java Conference");
        request.setDescription("Java development conference");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.now().plusDays(10));
        request.setCapacity(100);
        request.setDurationHours(0.0);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.durationHours")
                        .value("Duration hours must be greater than zero"));

        verify(eventService, never()).createEvent(any(EventRequest.class));
    }
    @Test
    void testCreateEventWithBlankLocation() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Java Conference");
        request.setDescription("Java development conference");
        request.setLocation(" ");
        request.setEventDate(LocalDateTime.now().plusDays(10));
        request.setCapacity(100);
        request.setDurationHours(4.0);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.location")
                        .value("Location is required"));

        verify(eventService, never()).createEvent(any(EventRequest.class));
    }
    @Test
    void testCreateEventWithPastDate() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Java Conference");
        request.setDescription("Java development conference");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.now().minusDays(5));
        request.setCapacity(100);
        request.setDurationHours(4.0);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.eventDate")
                        .value("Event date must be in the future"));


        verify(eventService, never()).createEvent(any(EventRequest.class));
    }
    @Test
    void testCreateEventWithEmptyDescription() throws Exception {

        EventRequest request = new EventRequest();
        request.setTitle("Java Conference");
        request.setDescription(" ");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.now().plusDays(10));
        request.setCapacity(100);
        request.setDurationHours(4.0);

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.description")
                        .value("Description is required"));


        verify(eventService, never()).createEvent(any(EventRequest.class));
    }
}
