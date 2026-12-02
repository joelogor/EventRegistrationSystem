package com.internship.event_registration_system.services;

import com.internship.event_registration_system.controllers.RegistrationController;
import com.internship.event_registration_system.dtos.requests.RegistrationRequest;
import com.internship.event_registration_system.dtos.responses.RegistrationResponse;
import com.internship.event_registration_system.models.RegistrationStatus;
import com.internship.event_registration_system.services.RegistrationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RegistrationController.class)
class RegistrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RegistrationService registrationService;

    private RegistrationRequest request;
    private RegistrationResponse response;

    @BeforeEach
    void setUp() {

        request = new RegistrationRequest();
        request.setFirstName("Ebuka");
        request.setLastName("Ogor");
        request.setEmail("ebuka@gmail.com");
        request.setEventId(1L);

        response = new RegistrationResponse();
        response.setId(1L);
        response.setAttendeeName("Ebuka Ogor");
        response.setEmail("ebuka@gmail.com");
        response.setEventTitle("Java Conference");
        response.setRegistrationDate(LocalDateTime.now());
        response.setStatus(RegistrationStatus.CONFIRMED);
    }

    @Test
    void testRegisterForEventSuccessfully() throws Exception {

        when(registrationService.registerForEvent(any(RegistrationRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/registrations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.attendeeName").value("Ebuka Ogor"))
                .andExpect(jsonPath("$.email").value("ebuka@gmail.com"))
                .andExpect(jsonPath("$.eventTitle").value("Java Conference"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        verify(registrationService, times(1))
                .registerForEvent(any(RegistrationRequest.class));
    }

    @Test
    void testGetAllRegistrationsSuccessfully() throws Exception {

        when(registrationService.getAllRegistrations())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/registrations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].attendeeName").value("Ebuka Ogor"))
                .andExpect(jsonPath("$[0].email").value("ebuka@gmail.com"));

        verify(registrationService, times(1)).getAllRegistrations();
    }

    @Test
    void testGetAttendeeRegistrationsSuccessfully() throws Exception {

        when(registrationService.getAttendeeRegistrations("ebuka@gmail.com"))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/registrations/attendee/{email}",
                        "ebuka@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("ebuka@gmail.com"));

        verify(registrationService, times(1))
                .getAttendeeRegistrations("ebuka@gmail.com");
    }

    @Test
    void testCancelRegistrationSuccessfully() throws Exception {

        response.setStatus(RegistrationStatus.CANCELED);

        when(registrationService.cancelRegistration(1L))
                .thenReturn(response);

        mockMvc.perform(delete("/api/registrations/{registrationId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("CANCELED"));

        verify(registrationService, times(1)).cancelRegistration(1L);
    }
}
