package com.internship.event_registration_system.repositories;

import com.internship.event_registration_system.models.Attendee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AttendeeRepository extends JpaRepository<Attendee, Long> {
    boolean existsByEmail(String email);
    Optional<Attendee> findByEmail(String email);
}