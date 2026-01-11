package com.bivgroup.service;

import com.bivgroup.dto.FeedbackDto;
import com.bivgroup.mapper.FeedbackMapper;
import com.bivgroup.model.*;
import com.bivgroup.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final MailSender mailSender;
    private final FeedbackValidator feedbackValidator;
    private final FeedbackMapper feedbackMapper;
    private final String adminEmail;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            MailSender mailSender,
            FeedbackValidator feedbackValidator,
            FeedbackMapper feedbackMapper,
            @Value("${admin.email:admin@company.com}") String adminEmail
    ) {
        this.feedbackRepository = feedbackRepository;
        this.mailSender = mailSender;
        this.feedbackValidator = feedbackValidator;
        this.feedbackMapper = feedbackMapper;
        this.adminEmail = adminEmail;
    }

    public String processFeedback(FeedbackDto feedbackDto) {

        feedbackValidator.validate(feedbackDto);
        var feedback = feedbackMapper.toFeedback(feedbackDto);

        var savedFeedback = feedbackRepository.save(feedback);

        // Отправка email
        if (savedFeedback.getUrgent() || savedFeedback.getRating() < 3 && savedFeedback.getRating() >= 0) {
            mailSender.send(savedFeedback, adminEmail);
        }

        // Дополнительная бизнес-логика
        if (savedFeedback.getRating() == 5) {
            // Отправка благодарственного письма
            mailSender.sendThanksMail(savedFeedback.getUserEmail());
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
