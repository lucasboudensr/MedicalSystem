package com.medical_schedule_system.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record AppointmentRequest(
		@NotNull Long patientId,
		@NotNull Long doctorId,
		@NotNull @Future LocalDateTime scheduledAt,
		@NotBlank @Size(max = 30) String room
) {
}
