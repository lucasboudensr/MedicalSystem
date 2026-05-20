package com.medical_schedule_system.mapper;

import com.medical_schedule_system.dto.response.SpecialtyResponse;
import com.medical_schedule_system.entity.Specialty;

public final class SpecialtyMapper {

	private SpecialtyMapper() {
	}

	public static SpecialtyResponse toResponse(Specialty specialty) {
		return new SpecialtyResponse(specialty.getId(), specialty.getName());
	}
}
