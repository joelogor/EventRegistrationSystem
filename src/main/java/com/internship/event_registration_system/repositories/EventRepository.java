package com.internship.event_registration_system.repositories;

import com.internship.event_registration_system.models.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface EventRepository extends JpaRepository<Event, Long> {
    boolean existsByTitleAndEventDateAndLocation(
            String title,
            LocalDateTime eventDate,
            String location
    );


}
