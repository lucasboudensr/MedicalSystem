package com.medical_schedule_system.repository;

import com.medical_schedule_system.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	Optional<Appointment> findByDoctorIdAndScheduledAt(Long doctorId, LocalDateTime scheduledAt);
}
