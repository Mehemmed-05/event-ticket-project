package com.project.event_ticket.services;

import com.project.event_ticket.domain.CreateEventRequest;
import com.project.event_ticket.domain.UpdateEventRequest;
import com.project.event_ticket.domain.entities.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;
import java.util.UUID;

public interface EventService {
    Event createEvent(Jwt jwt, CreateEventRequest eventRequest);
    Page<Event> listEventsForOrganizer(UUID organizerId, Pageable pageable);
    Event getEventForOrganizer(UUID organizerId, UUID eventId);
    Event updateEventForOrganizer(UUID organizerId, UUID eventId, UpdateEventRequest eventRequest);
    void deleteEventForOrganizer(UUID organizerId, UUID eventId);

    Page<Event> listPublishedEvents(Pageable pageable);
    Page<Event> searchPublishedEvents(String query, Pageable pageable);
    Event getPublishedEvent(UUID publishedEventId);
}
