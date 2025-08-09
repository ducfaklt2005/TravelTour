package com.traveltour.traveltour2.dto.booking.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PassengerInfo {

    @NotNull(message = "Detail ID is required")
    private Long detailId;

    @NotBlank(message = "Participant name is required")
    @Size(max = 100, message = "Name too long")
    private String participantName;

    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email too long")
    private String participantEmail;

    @Pattern(regexp = "^[0-9]{10,11}$", message = "Invalid phone number")
    private String participantPhone;

    @NotNull(message = "Age is required")
    @Min(value = 1, message = "Age must be at least 1")
    @Max(value = 150, message = "Age must be less than 150")
    private Integer age;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Invalid gender")
    private String gender;

    private String specialRequest;
}
