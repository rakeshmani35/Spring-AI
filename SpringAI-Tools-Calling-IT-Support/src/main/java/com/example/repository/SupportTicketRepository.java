package com.example.repository;

import com.example.enitity.SupportTicket;
import com.example.enitity.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {

    List<SupportTicket> findByStatus(TicketStatus status);

    List<SupportTicket> findByAssignedTo(String assignedTo);

}
