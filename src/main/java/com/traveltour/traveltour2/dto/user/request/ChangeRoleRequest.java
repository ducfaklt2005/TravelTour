package com.traveltour.traveltour2.dto.user.request;

import com.traveltour.traveltour2.entity.User;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeRoleRequest {

    @NotNull(message = "Role is required")
    private User.Role role;
}