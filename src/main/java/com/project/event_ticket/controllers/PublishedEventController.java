package com.project.event_ticket.controllers;

import com.project.event_ticket.domain.dtos.GetPublishedEventResponseDto;
import com.project.event_ticket.domain.dtos.ListPublishedEventResponseDto;
import com.project.event_ticket.domain.entities.Event;
import com.project.event_ticket.mappers.EventMapper;
import com.project.event_ticket.services.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/published-events")
@RequiredArgsConstructor
public class PublishedEventController {

    private final EventService eventService;
    private final EventMapper eventMapper;

    @GetMapping
    public ResponseEntity<Page<ListPublishedEventResponseDto>> listPublishedEvents(
            @RequestParam(required = false) String q,
            Pageable pageable
    ) {
        Page<Event> publishedEvents;
        if(q != null && !q.trim().isEmpty()) {
            publishedEvents = eventService.searchPublishedEvents(q, pageable);
        } else {
            publishedEvents = eventService.listPublishedEvents(pageable);
        }

        return ResponseEntity.ok(
                publishedEvents.map(eventMapper::toListPublishedEventDto)
        );
    }

    @GetMapping("/{published_event_id}")
    public ResponseEntity<GetPublishedEventResponseDto> getPublishedEvent(
            @PathVariable("published_event_id") UUID publishedEventId
    ) {
        Event publishedEvent = eventService.getPublishedEvent(publishedEventId);
        GetPublishedEventResponseDto publishedEventDto = eventMapper.toGetPublishedEventDto(publishedEvent);

        return ResponseEntity.ok(publishedEventDto);
    }
}
