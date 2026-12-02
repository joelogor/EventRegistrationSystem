package com.internship.event_registration_system.dtos.responses;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
public class EventErrorResponse {
    private String message;
    private Map<String, String> fieldErrors;
    private LocalDateTime timestamp;
    private int status;
}
