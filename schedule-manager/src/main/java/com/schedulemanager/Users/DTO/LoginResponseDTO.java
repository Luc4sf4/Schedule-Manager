package com.schedulemanager.Users.DTO;

public record LoginResponseDTO(
    String accessToken,
    String tokenType,
    Long expiresInSeconds,
    UserResponseDTO user
) {

}
