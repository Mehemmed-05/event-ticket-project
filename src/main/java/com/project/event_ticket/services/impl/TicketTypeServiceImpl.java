package com.project.event_ticket.services.impl;

import com.project.event_ticket.domain.entities.Ticket;
import com.project.event_ticket.domain.entities.TicketStatusEnum;
import com.project.event_ticket.domain.entities.TicketType;
import com.project.event_ticket.domain.entities.User;
import com.project.event_ticket.exceptions.TicketTypeNotFoundException;
import com.project.event_ticket.exceptions.TicketsSoldOutException;
import com.project.event_ticket.exceptions.UserNotFoundException;
import com.project.event_ticket.repositories.TicketRepository;
import com.project.event_ticket.repositories.TicketTypeRepository;
import com.project.event_ticket.repositories.UserRepository;
import com.project.event_ticket.services.QrCodeService;
import com.project.event_ticket.services.TicketTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService {

    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final QrCodeService qrCodeService;

    @Override
    @Transactional
    public Ticket purchaseTicket(UUID userId, UUID ticketTypeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(
                        "User with ID " + userId + " not found"
                ));

        TicketType ticketType = ticketTypeRepository.findByIdWithLock(ticketTypeId)
                .orElseThrow(() -> new TicketTypeNotFoundException(
                        "Ticket with ID " + ticketTypeId + " not found"
                ));

        int purchasedTickets = ticketRepository.countByTicketTypeId(ticketType.getId());
        Integer totalAvailable = ticketType.getTotalAvailable();

        if(purchasedTickets >= totalAvailable) {
            throw new TicketsSoldOutException();
        }

        Ticket newTicket = new Ticket();
        newTicket.setStatus(TicketStatusEnum.PURCHASED);
        newTicket.setTicketType(ticketType);
        newTicket.setPurchaser(user);

        Ticket savedTicket = ticketRepository.save(newTicket);
        qrCodeService.generateQrCode(savedTicket);

        return ticketRepository.save(savedTicket);
    }
}
