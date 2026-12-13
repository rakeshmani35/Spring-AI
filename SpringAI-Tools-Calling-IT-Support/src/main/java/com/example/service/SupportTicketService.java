package com.example.service;

import com.example.enitity.Priority;
import com.example.enitity.SupportTicket;
import com.example.enitity.TicketStatus;
import com.example.repository.SupportTicketRepository;
import com.example.util.TicketHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;

    public SupportTicketService(SupportTicketRepository supportTicketRepository) {
        this.supportTicketRepository = supportTicketRepository;
    }

    // Create a new support ticket based on the description and customer email.
    public SupportTicket createSupportTicket(String description, String email) {
        SupportTicket ticket = new SupportTicket();
        ticket.setTitle(TicketHelper.generateTitle(description));
        ticket.setDescription(description);
        ticket.setCustomerEmail(email);
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(TicketHelper.detectPriority(description));
        ticket.setCategory(TicketHelper.detectCategory(description));
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticket.setAssignedTo(TicketHelper.assignEngineer(ticket.getCategory()));
        ticket.setSlaDeadline(TicketHelper.calculateSLA(ticket.getPriority()));
        return supportTicketRepository.save(ticket);
    }

    // Retrieve the details of a support ticket by its ID.
    public SupportTicket getTicketDetails(Long id) {
        return supportTicketRepository.findById(id).orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
    }

    // escalate a support ticket to high priority and mark it as escalated.
    public String escalateTicket(Long id) {
        SupportTicket supportTicket = getTicketDetails(id);
        supportTicket.setIsEscalated(true);
        supportTicket.setPriority(Priority.HIGH);
        supportTicket.setUpdatedAt(LocalDateTime.now());
        supportTicketRepository.save(supportTicket);
        return "Ticket " + id + " escalated to High priority.";
    }

    // Add a comment to a support ticket.
    public String addComment(Long id, String comment) {
        SupportTicket supportTicket = getTicketDetails(id);
        supportTicket.getComments().add(comment);
        supportTicket.setUpdatedAt(LocalDateTime.now());
        supportTicketRepository.save(supportTicket);
        return "Comment added to ticket " + id + ".";
    }

    // Retrieve all support tickets from the repository.
    public List<SupportTicket> getAllTickets() {
        return supportTicketRepository.findAll();
    }
}
