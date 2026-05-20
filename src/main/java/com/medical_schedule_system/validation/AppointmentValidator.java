package com.medical_schedule_system.validation;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AppointmentValidator {

	public boolean isFutureDateTime(LocalDateTime scheduledAt) {
		return scheduledAt != null && scheduledAt.isAfter(LocalDateTime.now());
	}
}
