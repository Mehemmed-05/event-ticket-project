package com.project.event_ticket.services.impl;

import com.project.event_ticket.domain.CreateEventRequest;
import com.project.event_ticket.domain.UpdateEventRequest;
import com.project.event_ticket.domain.UpdateTicketTypeRequest;
import com.project.event_ticket.domain.entities.Event;
import com.project.event_ticket.domain.entities.EventStatusEnum;
import com.project.event_ticket.domain.entities.TicketType;
import com.project.event_ticket.domain.entities.User;
import com.project.event_ticket.exceptions.*;
import com.project.event_ticket.repositories.EventRepository;
import com.project.event_ticket.repositories.UserRepository;
import com.project.event_ticket.services.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @Override
    @Transactional
    public Event createEvent(Jwt jwt, CreateEventRequest eventRequest) {
        UUID organizerId = UUID.fromString(jwt.getSubject());

        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + organizerId + " not found"));

        Event newEvent = new Event();

        List<TicketType> ticketTypes = eventRequest.getTicketTypes().stream()
                .map(ticketTypeRequest -> {
                    TicketType newTicketType = new TicketType();
                    newTicketType.setName(ticketTypeRequest.getName());
                    newTicketType.setPrice(ticketTypeRequest.getPrice());
                    newTicketType.setDescription(ticketTypeRequest.getDescription());
                    newTicketType.setTotalAvailable(ticketTypeRequest.getTotalAvailable());
                    newTicketType.setEvent(newEvent);

                    return newTicketType;
                }).toList();

        newEvent.setName(eventRequest.getName());
        newEvent.setStart(eventRequest.getStart());
        newEvent.setEnd(eventRequest.getEnd());
        newEvent.setVenue(eventRequest.getVenue());
        newEvent.setSalesStart(eventRequest.getSalesStart());
        newEvent.setSalesEnd(eventRequest.getSalesEnd());
        newEvent.setStatus(eventRequest.getStatus());
        newEvent.setOrganizer(organizer);
        newEvent.setTicketTypes(ticketTypes);

        return eventRepository.save(newEvent);
    }

    @Override
    public Page<Event> listEventsForOrganizer(UUID organizerId, Pageable pageable) {
        return eventRepository.findByOrganizerId(organizerId, pageable);
    }

    @Override
    public Event getEventForOrganizer(UUID organizerId, UUID eventId) {
        return eventRepository.findByIdAndOrganizerId(eventId, organizerId)
                .orElseThrow(() -> new EventNotFoundException("Event with id " + eventId + " does not exist"));
    }

    @Override
    @Transactional
    public Event updateEventForOrganizer(UUID organizerId, UUID eventId, UpdateEventRequest eventRequest) {
        if(eventRequest.getId() == null) {
            throw new EventUpdateException("Event id cannot be null");
        }

        if(!eventId.equals(eventRequest.getId())) {
            throw new EventUpdateException("Cannot update the ID of an event");
        }
        Event existingEvent = getEventForOrganizer(organizerId, eventId);
        existingEvent.setName(eventRequest.getName());
        existingEvent.setStart(eventRequest.getStart());
        existingEvent.setEnd(eventRequest.getEnd());
        existingEvent.setVenue(eventRequest.getVenue());
        existingEvent.setSalesStart(eventRequest.getSalesStart());
        existingEvent.setSalesEnd(eventRequest.getSalesEnd());
        existingEvent.setStatus(eventRequest.getStatus());

        //
        Set<UUID> requestTicketTypesIds = eventRequest.getTicketTypes()
                .stream()
                .map(UpdateTicketTypeRequest::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        existingEvent.getTicketTypes().removeIf(existingTicketType ->
                !requestTicketTypesIds.contains(existingTicketType.getId())
        );

        Map<UUID, TicketType> existingTicketTypesIndex = existingEvent.getTicketTypes().stream()
                        .collect(Collectors.toMap(TicketType::getId, Function.identity()));

        for (UpdateTicketTypeRequest ticketTypeRequest : eventRequest.getTicketTypes()) {
            if(ticketTypeRequest.getId() == null) {
                TicketType newTicketType = new TicketType();
                newTicketType.setName(ticketTypeRequest.getName());
                newTicketType.setPrice(ticketTypeRequest.getPrice());
                newTicketType.setDescription(ticketTypeRequest.getDescription());
                newTicketType.setTotalAvailable(ticketTypeRequest.getTotalAvailable());
                newTicketType.setEvent(existingEvent);

                existingEvent.getTicketTypes().add(newTicketType);
            } else if(existingTicketTypesIndex.containsKey(ticketTypeRequest.getId())) {
                TicketType existingTicketType = existingTicketTypesIndex.get(ticketTypeRequest.getId());
                existingTicketType.setName(ticketTypeRequest.getName());
                existingTicketType.setPrice(ticketTypeRequest.getPrice());
                existingTicketType.setDescription(ticketTypeRequest.getDescription());
                existingTicketType.setTotalAvailable(ticketTypeRequest.getTotalAvailable());
            } else {
                throw new TicketTypeNotFoundException(
                        "Ticket type with ID " + ticketTypeRequest.getId() + " does not exist");
            }
        }

//        existingEvent.setTicketTypes(ticketTypes);

        return eventRepository.save(existingEvent);
    }

    @Override
    @Transactional
    public void deleteEventForOrganizer(UUID organizerId, UUID eventId) {
        Event foundEvent = getEventForOrganizer(organizerId, eventId);

        eventRepository.delete(foundEvent);
    }

    @Override
    public Page<Event> listPublishedEvents(Pageable pageable) {
        return eventRepository.findByStatus(EventStatusEnum.PUBLISHED, pageable);
    }

    @Override
    public Page<Event> searchPublishedEvents(String query, Pageable pageable) {
        return eventRepository.searchEvents(query, pageable);
    }

    @Override
    public Event getPublishedEvent(UUID publishedEventId) {
        return eventRepository.findByIdAndStatus(publishedEventId, EventStatusEnum.PUBLISHED)
                .orElseThrow(() -> new EventNotFoundException(
                        "Published event with id " + publishedEventId + " not found")
                );
    }


}
