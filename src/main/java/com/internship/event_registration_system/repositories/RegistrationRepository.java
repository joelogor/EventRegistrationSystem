package com.internship.event_registration_system.repositories;

import com.internship.event_registration_system.models.Registration;
import com.internship.event_registration_system.models.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    boolean existsByAttendeeIdAndEventId(Long attendeeId, Long eventId);

    long countByEventIdAndStatus(Long eventId, RegistrationStatus status);

    List<Registration> findAll();
    List<Registration> findByAttendeeEmail(String email);
    Optional<Registration> findByAttendeeIdAndEventId(
            Long attendeeId, Long eventId);
}