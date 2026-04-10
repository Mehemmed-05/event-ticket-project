package com.project.event_ticket.controllers;

import com.project.event_ticket.domain.CreateEventRequest;
import com.project.event_ticket.domain.UpdateEventRequest;
import com.project.event_ticket.domain.dtos.*;
import com.project.event_ticket.domain.entities.Event;
import com.project.event_ticket.mappers.EventMapper;
import com.project.event_ticket.services.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import static com.project.event_ticket.util.JwtUtil.parseUserId;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    @PostMapping
    public ResponseEntity<CreateEventResponseDto> createEvent(
            @Valid @RequestBody CreateEventRequestDto requestDto,
            @AuthenticationPrincipal Jwt jwt
    ) {
        CreateEventRequest createEventRequest = eventMapper.toEventRequest(requestDto);

        Event createdEvent = eventService.createEvent(jwt, createEventRequest);
        CreateEventResponseDto createdCreateEventResponseDto = eventMapper.toCreateEventDto(createdEvent);

        return new ResponseEntity<>(createdCreateEventResponseDto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<ListEventResponseDto>> listEvents(
            @AuthenticationPrincipal Jwt jwt, Pageable pageable
    ) {
        UUID userId = parseUserId(jwt);
        Page<Event> events = eventService.listEventsForOrganizer(userId, pageable);

        return ResponseEntity.ok(
                events.map(eventMapper::toListEventDto)
        );
    }

    @GetMapping("/{event_id}")
    public ResponseEntity<GetEventResponseDto> getEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("event_id") UUID eventId
    ) {
        UUID userId = parseUserId(jwt);
        Event foundEvent = eventService.getEventForOrganizer(userId, eventId);
        GetEventResponseDto foundCreateEventResponseDto = eventMapper.toGetEventDto(foundEvent);

        return ResponseEntity.ok(foundCreateEventResponseDto);
    }

    @PutMapping("/{event_id}")
    public ResponseEntity<UpdateEventResponseDto> updateEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("event_id") UUID eventId,
            @Valid @RequestBody UpdateEventRequestDto eventRequest
    ) {
        UUID userId = parseUserId(jwt);
        UpdateEventRequest updateEventRequest = eventMapper.toUpdateEventRequest(eventRequest);

        Event updatedEvent = eventService.updateEventForOrganizer(userId, eventId, updateEventRequest);
        UpdateEventResponseDto updatedEventDto = eventMapper.toUpdateEventDto(updatedEvent);

        return ResponseEntity.ok(updatedEventDto);
    }

    @DeleteMapping("/{event_id}")
    public ResponseEntity<Void> deleteEvent(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable("event_id") UUID eventId
    ) {
        UUID userId = parseUserId(jwt);
        eventService.deleteEventForOrganizer(userId, eventId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
