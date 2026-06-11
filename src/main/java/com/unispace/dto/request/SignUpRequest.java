package com.unispace.dto.request;

import jakarta.validation.constraints.*;

public record SignUpRequest(
        @NotBlank @Size(max = 100) String email,
        @NotBlank @Size(min = 4, max = 100) String password,
        @NotBlank @Size(max = 50) String name,
        @Size(max = 100) String organization
) {}
