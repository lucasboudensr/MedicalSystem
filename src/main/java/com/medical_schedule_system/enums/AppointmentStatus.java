package com.medical_schedule_system.enums;

public enum AppointmentStatus {
	SCHEDULED(1),
	CANCELED(2),
	COMPLETED(3);

	private final int code;

	AppointmentStatus(int code) {
		this.code = code;
	}

	public int getCode() {
		return code;
	}
}
