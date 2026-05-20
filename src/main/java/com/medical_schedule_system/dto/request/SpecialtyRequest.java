package com.medical_schedule_system.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpecialtyRequest(
		@NotBlank @Size(max = 80) String name
) {
}
