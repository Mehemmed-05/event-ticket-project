package com.project.event_ticket.services;

import com.project.event_ticket.domain.entities.QrCode;
import com.project.event_ticket.domain.entities.Ticket;

public interface QrCodeService {
    QrCode generateQrCode(Ticket ticket);
}
