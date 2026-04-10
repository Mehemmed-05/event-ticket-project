package com.project.event_ticket.domain.dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.project.event_ticket.domain.CreateTicketTypeRequest;
import com.project.event_ticket.domain.entities.EventStatusEnum;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateEventRequestDto {

    @NotBlank(message = "Event name is required")
    private String name;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime start;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime end;

    @NotBlank(message = "Venue information is required")
    private String venue;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime salesStart;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime salesEnd;

    @NotNull(message = "Event status must be provided")
    private EventStatusEnum status;

    @Valid
    @NotEmpty(message = "At least one ticket type is required")
    private List<CreateTicketTypeRequestDto> ticketTypes;
}
