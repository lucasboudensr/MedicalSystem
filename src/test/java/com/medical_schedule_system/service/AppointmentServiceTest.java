package com.medical_schedule_system.service;

import com.medical_schedule_system.dto.request.AppointmentRequest;
import com.medical_schedule_system.dto.response.AppointmentResponse;
import com.medical_schedule_system.entity.Appointment;
import com.medical_schedule_system.entity.Doctor;
import com.medical_schedule_system.entity.Patient;
import com.medical_schedule_system.entity.Specialty;
import com.medical_schedule_system.enums.AppointmentStatus;
import com.medical_schedule_system.exception.BusinessException;
import com.medical_schedule_system.repository.AppointmentRepository;
import com.medical_schedule_system.repository.DoctorRepository;
import com.medical_schedule_system.repository.PatientRepository;
import com.medical_schedule_system.validation.AppointmentValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

	@Mock
	private AppointmentRepository appointmentRepository;

	@Mock
	private PatientRepository patientRepository;

	@Mock
	private DoctorRepository doctorRepository;

	private final AppointmentValidator appointmentValidator = new AppointmentValidator();

	private AppointmentService appointmentService;

	@BeforeEach
	void setUp() {
		appointmentService = new AppointmentService(
				appointmentRepository,
				patientRepository,
				doctorRepository,
				appointmentValidator,
				24
		);
	}

	@Test
	void createShouldScheduleAppointment() {
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(2);
		AppointmentRequest request = new AppointmentRequest(1L, 2L, scheduledAt, "101");
		Patient patient = patient();
		Doctor doctor = doctor();

		when(appointmentRepository.findByDoctorIdAndScheduledAt(2L, scheduledAt)).thenReturn(Optional.empty());
		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
		when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
		when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> {
			Appointment appointment = invocation.getArgument(0);
			appointment.setId(10L);
			return appointment;
		});

		AppointmentResponse response = appointmentService.create(request);

		assertEquals(10L, response.id());
		assertEquals(patient.getId(), response.patient().id());
		assertEquals(doctor.getId(), response.doctor().id());
		assertEquals(AppointmentStatus.SCHEDULED, response.status());
		assertEquals(AppointmentStatus.SCHEDULED.getCode(), response.statusCode());
	}

	@Test
	void createShouldRejectDoctorScheduleConflict() {
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(2);
		AppointmentRequest request = new AppointmentRequest(1L, 2L, scheduledAt, "101");

		when(appointmentRepository.findByDoctorIdAndScheduledAt(2L, scheduledAt))
				.thenReturn(Optional.of(appointment(20L, scheduledAt, AppointmentStatus.SCHEDULED)));

		assertThrows(BusinessException.class, () -> appointmentService.create(request));
		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	@Test
	void cancelShouldRejectAppointmentTooCloseToScheduledTime() {
		LocalDateTime scheduledAt = LocalDateTime.now().plusHours(2);
		Appointment appointment = appointment(10L, scheduledAt, AppointmentStatus.SCHEDULED);

		when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

		assertThrows(BusinessException.class, () -> appointmentService.cancel(10L));
		verify(appointmentRepository, never()).save(any(Appointment.class));
	}

	@Test
	void updateShouldAllowSameAppointmentAtSameDoctorAndTime() {
		LocalDateTime scheduledAt = LocalDateTime.now().plusDays(3);
		AppointmentRequest request = new AppointmentRequest(1L, 2L, scheduledAt, "202");
		Appointment existing = appointment(10L, scheduledAt, AppointmentStatus.SCHEDULED);
		Patient patient = patient();
		Doctor doctor = doctor();

		when(appointmentRepository.findById(10L)).thenReturn(Optional.of(existing));
		when(appointmentRepository.findByDoctorIdAndScheduledAt(2L, scheduledAt)).thenReturn(Optional.of(existing));
		when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
		when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor));
		when(appointmentRepository.save(existing)).thenReturn(existing);

		AppointmentResponse response = appointmentService.update(10L, request);

		assertEquals(10L, response.id());
		assertEquals("202", response.room());
		assertEquals(AppointmentStatus.SCHEDULED, response.status());
	}

	private Appointment appointment(Long id, LocalDateTime scheduledAt, AppointmentStatus status) {
		Appointment appointment = new Appointment();
		appointment.setId(id);
		appointment.setPatient(patient());
		appointment.setDoctor(doctor());
		appointment.setScheduledAt(scheduledAt);
		appointment.setRoom("101");
		appointment.setStatus(status);
		return appointment;
	}

	private Patient patient() {
		Patient patient = new Patient();
		patient.setId(1L);
		patient.setName("Maria Silva");
		patient.setCpf("12345678901");
		patient.setEmail("maria@example.com");
		patient.setPhone("11999999999");
		return patient;
	}

	private Doctor doctor() {
		Specialty specialty = new Specialty();
		specialty.setId(3L);
		specialty.setName("Cardiologia");

		Doctor doctor = new Doctor();
		doctor.setId(2L);
		doctor.setName("Dr. Joao");
		doctor.setCrm("CRM123");
		doctor.setEmail("joao@example.com");
		doctor.setSpecialty(specialty);
		return doctor;
	}
}
