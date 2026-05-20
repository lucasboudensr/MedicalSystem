package com.medical_schedule_system.dto.response;

import com.medical_schedule_system.enums.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponse(
		Long id,
		PatientResponse patient,
		DoctorResponse doctor,
		LocalDateTime scheduledAt,
		String room,
		AppointmentStatus status,
		Integer statusCode
) {
}
