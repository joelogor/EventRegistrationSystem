package com.internship.event_registration_system.services;

import com.internship.event_registration_system.dtos.requests.EventRequest;
import com.internship.event_registration_system.dtos.responses.EventResponse;
import com.internship.event_registration_system.exceptions.DuplicateEventException;
import com.internship.event_registration_system.exceptions.EventNotFoundException;
import com.internship.event_registration_system.models.Event;
import com.internship.event_registration_system.repositories.EventRepository;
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
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;
    @InjectMocks
    private EventService eventService;

    @Test
    void testEventCreatedSuccessfully(){
        EventRequest request = new EventRequest();

        request.setTitle("Java Conference");
        request.setDescription("Java development conference");
        request.setLocation("Enugu");
        request.setEventDate(LocalDateTime.of(2026, 12, 20, 10, 0));
        request.setDurationHours(5.0);
        request.setCapacity(100);

        when(eventRepository.existsByTitleAndEventDateAndLocation(
                request.getTitle(),
                request.getEventDate(),
                request.getLocation()
        )).thenReturn(false);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
            Event event = invocation.getArgument(0);
            event.setId(1L);
            return event;
        });
        EventResponse response = eventService.createEvent(request);
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Java Conference", response.getTitle());
        assertEquals("Enugu", response.getLocation());
        assertEquals(100, response.getCapacity());

        verify(eventRepository, times(1)).save(any(Event.class));



    }
    @Test
    void testDuplicateEventIsRejected() {
        EventRequest request = new EventRequest();
        request.setTitle("Java Conference");
        request.setDescription("Java development conference");
        request.setLocation("Enugu");
        request.setEventDate(LocalDateTime.of(2026, 12, 20, 10, 0));
        request.setDurationHours(5.0);
        request.setCapacity(100);

        when(eventRepository.existsByTitleAndEventDateAndLocation(
                request.getTitle(),
                request.getEventDate(),
                request.getLocation()
        )).thenReturn(true);

        assertThrows(DuplicateEventException.class,
                () -> eventService.createEvent(request));

        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void testGetEventByIdSuccessfully() {
        Event event = new Event();
        event.setId(1L);
        event.setTitle("Java Conference");
        event.setDescription("Java development conference");
        event.setLocation("Enugu");
        event.setEventDate(LocalDateTime.of(2026, 12, 20, 10, 0));
        event.setDurationHours(5.0);
        event.setCapacity(100);

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(event));

        EventResponse response = eventService.getEventById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Java Conference", response.getTitle());

        verify(eventRepository, times(1)).findById(1L);
    }
    @Test
    void testGetEventByIdThrowsExceptionWhenEventDoesNotExist() {
        when(eventRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class,
                () -> eventService.getEventById(100L));

        verify(eventRepository, times(1)).findById(100L);
    }
    @Test
    void testGetAllEventsSuccessfully() {
        Event event1 = new Event();
        event1.setId(1L);
        event1.setTitle("Java Conference");

        Event event2 = new Event();
        event2.setId(2L);
        event2.setTitle("Spring Boot Workshop");

        when(eventRepository.findAll())
                .thenReturn(List.of(event1, event2));

        List<EventResponse> responses = eventService.getAllEvents();

        assertEquals(2, responses.size());
        assertEquals("Java Conference", responses.get(0).getTitle());
        assertEquals("Spring Boot Workshop", responses.get(1).getTitle());

        verify(eventRepository, times(1)).findAll();
    }
    @Test
    void testUpdateEventSuccessfully() {
        Event existingEvent = new Event();
        existingEvent.setId(1L);
        existingEvent.setTitle("Java Conference");
        existingEvent.setDescription("Old description");
        existingEvent.setLocation("Enugu");
        existingEvent.setEventDate(LocalDateTime.of(2026, 12, 20, 10, 0));
        existingEvent.setDurationHours(5.0);
        existingEvent.setCapacity(100);

        EventRequest request = new EventRequest();
        request.setTitle("Spring Boot Conference");
        request.setDescription("Updated description");
        request.setLocation("Lagos");
        request.setEventDate(LocalDateTime.of(2026, 12, 25, 10, 0));
        request.setDurationHours(6.0);
        request.setCapacity(150);

        when(eventRepository.findById(1L))
                .thenReturn(Optional.of(existingEvent));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse response = eventService.updateEvent(1L, request);

        assertEquals("Spring Boot Conference", response.getTitle());
        assertEquals("Updated description", response.getDescription());
        assertEquals("Lagos", response.getLocation());
        assertEquals(150, response.getCapacity());

        verify(eventRepository, times(1)).save(any(Event.class));
    }
    @Test
    void testUpdateEventThrowsExceptionWhenEventDoesNotExist() {
        EventRequest request = new EventRequest();

        when(eventRepository.findById(0L))
                .thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class,
                () -> eventService.updateEvent(0L, request));

        verify(eventRepository, never()).save(any(Event.class));
    }
    @Test
    void testDeleteEventSuccessfully() {
            Event event = new Event();
            event.setId(1L);

            when(eventRepository.findById(1L))
                    .thenReturn(Optional.of(event));

            eventService.deleteEventById(1L);

            verify(eventRepository, times(1)).findById(1L);
            verify(eventRepository, times(1)).delete(event);
         
    }
    @Test
    void testDeleteEventByIdThrowsExceptionWhenTheEventDoesNotExist(){
        when(eventRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class,
                () -> eventService.deleteEventById(100L));

        verify(eventRepository, never()).delete(any(Event.class));

    }





}