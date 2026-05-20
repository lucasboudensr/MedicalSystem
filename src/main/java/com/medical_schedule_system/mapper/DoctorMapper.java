package com.medical_schedule_system.mapper;

import com.medical_schedule_system.dto.response.DoctorResponse;
import com.medical_schedule_system.entity.Doctor;

public final class DoctorMapper {

	private DoctorMapper() {
	}

	public static DoctorResponse toResponse(Doctor doctor) {
		return new DoctorResponse(
				doctor.getId(),
				doctor.getName(),
				doctor.getCrm(),
				doctor.getEmail(),
				SpecialtyMapper.toResponse(doctor.getSpecialty())
		);
	}
}
