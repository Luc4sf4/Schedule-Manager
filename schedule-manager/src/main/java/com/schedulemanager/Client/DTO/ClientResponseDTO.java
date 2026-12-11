package com.schedulemanager.Client.DTO;

import java.time.LocalDateTime;

public record ClientResponseDTO(
    Long id,
    String name,
    String phone,
    String email,
    String note,
    Boolean active,
    LocalDateTime createdAt
) {

}
