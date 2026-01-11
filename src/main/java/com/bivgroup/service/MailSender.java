package com.bivgroup.service;

import com.bivgroup.model.Feedback;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MailSender {

    private final JavaMailSender javaMailSender;

    public void send(Feedback feedback, String recipientEmail) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setTo(recipientEmail);
            helper.setSubject("URGENT Feedback from: " + feedback.getUserEmail());

            String emailContent = "<h1>New Feedback</h1>" +
                    "<p><strong>From:</strong> " + feedback.getUserEmail() + "</p>" +
                    "<p><strong>Message:</strong> " + feedback.getMessage() + "</p>" +
                    "<p><strong>Rating:</strong> " + (feedback.getRating() != null ? feedback.getRating() : "N/A") + "</p>" +
                    "<p><strong>Urgent:</strong> " + feedback.getUrgent() + "</p>";

            helper.setText(emailContent, true);
            javaMailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send email for admin: {}", e.getMessage());
        }
    }

    public void sendThanksMail(String userEmail) {
        try {
            MimeMessage thankYouMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper thankYouHelper = new MimeMessageHelper(thankYouMessage, true);
            thankYouHelper.setTo(userEmail);
            thankYouHelper.setSubject("Thank you for your feedback!");
            thankYouHelper.setText("We appreciate your 5-star rating!", true);
            javaMailSender.send(thankYouMessage);
        } catch (Exception e) {
            log.error("Failed to send thanks email: {}", e.getMessage());
        }
    }
}
