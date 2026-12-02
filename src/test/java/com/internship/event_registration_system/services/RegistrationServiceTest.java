
package com.internship.event_registration_system.services;

import com.internship.event_registration_system.dtos.requests.RegistrationRequest;
import com.internship.event_registration_system.dtos.responses.RegistrationResponse;
import com.internship.event_registration_system.exceptions.DuplicateRegistrationException;
import com.internship.event_registration_system.exceptions.EventNotFoundException;
import com.internship.event_registration_system.exceptions.RegistrationNotFoundException;
import com.internship.event_registration_system.models.*;
import com.internship.event_registration_system.repositories.AttendeeRepository;
import com.internship.event_registration_system.repositories.EventRepository;
import com.internship.event_registration_system.repositories.RegistrationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @Mock
    private AttendeeRepository attendeeRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private RegistrationService registrationService;

    private Event event;
    private Attendee attendee;
    private Registration registration;
    private RegistrationRequest request;

    @BeforeEach
    void setUp() {

        event = new Event();
        event.setId(1L);
        event.setTitle("Java Conference");
        event.setCapacity(10);

        attendee = new Attendee();
        attendee.setId(1L);
        attendee.setFirstName("Ebuka");
        attendee.setLastName("Ogor");
        attendee.setEmail("ebuka@gmail.com");

        registration = new Registration();
        registration.setId(1L);
        registration.setAttendee(attendee);
        registration.setEvent(event);
        registration.setRegistrationDate(LocalDateTime.now());
        registration.setStatus(RegistrationStatus.CONFIRMED);

        request = new RegistrationRequest();
        request.setFirstName("Ebuka");
        request.setLastName("Ogor");
        request.setEmail("ebuka@gmail.com");
        request.setEventId(1L);
    }

    @Test
    void testRegisterForEventSuccessfully() {

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(attendeeRepository.findByEmail("ebuka@gmail.com"))
                .thenReturn(Optional.of(attendee));
        when(registrationRepository.findByAttendeeIdAndEventId(1L, 1L))
                .thenReturn(Optional.empty());
        when(registrationRepository.countByEventIdAndStatus(
                1L, RegistrationStatus.CONFIRMED)).thenReturn(0L);

        when(registrationRepository.save(any(Registration.class)))
                .thenAnswer(invocation -> {
                    Registration saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        RegistrationResponse response =
                registrationService.registerForEvent(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Ebuka Ogor", response.getAttendeeName());
        assertEquals("ebuka@gmail.com", response.getEmail());
        assertEquals("Java Conference", response.getEventTitle());
        assertEquals(RegistrationStatus.CONFIRMED, response.getStatus());

        verify(registrationRepository, times(1))
                .save(any(Registration.class));
    }

    @Test
    void testRegisterForEventWithNewAttendeeSuccessfully() {

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(attendeeRepository.findByEmail("ebuka@gmail.com"))
                .thenReturn(Optional.empty());

        when(attendeeRepository.save(any(Attendee.class)))
                .thenAnswer(invocation -> {
                    Attendee saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        when(registrationRepository.findByAttendeeIdAndEventId(1L, 1L))
                .thenReturn(Optional.empty());
        when(registrationRepository.countByEventIdAndStatus(
                1L, RegistrationStatus.CONFIRMED)).thenReturn(0L);

        when(registrationRepository.save(any(Registration.class)))
                .thenAnswer(invocation -> {
                    Registration saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        RegistrationResponse response =
                registrationService.registerForEvent(request);

        assertNotNull(response);
        assertEquals("Ebuka Ogor", response.getAttendeeName());

        verify(attendeeRepository, times(1))
                .save(any(Attendee.class));
        verify(registrationRepository, times(1))
                .save(any(Registration.class));
    }

    @Test
    void testRegisterForEventWithDuplicateRegistrationThrowsException() {

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(attendeeRepository.findByEmail("ebuka@gmail.com"))
                .thenReturn(Optional.of(attendee));
        when(registrationRepository.findByAttendeeIdAndEventId(1L, 1L))
                .thenReturn(Optional.of(registration));

        DuplicateRegistrationException exception = assertThrows(
                DuplicateRegistrationException.class,
                () -> registrationService.registerForEvent(request)
        );

        assertEquals(
                "You have already registered for this event",
                exception.getMessage()
        );

        verify(registrationRepository, never())
                .save(any(Registration.class));
    }

    @Test
    void testRegisterForEventWhenEventDoesNotExistThrowsException() {

        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
                EventNotFoundException.class,
                () -> registrationService.registerForEvent(request)
        );

        verify(registrationRepository, never())
                .save(any(Registration.class));
    }

    @Test
    void testRegisterForEventWhenEventIsFullyBookedThrowsException() {

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(attendeeRepository.findByEmail("ebuka@gmail.com"))
                .thenReturn(Optional.of(attendee));
        when(registrationRepository.findByAttendeeIdAndEventId(1L, 1L))
                .thenReturn(Optional.empty());
        when(registrationRepository.countByEventIdAndStatus(
                1L, RegistrationStatus.CONFIRMED)).thenReturn(10L);

        assertThrows(
                IllegalStateException.class,
                () -> registrationService.registerForEvent(request)
        );

        verify(registrationRepository, never())
                .save(any(Registration.class));
    }

    @Test
    void testReRegisterAfterCancellationSuccessfully() {

        registration.setStatus(RegistrationStatus.CANCELED);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(attendeeRepository.findByEmail("ebuka@gmail.com"))
                .thenReturn(Optional.of(attendee));
        when(registrationRepository.findByAttendeeIdAndEventId(1L, 1L))
                .thenReturn(Optional.of(registration));
        when(registrationRepository.countByEventIdAndStatus(
                1L, RegistrationStatus.CONFIRMED)).thenReturn(5L);
        when(registrationRepository.save(registration))
                .thenReturn(registration);

        RegistrationResponse response =
                registrationService.registerForEvent(request);

        assertEquals(1L, response.getId());
        assertEquals(RegistrationStatus.CONFIRMED, response.getStatus());

        verify(registrationRepository, times(1)).save(registration);
    }

    @Test
    void testGetAllRegistrationsSuccessfully() {

        when(registrationRepository.findAll())
                .thenReturn(List.of(registration));

        List<RegistrationResponse> responses =
                registrationService.getAllRegistrations();

        assertEquals(1, responses.size());
        assertEquals("Ebuka Ogor", responses.get(0).getAttendeeName());
        assertEquals("Java Conference", responses.get(0).getEventTitle());

        verify(registrationRepository, times(1)).findAll();
    }

    @Test
    void testGetAttendeeRegistrationsSuccessfully() {

        when(registrationRepository.findByAttendeeEmail("ebuka@gmail.com"))
                .thenReturn(List.of(registration));

        List<RegistrationResponse> responses =
                registrationService.getAttendeeRegistrations("ebuka@gmail.com");

        assertEquals(1, responses.size());
        assertEquals("ebuka@gmail.com", responses.get(0).getEmail());

        verify(registrationRepository, times(1))
                .findByAttendeeEmail("ebuka@gmail.com");
    }

    @Test
    void testCancelRegistrationSuccessfully() {

        when(registrationRepository.findById(1L))
                .thenReturn(Optional.of(registration));
        when(registrationRepository.save(registration))
                .thenReturn(registration);

        RegistrationResponse response =
                registrationService.cancelRegistration(1L);

        assertEquals(RegistrationStatus.CANCELED, response.getStatus());

        verify(registrationRepository, times(1)).save(registration);
    }

    @Test
    void testCancelRegistrationWhenNotFoundThrowsException() {

        when(registrationRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                RegistrationNotFoundException.class,
                () -> registrationService.cancelRegistration(99L)
        );

        verify(registrationRepository, never())
                .save(any(Registration.class));
    }

    @Test
    void testCancelAlreadyCancelledRegistrationThrowsException() {

        registration.setStatus(RegistrationStatus.CANCELED);

        when(registrationRepository.findById(1L))
                .thenReturn(Optional.of(registration));

        assertThrows(
                IllegalStateException.class,
                () -> registrationService.cancelRegistration(1L)
        );

        verify(registrationRepository, never())
                .save(any(Registration.class));
    }
}
