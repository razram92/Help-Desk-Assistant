package com.substring.helpdesk.service;

import com.substring.helpdesk.entity.Ticket;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {


    private final JavaMailSender mailSender;

    @Value("${support.email:support@helpdesk.com}")
    private String supportEmail;

    public void sendTicketConfirmation(Ticket ticket) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(ticket.getEmail());
            message.setSubject("Ticket Confirmation - ID: " + ticket.getId());
            message.setText("Your support ticket has been created successfully.\n\n" +
                    "Ticket ID: " + ticket.getId() + "\n" +
                    "Category: " + ticket.getCategory() + "\n" +
                    "Priority: " + ticket.getPriority() + "\n" +
                    "Status: " + ticket.getStatus());
            mailSender.send(message);
            System.out.println("Ticket confirmation email sent to: " + ticket.getEmail());
        } catch (Exception e) {
            System.out.println("Failed to send ticket confirmation email: " + e.getMessage());
        }
    }

    public void sendSupportTeamNotification(Ticket ticket) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(supportEmail); // Configure this from properties
            message.setSubject("New Support Ticket - ID: " + ticket.getId());
            message.setText("New ticket received from: " + ticket.getEmail() + "\n\n" +
                    "Summary: " + ticket.getSummary() + "\n" +
                    "Category: " + ticket.getCategory() + "\n" +
                    "Priority: " + ticket.getPriority());
            mailSender.send(message);
            System.out.println("Support notification  sent to : " + supportEmail );
        } catch (Exception e) {
            System.out.println("Failed to send support team notification: " + e.getMessage());
        }
    }


}
