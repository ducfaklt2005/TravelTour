package com.traveltour.traveltour2.service;

import com.traveltour.traveltour2.config.RabbitMQConfig;
import com.traveltour.traveltour2.dto.email.request.BookingConfirmationEmailRequest;
import com.traveltour.traveltour2.dto.email.request.EmailRequest;
import com.traveltour.traveltour2.dto.email.request.PaymentReminderEmailRequest;
import com.traveltour.traveltour2.dto.email.response.EmailResponse;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final RabbitTemplate rabbitTemplate;
    private final AuditLogService auditLogService;
    private final JavaMailSender mailSender;

    @Value("${app.email.from}")
    private String fromEmail;

    @Value("${app.email.from-name}")
    private String fromName;

    /**
     * Send generic email directly using JavaMailSender
     */
    public EmailResponse sendEmail(EmailRequest emailRequest) {
        try {
            String messageId = UUID.randomUUID().toString();

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(emailRequest.getTo());
            helper.setSubject(emailRequest.getSubject());
            helper.setText(emailRequest.getBody(), "HTML".equalsIgnoreCase(emailRequest.getContentType()));

            mailSender.send(message);

            log.info("Email sent successfully to {} with messageId: {}", emailRequest.getTo(), messageId);

            auditLogService.log("EMAIL", messageId, "SENT", null, "SYSTEM",
                    "Email sent to: " + emailRequest.getTo());

            return EmailResponse.builder()
                    .success(true)
                    .message("Email sent successfully")
                    .messageId(messageId)
                    .queuedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage(), e);

            return EmailResponse.builder()
                    .success(false)
                    .message("Failed to send email: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Send booking confirmation email
     */
    public EmailResponse sendBookingConfirmation(BookingConfirmationEmailRequest request) {
        try {
            String messageId = UUID.randomUUID().toString();
            String subject = "Booking Confirmation - " + request.getTourName();
            String body = buildBookingConfirmationEmailBody(request);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(request.getCustomerEmail());
            helper.setSubject(subject);
            helper.setText(body, true);

            mailSender.send(message);

            log.info("Booking confirmation email sent for booking {} to {}",
                    request.getBookingId(), request.getCustomerEmail());

            auditLogService.log("BOOKING", request.getBookingId().toString(), "SEND_CONFIRMATION_EMAIL",
                    null, "SYSTEM", "Confirmation email sent to: " + request.getCustomerEmail());

            return EmailResponse.builder()
                    .success(true)
                    .message("Booking confirmation email sent")
                    .messageId(messageId)
                    .queuedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to send booking confirmation email: {}", e.getMessage(), e);

            return EmailResponse.builder()
                    .success(false)
                    .message("Failed to send booking confirmation: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Send payment reminder email
     */
    public EmailResponse sendPaymentReminder(PaymentReminderEmailRequest request) {
        try {
            String messageId = UUID.randomUUID().toString();
            String subject = "Payment Reminder - Complete Your Booking";
            String body = buildPaymentReminderEmailBody(request);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(request.getCustomerEmail());
            helper.setSubject(subject);
            helper.setText(body, true);

            mailSender.send(message);

            log.info("Payment reminder email sent for booking {} to {}",
                    request.getBookingId(), request.getCustomerEmail());

            auditLogService.log("BOOKING", request.getBookingId().toString(), "SEND_PAYMENT_REMINDER",
                    null, "SYSTEM", "Payment reminder sent to: " + request.getCustomerEmail());

            return EmailResponse.builder()
                    .success(true)
                    .message("Payment reminder email sent")
                    .messageId(messageId)
                    .queuedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to send payment reminder email: {}", e.getMessage(), e);

            return EmailResponse.builder()
                    .success(false)
                    .message("Failed to send payment reminder: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Send OTP email
     */
    public EmailResponse sendOtpEmail(String toEmail, String otpCode, String purpose) {
        try {
            String messageId = UUID.randomUUID().toString();
            String subject = "Your OTP Code - " + purpose;
            String body = buildOtpEmailBody(otpCode, purpose);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail, fromName);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body, true);

            mailSender.send(message);

            log.info("OTP email sent to {} for purpose: {}", toEmail, purpose);

            auditLogService.log("OTP", messageId, "SENT", null, "SYSTEM",
                    "OTP email sent to: " + toEmail + " for " + purpose);

            return EmailResponse.builder()
                    .success(true)
                    .message("OTP email sent successfully")
                    .messageId(messageId)
                    .queuedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to send OTP email: {}", e.getMessage(), e);

            return EmailResponse.builder()
                    .success(false)
                    .message("Failed to send OTP email: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Send email asynchronously via RabbitMQ (for microservice consumer)
     */
    public EmailResponse queueEmail(EmailRequest emailRequest) {
        try {
            String messageId = UUID.randomUUID().toString();

            Map<String, Object> messageData = new HashMap<>();
            messageData.put("messageId", messageId);
            messageData.put("emailRequest", emailRequest);
            messageData.put("queuedAt", LocalDateTime.now());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EMAIL_EXCHANGE,
                    RabbitMQConfig.EMAIL_ROUTING_KEY,
                    messageData
            );

            log.info("Email queued successfully to {} with messageId: {}", emailRequest.getTo(), messageId);

            auditLogService.log("EMAIL", messageId, "QUEUE", null, "SYSTEM",
                    "Email queued to: " + emailRequest.getTo());

            return EmailResponse.builder()
                    .success(true)
                    .message("Email queued successfully")
                    .messageId(messageId)
                    .queuedAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to queue email: {}", e.getMessage(), e);

            return EmailResponse.builder()
                    .success(false)
                    .message("Failed to queue email: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Build HTML email body for OTP
     */
    private String buildOtpEmailBody(String otpCode, String purpose) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><style>");
        html.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; background: #f4f4f4; }");
        html.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }");
        html.append(".header { background: #2196F3; color: white; padding: 30px; text-align: center; border-radius: 10px 10px 0 0; }");
        html.append(".content { background: white; padding: 30px; border-radius: 0 0 10px 10px; }");
        html.append(".otp-box { background: #f0f8ff; border: 2px dashed #2196F3; padding: 20px; margin: 20px 0; text-align: center; border-radius: 5px; }");
        html.append(".otp-code { font-size: 36px; font-weight: bold; color: #2196F3; letter-spacing: 5px; }");
        html.append(".warning { background: #fff3cd; border-left: 4px solid #ffc107; padding: 15px; margin: 20px 0; }");
        html.append(".footer { text-align: center; padding: 20px; color: #777; font-size: 12px; }");
        html.append("</style></head><body>");

        html.append("<div class='container'>");
        html.append("<div class='header'><h1>Your OTP Code</h1></div>");

        html.append("<div class='content'>");
        html.append("<p>Hello,</p>");
        html.append("<p>You requested an OTP code for <strong>").append(purpose).append("</strong>.</p>");

        html.append("<div class='otp-box'>");
        html.append("<p>Your OTP code is:</p>");
        html.append("<div class='otp-code'>").append(otpCode).append("</div>");
        html.append("<p style='margin-top: 10px; color: #666; font-size: 14px;'>This code will expire in 5 minutes</p>");
        html.append("</div>");

        html.append("<div class='warning'>");
        html.append("<strong>Security Notice:</strong>");
        html.append("<ul>");
        html.append("<li>Never share this OTP code with anyone</li>");
        html.append("<li>TravelTour staff will never ask for your OTP</li>");
        html.append("<li>If you didn't request this code, please ignore this email</li>");
        html.append("</ul>");
        html.append("</div>");

        html.append("<p>Thank you,<br/>TravelTour Team</p>");
        html.append("</div>");

        html.append("<div class='footer'>");
        html.append("<p>TravelTour - Your Journey Partner</p>");
        html.append("<p>This is an automated email. Please do not reply.</p>");
        html.append("</div>");

        html.append("</div></body></html>");

        return html.toString();
    }

    /**
     * Build HTML email body for booking confirmation
     */
    private String buildBookingConfirmationEmailBody(BookingConfirmationEmailRequest request) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><style>");
        html.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }");
        html.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }");
        html.append(".header { background: #4CAF50; color: white; padding: 20px; text-align: center; }");
        html.append(".content { background: #f9f9f9; padding: 20px; }");
        html.append(".booking-info { background: white; padding: 15px; margin: 10px 0; border-left: 4px solid #4CAF50; }");
        html.append(".passenger { border-bottom: 1px solid #ddd; padding: 10px 0; }");
        html.append(".total { font-size: 20px; font-weight: bold; color: #4CAF50; }");
        html.append(".footer { text-align: center; padding: 20px; color: #777; font-size: 12px; }");
        html.append("</style></head><body>");

        html.append("<div class='container'>");
        html.append("<div class='header'><h1>Booking Confirmed!</h1></div>");

        html.append("<div class='content'>");
        html.append("<p>Dear ").append(request.getCustomerName()).append(",</p>");
        html.append("<p>Your booking has been confirmed. Here are the details:</p>");

        html.append("<div class='booking-info'>");
        html.append("<h3>").append(request.getTourName()).append("</h3>");
        html.append("<p><strong>Booking ID:</strong> ").append(request.getBookingId()).append("</p>");
        html.append("<p><strong>Start Date:</strong> ").append(request.getTourStartDate()).append("</p>");
        html.append("<p><strong>End Date:</strong> ").append(request.getTourEndDate()).append("</p>");
        html.append("<p><strong>Number of People:</strong> ").append(request.getNumberOfPeople()).append("</p>");
        html.append("</div>");

        if (request.getPassengers() != null && !request.getPassengers().isEmpty()) {
            html.append("<h3>Passengers:</h3>");
            for (BookingConfirmationEmailRequest.PassengerInfo passenger : request.getPassengers()) {
                html.append("<div class='passenger'>");
                html.append("<strong>").append(passenger.getName()).append("</strong> - ");
                html.append("Seat: ").append(passenger.getSeatNumber()).append(", ");
                html.append("Age: ").append(passenger.getAge()).append(", ");
                html.append("Gender: ").append(passenger.getGender());
                html.append("</div>");
            }
        }

        html.append("<div class='booking-info'>");
        html.append("<p><strong>Total Amount:</strong> $").append(request.getTotalAmount()).append("</p>");
        if (request.getDiscountAmount() != null && request.getDiscountAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            html.append("<p><strong>Discount:</strong> -$").append(request.getDiscountAmount()).append("</p>");
        }
        html.append("<p class='total'>Final Amount: $").append(request.getFinalAmount()).append("</p>");
        html.append("<p><strong>Payment Status:</strong> ").append(request.getPaymentStatus()).append("</p>");
        html.append("</div>");

        if (request.getQrCodeUrl() != null) {
            html.append("<div style='text-align: center; margin: 20px 0;'>");
            html.append("<p><strong>Your Ticket QR Code:</strong></p>");
            html.append("<img src='").append(request.getQrCodeUrl()).append("' alt='QR Code' style='max-width: 200px;'/>");
            html.append("</div>");
        }

        html.append("<p>Thank you for booking with us!</p>");
        html.append("</div>");

        html.append("<div class='footer'>");
        html.append("<p>TravelTour - Your Journey Partner</p>");
        html.append("<p>This is an automated email. Please do not reply.</p>");
        html.append("</div>");

        html.append("</div></body></html>");

        return html.toString();
    }

    /**
     * Build HTML email body for payment reminder
     */
    private String buildPaymentReminderEmailBody(PaymentReminderEmailRequest request) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><style>");
        html.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }");
        html.append(".container { max-width: 600px; margin: 0 auto; padding: 20px; }");
        html.append(".header { background: #FF9800; color: white; padding: 20px; text-align: center; }");
        html.append(".content { background: #f9f9f9; padding: 20px; }");
        html.append(".warning { background: #fff3cd; border-left: 4px solid #FF9800; padding: 15px; margin: 10px 0; }");
        html.append(".footer { text-align: center; padding: 20px; color: #777; font-size: 12px; }");
        html.append("</style></head><body>");

        html.append("<div class='container'>");
        html.append("<div class='header'><h1>Payment Reminder</h1></div>");

        html.append("<div class='content'>");
        html.append("<p>Dear ").append(request.getCustomerName()).append(",</p>");
        html.append("<p>You have a pending booking that requires payment.</p>");

        html.append("<div class='warning'>");
        html.append("<h3>").append(request.getTourName()).append("</h3>");
        html.append("<p><strong>Booking ID:</strong> ").append(request.getBookingId()).append("</p>");
        html.append("<p><strong>Amount Due:</strong> $").append(request.getFinalAmount()).append("</p>");
        html.append("<p><strong>Time Remaining:</strong> ").append(request.getMinutesRemaining()).append(" minutes</p>");
        html.append("<p><strong>Expires At:</strong> ").append(request.getExpiresAt()).append("</p>");
        html.append("</div>");

        html.append("<p><strong>Important:</strong> Your reservation will be automatically cancelled if payment is not completed before the expiry time.</p>");
        html.append("<p>Please complete your payment as soon as possible to confirm your booking.</p>");
        html.append("</div>");

        html.append("<div class='footer'>");
        html.append("<p>TravelTour - Your Journey Partner</p>");
        html.append("<p>This is an automated email. Please do not reply.</p>");
        html.append("</div>");

        html.append("</div></body></html>");

        return html.toString();
    }
}
