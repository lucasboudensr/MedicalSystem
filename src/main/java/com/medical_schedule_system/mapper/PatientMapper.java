package com.medical_schedule_system.mapper;

import com.medical_schedule_system.dto.response.PatientResponse;
import com.medical_schedule_system.entity.Patient;

public final class PatientMapper {

	private PatientMapper() {
	}

	public static PatientResponse toResponse(Patient patient) {
		return new PatientResponse(
				patient.getId(),
				patient.getName(),
				patient.getCpf(),
				patient.getEmail(),
				patient.getPhone()
		);
	}
}
