package com.medical_schedule_system.dto.response;

public record DoctorResponse(
		Long id,
		String name,
		String crm,
		String email,
		SpecialtyResponse specialty
) {
}
