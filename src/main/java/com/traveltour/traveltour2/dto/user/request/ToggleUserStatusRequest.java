package com.traveltour.traveltour2.dto.user.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ToggleUserStatusRequest {

    @NotNull(message = "Enabled status is required")
    private Boolean enabled;
}
