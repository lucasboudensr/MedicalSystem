package com.medical_schedule_system.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PatientRequest(
		@NotBlank @Size(max = 120) String name,
		@NotBlank @Size(max = 14) String cpf,
		@Email @Size(max = 160) String email,
		@NotBlank @Size(max = 20) String phone
) {
}
