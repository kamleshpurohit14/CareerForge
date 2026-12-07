package com.careerforge.backend.service;

import com.careerforge.backend.entity.Feedback;
import com.careerforge.backend.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class FeedbackService {

    private static final Logger logger =
            LoggerFactory.getLogger(FeedbackService.class);

    private final FeedbackRepository feedbackRepository;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String senderEmail;

    @Value("${app.feedback.recipient:}")
    private String recipientEmail;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            JavaMailSender mailSender) {
        this.feedbackRepository = feedbackRepository;
        this.mailSender = mailSender;
    }

    public Feedback submitFeedback(Feedback feedback) {

        // Save feedback first. Email failure must not lose the submission.
        Feedback savedFeedback = feedbackRepository.save(feedback);

        if (senderEmail == null || senderEmail.isBlank()
                || recipientEmail == null || recipientEmail.isBlank()) {
            logger.warn("Feedback saved, but email notification is not configured.");
            return savedFeedback;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderEmail);
            message.setTo(recipientEmail);
            message.setSubject("New CareerForge Feedback: "
                    + savedFeedback.getFeedbackType());

            message.setText(
                    "A visitor submitted new feedback on CareerForge.\n\n"
                    + "Name: " + savedFeedback.getName() + "\n"
                    + "Email: " + savedFeedback.getEmail() + "\n"
                    + "Type: " + savedFeedback.getFeedbackType() + "\n\n"
                    + "Message:\n" + savedFeedback.getMessage() + "\n\n"
                    + "Feedback ID: " + savedFeedback.getId()
            );

            mailSender.send(message);
            logger.info("Feedback notification email sent successfully. Feedback ID: {}",
                    savedFeedback.getId());

        } catch (MailException exception) {
            logger.error("Feedback was saved, but email notification failed. Feedback ID: {}",
                    savedFeedback.getId(), exception);
        }

        return savedFeedback;
    }
}