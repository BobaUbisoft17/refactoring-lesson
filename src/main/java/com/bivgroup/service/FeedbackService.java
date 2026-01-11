package com.bivgroup.service;

import com.bivgroup.dto.FeedbackDto;
import com.bivgroup.model.*;
import com.bivgroup.repository.FeedbackRepository;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private JavaMailSender mailSender;

//    @Value("${admin.email:admin@company.com}")
    private String adminEmail = "admin@company.com";

    public String processFeedback(FeedbackDto feedbackDto) {

        if (feedbackDto.getUserEmail() == null || feedbackDto.getUserEmail().isEmpty()) {
            return "ERROR: Email is required";
        }

        if (!feedbackDto.getUserEmail().contains("@")) {
            return "ERROR: Invalid email format";
        }

        if (feedbackDto.getMessage() == null || feedbackDto.getMessage().trim().isEmpty()) {
            return "ERROR: Message is required";
        }

        if (feedbackDto.getMessage().length() > 1000) {
            return "ERROR: Message too long";
        }

        Feedback feedback = new Feedback();
        feedback.setUserEmail(feedbackDto.getUserEmail());
        feedback.setMessage(feedbackDto.getMessage());
        feedback.setCategory(feedbackDto.getCategory() != null ? feedbackDto.getCategory() : "general");
        feedback.setRating(feedbackDto.getRating());
        feedback.setUrgent(feedbackDto.getUrgent() != null ? feedbackDto.getUrgent() : false);
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setStatus("NEW");


        Feedback savedFeedback = feedbackRepository.save(feedback);

        // Отправка email
        if (savedFeedback.getUrgent() || savedFeedback.getRating() != null && savedFeedback.getRating() < 3) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true);
                helper.setTo(adminEmail);
                helper.setSubject("URGENT Feedback from: " + savedFeedback.getUserEmail());

                String emailContent = "<h1>New Feedback</h1>" +
                        "<p><strong>From:</strong> " + savedFeedback.getUserEmail() + "</p>" +
                        "<p><strong>Message:</strong> " + savedFeedback.getMessage() + "</p>" +
                        "<p><strong>Rating:</strong> " + (savedFeedback.getRating() != null ? savedFeedback.getRating() : "N/A") + "</p>" +
                        "<p><strong>Urgent:</strong> " + savedFeedback.getUrgent() + "</p>";

                helper.setText(emailContent, true);
                mailSender.send(message);
            } catch (Exception e) {
                System.out.println("Failed to send email: " + e.getMessage());
            }
        }

        // Дополнительная бизнес-логика
        if (savedFeedback.getRating() != null && savedFeedback.getRating() == 5) {
            // Отправка благодарственного письма
            try {
                MimeMessage thankYouMessage = mailSender.createMimeMessage();
                MimeMessageHelper thankYouHelper = new MimeMessageHelper(thankYouMessage, true);
                thankYouHelper.setTo(savedFeedback.getUserEmail());
                thankYouHelper.setSubject("Thank you for your feedback!");
                thankYouHelper.setText("We appreciate your 5-star rating!", true);
                mailSender.send(thankYouMessage);
            } catch (Exception e) {
                System.out.println("Failed to send thank you email: " + e.getMessage());
            }
        }

        return "SUCCESS: Feedback saved with ID: " + savedFeedback.getId();
    }

    public List<FeedbackDto> getAllFeedbacks() {
        List<Feedback> feedbacks = feedbackRepository.findAll();
        List<FeedbackDto> result = new ArrayList<>();

        for (Feedback feedback : feedbacks) {
            FeedbackDto dto = new FeedbackDto();
            dto.setUserEmail(feedback.getUserEmail());
            dto.setMessage(feedback.getMessage());
            dto.setCategory(feedback.getCategory());
            dto.setRating(feedback.getRating());
            dto.setUrgent(feedback.getUrgent());
            result.add(dto);
        }

        return result;
    }

    public FeedbackDto getFeedbackById(Long id) {
        Optional<Feedback> feedbackOpt = feedbackRepository.findById(id);
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            FeedbackDto dto = new FeedbackDto();
            dto.setUserEmail(feedback.getUserEmail());
            dto.setMessage(feedback.getMessage());
            dto.setCategory(feedback.getCategory());
            dto.setRating(feedback.getRating());
            dto.setUrgent(feedback.getUrgent());
            return dto;
        }
        return null;
    }

    public String updateFeedbackStatus(Long id, String status) {
        Optional<Feedback> feedbackOpt = feedbackRepository.findById(id);
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            feedback.setStatus(status);
            feedbackRepository.save(feedback);
            return "Status updated to: " + status;
        }
        return "Feedback not found";
    }
}
