package com.project.event_ticket.mappers;

import com.project.event_ticket.domain.CreateEventRequest;
import com.project.event_ticket.domain.CreateTicketTypeRequest;
import com.project.event_ticket.domain.UpdateEventRequest;
import com.project.event_ticket.domain.UpdateTicketTypeRequest;
import com.project.event_ticket.domain.dtos.*;
import com.project.event_ticket.domain.entities.Event;
import com.project.event_ticket.domain.entities.TicketType;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

    CreateTicketTypeRequest toTicketTypeRequest(CreateTicketTypeRequestDto dto);
    CreateEventRequest toEventRequest(CreateEventRequestDto dto);

    CreateEventResponseDto toCreateEventDto(Event event);

    ListTicketTypeResponseDto toListTicketTypeDto(TicketType ticketType);
    ListEventResponseDto toListEventDto(Event event);

    GetEventResponseDto toGetEventDto(Event event);
    GetTicketTypeResponseDto toGetTicketTypeDto(TicketType ticketType);

    UpdateEventRequest toUpdateEventRequest(UpdateEventRequestDto dto);
    UpdateTicketTypeRequest toTicketTypeRequest(UpdateTicketTypeRequestDto ticketType);

    UpdateEventResponseDto toUpdateEventDto(Event event);
    UpdateTicketTypeResponseDto toUpdateTicketTypeDto(TicketType ticketType);
    
    ListPublishedEventResponseDto toListPublishedEventDto(Event event);

    GetPublishedEventResponseDto toGetPublishedEventDto(Event event);
    GetPublishedTicketTypeResponseDto toGetPublishedTicketTypeDto(TicketType ticketType);
}
