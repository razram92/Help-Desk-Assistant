//package com.substring.helpdesk.tools;
//
//import com.substring.helpdesk.service.EmailService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.ai.tool.annotation.Tool;
//import org.springframework.ai.tool.annotation.ToolParam;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//public class EmailTool {
//
//    private final EmailService emailService;
//
////    send the email to support team regarding new ticket
//
//    @Tool(description = "This tool helps to send email to support team regarding new ticket.")
//    public void sendEmailToSupportTeam(@ToolParam(description = "Email id associated with ticket for contact information.") String email, @ToolParam(description = "Short descriptoin of ticket summary.") String message){
//        // sending email to support team
//        System.out.println("going to send email to support team");
//        System.out.println("email id : "+email);
//        System.out.println("message : "+message);
//
//
//    }
//
//}

package com.substring.helpdesk.tools;

import com.substring.helpdesk.entity.Ticket;
import com.substring.helpdesk.service.EmailService;
import com.substring.helpdesk.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailTool {

    private final EmailService emailService;
    private final TicketService ticketService; // optional but useful to resolve tickets by email or id

    /**
     * Tool exposed to the AI to notify the support team about a new ticket.
     * Accepts either an email (reporter) and a short message/summary, or you can pass an existing ticket id/email and it will try to resolve the saved Ticket.
     */
    @Tool(description = "This tool helps to send email to support team regarding new ticket.")
    public void sendEmailToSupportTeam(
            @ToolParam(description = "Reporter email address (or ticket id as string if you want to look up the ticket).")
            String emailOrTicketId,
            @ToolParam(description = "Short description or message for the ticket.") String message) {

        // Try to resolve a saved Ticket by email first
        Ticket ticket = ticketService.getTicketByEmailId(emailOrTicketId);

        // If no ticket found by email, and the first arg looks like a numeric id, try to fetch by id
        if (ticket == null) {
            try {
                Long id = Long.valueOf(emailOrTicketId);
                ticket = ticketService.getTicket(id);
            } catch (NumberFormatException ex) {
                // not an id — ignore
            }
        }

        // If still null, create a lightweight Ticket object to pass to EmailService
        if (ticket == null) {
            ticket = Ticket.builder()
                    .email(emailOrTicketId)
                    .summary(message)
                    .description(message)
                    .build();
        }

        // Use EmailService to notify the support team
        emailService.sendSupportTeamNotification(ticket);
    }

    /**
     * Optional helper tool if you want the AI to trigger a confirmation email to the user.
     * Accepts a ticket id (string) or full serialized Ticket object depending on how AI/tools are wired.
     */
    @Tool(description = "Send ticket confirmation email to the ticket owner.")
    public void sendTicketConfirmationToUser(
            @ToolParam(description = "Ticket id or email of the ticket owner.") String ticketIdOrEmail) {

        Ticket ticket = ticketService.getTicketByEmailId(ticketIdOrEmail);
        if (ticket == null) {
            try {
                Long id = Long.valueOf(ticketIdOrEmail);
                ticket = ticketService.getTicket(id);
            } catch (NumberFormatException ex) {
                // ignore
            }
        }

        if (ticket != null) {
            emailService.sendTicketConfirmation(ticket);
        } else {
            // nothing to send; you may want to log or throw depending on your design
            System.out.println("EmailTool: could not resolve ticket for: " + ticketIdOrEmail);
        }
    }
}
