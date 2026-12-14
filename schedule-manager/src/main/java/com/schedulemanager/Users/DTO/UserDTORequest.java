package com.schedulemanager.Users.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserDTORequest(
    @NotBlank @Email String email,
    @NotBlank String password,
    String companyNote
) {

}
