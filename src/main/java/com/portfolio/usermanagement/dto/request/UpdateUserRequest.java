package com.portfolio.usermanagement.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {

    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    private String userFirstname;

    @Size(min = 1, max = 100, message = "Surname must be between 1 and 100 characters")
    private String userSurname;

    @Pattern(regexp = "^\\+?[0-9]{7,15}$", message = "Phone number must be valid (7–15 digits, optional leading +)")
    private String userPhone;
}
