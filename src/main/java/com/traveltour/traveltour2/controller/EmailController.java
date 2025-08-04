package com.traveltour.traveltour2.controller;

import com.traveltour.traveltour2.dto.email.request.BookingConfirmationEmailRequest;
import com.traveltour.traveltour2.dto.email.request.EmailRequest;
import com.traveltour.traveltour2.dto.email.request.PaymentReminderEmailRequest;
import com.traveltour.traveltour2.dto.email.response.EmailResponse;
import com.traveltour.traveltour2.dto.response.ApiResponse;
import com.traveltour.traveltour2.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
@Tag(name = "Email", description = "Email management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class EmailController {

    private final EmailService emailService;

    /**
     * Send generic email (Admin/Employee only)
     */
    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Send generic email", description = "Queue a generic email to RabbitMQ for processing")
    public ResponseEntity<ApiResponse<EmailResponse>> sendEmail(@Valid @RequestBody EmailRequest request) {
        EmailResponse response = emailService.sendEmail(request);

        return ResponseEntity.ok(ApiResponse.<EmailResponse>builder()
                .success(response.isSuccess())
                .message(response.getMessage())
                .data(response)
                .build());
    }

    /**
     * Send booking confirmation email (Internal use - called by BookingService)
     */
    @PostMapping("/booking-confirmation")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE', 'USER')")
    @Operation(summary = "Send booking confirmation email",
               description = "Queue booking confirmation email to RabbitMQ")
    public ResponseEntity<ApiResponse<EmailResponse>> sendBookingConfirmation(
            @Valid @RequestBody BookingConfirmationEmailRequest request) {
        EmailResponse response = emailService.sendBookingConfirmation(request);

        return ResponseEntity.ok(ApiResponse.<EmailResponse>builder()
                .success(response.isSuccess())
                .message(response.getMessage())
                .data(response)
                .build());
    }

    /**
     * Send payment reminder email (System/Admin use)
     */
    @PostMapping("/payment-reminder")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Send payment reminder email",
               description = "Queue payment reminder email to RabbitMQ")
    public ResponseEntity<ApiResponse<EmailResponse>> sendPaymentReminder(
            @Valid @RequestBody PaymentReminderEmailRequest request) {
        EmailResponse response = emailService.sendPaymentReminder(request);

        return ResponseEntity.ok(ApiResponse.<EmailResponse>builder()
                .success(response.isSuccess())
                .message(response.getMessage())
                .data(response)
                .build());
    }

    /**
     * Health check for email service
     */
    @GetMapping("/health")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Email service health check", description = "Check if email service is running")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Email service is running")
                .data("OK")
                .build());
    }
}
