package com.example.tools;

import com.example.enitity.SupportTicket;
import com.example.service.SupportTicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ITSupportTicketTool {

    private final SupportTicketService service;

    @Tool(description = "Create a support ticket with issue description and email")
    public SupportTicket createTicket(@ToolParam(description = "Issue description") String description,
                                      @ToolParam(description = "User email") String email) {
        return service.createSupportTicket(description, email);
    }

    @Tool(description = "Add comment to a support ticket")
    public String addComment(@ToolParam(description = "Ticket ID") Long id,
                             @ToolParam(description = "Comment text") String comment) {
        return service.addComment(id, comment);
    }

    @Tool(description = "Escalate a support ticket to high priority")
    public String escalateTicket(@ToolParam(description = "Ticket ID") Long id) {
        return service.escalateTicket(id);
    }

    @Tool(description = "Get details of a support ticket by its ID")
    public SupportTicket getTicketDetails(@ToolParam(description = "Ticket ID") Long id) {
        return service.getTicketDetails(id);
    }

    @Tool(description = "List all support tickets")
    public List<SupportTicket> listAllTickets() {
        return service.getAllTickets();
    }

}
