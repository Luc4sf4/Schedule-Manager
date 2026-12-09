package com.schedulemanager.Company.DTO;

import java.time.LocalDateTime;

public record CompanyResponseDTO(
    Long id,
    String note,
    Boolean active,
    LocalDateTime createdAt
) {

}
