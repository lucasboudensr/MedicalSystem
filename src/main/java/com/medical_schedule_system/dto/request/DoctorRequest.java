package com.medical_schedule_system.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DoctorRequest(
		@NotBlank @Size(max = 120) String name,
		@NotBlank @Size(max = 20) String crm,
		@Email @Size(max = 160) String email,
		@NotNull Long specialtyId
) {
}
