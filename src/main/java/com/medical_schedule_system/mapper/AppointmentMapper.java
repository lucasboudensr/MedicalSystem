package com.medical_schedule_system.mapper;

import com.medical_schedule_system.dto.response.AppointmentResponse;
import com.medical_schedule_system.entity.Appointment;

public final class AppointmentMapper {

	private AppointmentMapper() {
	}

	public static AppointmentResponse toResponse(Appointment appointment) {
		return new AppointmentResponse(
				appointment.getId(),
				PatientMapper.toResponse(appointment.getPatient()),
				DoctorMapper.toResponse(appointment.getDoctor()),
				appointment.getScheduledAt(),
				appointment.getRoom(),
				appointment.getStatus(),
				appointment.getStatusCode()
		);
	}
}
