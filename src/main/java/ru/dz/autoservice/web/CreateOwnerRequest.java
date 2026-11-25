package ru.dz.autoservice.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOwnerRequest(
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank @Size(max = 32) String phone,
        @Email @Size(max = 150) String email
) {
}
