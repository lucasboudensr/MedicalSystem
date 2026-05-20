package com.medical_schedule_system.dto.response;

public record PatientResponse(
		Long id,
		String name,
		String cpf,
		String email,
		String phone
) {
}
