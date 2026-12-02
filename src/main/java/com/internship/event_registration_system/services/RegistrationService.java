package com.internship.event_registration_system.services;

import com.internship.event_registration_system.dtos.requests.RegistrationRequest;
import com.internship.event_registration_system.dtos.responses.RegistrationResponse;
import com.internship.event_registration_system.exceptions.EventNotFoundException;
import com.internship.event_registration_system.exceptions.DuplicateRegistrationException;
import com.internship.event_registration_system.exceptions.RegistrationNotFoundException;
import com.internship.event_registration_system.models.*;
import com.internship.event_registration_system.repositories.AttendeeRepository;
import com.internship.event_registration_system.repositories.EventRepository;
import com.internship.event_registration_system.repositories.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final AttendeeRepository attendeeRepository;
    private final EventRepository eventRepository;

    public RegistrationService(
            RegistrationRepository registrationRepository,
            AttendeeRepository attendeeRepository,
            EventRepository eventRepository) {
        this.registrationRepository = registrationRepository;
        this.attendeeRepository = attendeeRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional
    public RegistrationResponse registerForEvent(RegistrationRequest request) {

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new EventNotFoundException("Event Not Found"));

        Attendee attendee = attendeeRepository.findByEmail(request.getEmail())
                .orElseGet(() -> {
                    Attendee newAttendee = new Attendee();
                    newAttendee.setFirstName(request.getFirstName());
                    newAttendee.setLastName(request.getLastName());
                    newAttendee.setEmail(request.getEmail());
                    return attendeeRepository.save(newAttendee);
                });

        Optional<Registration> existingRegistration =
                registrationRepository.findByAttendeeIdAndEventId(
                        attendee.getId(), event.getId());

        if (existingRegistration.isPresent()) {

            Registration registration = existingRegistration.get();

            if (registration.getStatus() == RegistrationStatus.CONFIRMED) {
                throw new DuplicateRegistrationException(
                        "You have already registered for this event");
            }

            if (registration.getStatus() == RegistrationStatus.CANCELED) {

                long confirmedRegistrations =
                        registrationRepository.countByEventIdAndStatus(
                                event.getId(), RegistrationStatus.CONFIRMED);

                if (confirmedRegistrations >= event.getCapacity()) {
                    throw new IllegalStateException("Event is fully booked");
                }

                registration.setStatus(RegistrationStatus.CONFIRMED);
                registration.setRegistrationDate(LocalDateTime.now());

                Registration saved = registrationRepository.save(registration);

                return mapToResponse(saved);
            }
        }

        long confirmedRegistrations =
                registrationRepository.countByEventIdAndStatus(
                        event.getId(), RegistrationStatus.CONFIRMED);

        if (confirmedRegistrations >= event.getCapacity()) {
            throw new IllegalStateException("Event is fully booked");
        }

        Registration registration = new Registration();
        registration.setAttendee(attendee);
        registration.setEvent(event);
        registration.setRegistrationDate(LocalDateTime.now());
        registration.setStatus(RegistrationStatus.CONFIRMED);

        Registration savedRegistration = registrationRepository.save(registration);

        RegistrationResponse response = new RegistrationResponse();
        response.setId(savedRegistration.getId());
        response.setAttendeeName(
                attendee.getFirstName() + " " + attendee.getLastName());
        response.setEmail(attendee.getEmail());
        response.setEventTitle(event.getTitle());
        response.setRegistrationDate(savedRegistration.getRegistrationDate());
        response.setStatus(savedRegistration.getStatus());

        return response;
    }

    private RegistrationResponse mapToResponse(Registration saved) {

        RegistrationResponse response = new RegistrationResponse();
        response.setId(saved.getId());
        response.setAttendeeName(
                saved.getAttendee().getFirstName() + " " +
                        saved.getAttendee().getLastName());
        response.setEmail(saved.getAttendee().getEmail());
        response.setEventTitle(saved.getEvent().getTitle());
        response.setRegistrationDate(saved.getRegistrationDate());
        response.setStatus(saved.getStatus());

        return response;
    }


    @Transactional(readOnly = true)
    public List<RegistrationResponse> getAllRegistrations() {

        List<Registration> registrations = registrationRepository.findAll();

        return registrations.stream()
                .map(registration -> {
                    RegistrationResponse response = new RegistrationResponse();

                    response.setId(registration.getId());
                    response.setAttendeeName(
                            registration.getAttendee().getFirstName() + " " +
                                    registration.getAttendee().getLastName()
                    );
                    response.setEmail(registration.getAttendee().getEmail());
                    response.setEventTitle(registration.getEvent().getTitle());
                    response.setRegistrationDate(registration.getRegistrationDate());
                    response.setStatus(registration.getStatus());

                    return response;
                })
                .toList();
    }
    @Transactional(readOnly = true)
    public List<RegistrationResponse> getAttendeeRegistrations(String email) {

        List<Registration> registrations =
                registrationRepository.findByAttendeeEmail(email);

        return registrations.stream()
                .map(registration -> {
                    RegistrationResponse response = new RegistrationResponse();

                    response.setId(registration.getId());
                    response.setAttendeeName(
                            registration.getAttendee().getFirstName() + " " +
                                    registration.getAttendee().getLastName()
                    );
                    response.setEmail(registration.getAttendee().getEmail());
                    response.setEventTitle(registration.getEvent().getTitle());
                    response.setRegistrationDate(registration.getRegistrationDate());
                    response.setStatus(registration.getStatus());

                    return response;
                })
                .toList();
    }
    @Transactional
    public RegistrationResponse cancelRegistration(Long registrationId) {

        Registration registration = registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(
                        "Registration not found with ID: " + registrationId));

        if (registration.getStatus() == RegistrationStatus.CANCELED) {
            throw new IllegalStateException(
                    "This registration has already been cancelled");
        }

        registration.setStatus(RegistrationStatus.CANCELED);

        Registration savedRegistration = registrationRepository.save(registration);

        RegistrationResponse response = new RegistrationResponse();

        response.setId(savedRegistration.getId());
        response.setAttendeeName(
                savedRegistration.getAttendee().getFirstName() + " " +
                        savedRegistration.getAttendee().getLastName());
        response.setEmail(savedRegistration.getAttendee().getEmail());
        response.setEventTitle(savedRegistration.getEvent().getTitle());
        response.setRegistrationDate(savedRegistration.getRegistrationDate());
        response.setStatus(savedRegistration.getStatus());

        return response;
    }
}