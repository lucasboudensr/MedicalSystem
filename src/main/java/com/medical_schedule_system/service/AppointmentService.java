package com.medical_schedule_system.service;

import com.medical_schedule_system.dto.request.AppointmentRequest;
import com.medical_schedule_system.dto.response.AppointmentResponse;
import com.medical_schedule_system.entity.Appointment;
import com.medical_schedule_system.entity.Doctor;
import com.medical_schedule_system.entity.Patient;
import com.medical_schedule_system.enums.AppointmentStatus;
import com.medical_schedule_system.exception.BusinessException;
import com.medical_schedule_system.exception.ResourceNotFoundException;
import com.medical_schedule_system.mapper.AppointmentMapper;
import com.medical_schedule_system.repository.AppointmentRepository;
import com.medical_schedule_system.repository.DoctorRepository;
import com.medical_schedule_system.repository.PatientRepository;
import com.medical_schedule_system.validation.AppointmentValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

	private final AppointmentRepository appointmentRepository;
	private final PatientRepository patientRepository;
	private final DoctorRepository doctorRepository;
	private final AppointmentValidator appointmentValidator;
	private final int cancellationMinHours;

	public AppointmentService(
			AppointmentRepository appointmentRepository,
			PatientRepository patientRepository,
			DoctorRepository doctorRepository,
			AppointmentValidator appointmentValidator,
			@Value("${app.scheduling.cancellation-min-hours:24}") int cancellationMinHours
	) {
		this.appointmentRepository = appointmentRepository;
		this.patientRepository = patientRepository;
		this.doctorRepository = doctorRepository;
		this.appointmentValidator = appointmentValidator;
		this.cancellationMinHours = cancellationMinHours;
	}

	@Transactional
	public AppointmentResponse create(AppointmentRequest request) {
		validateScheduling(request, null);

		Patient patient = patientRepository.findById(request.patientId())
				.orElseThrow(() -> new ResourceNotFoundException("Paciente nao encontrado."));
		Doctor doctor = doctorRepository.findById(request.doctorId())
				.orElseThrow(() -> new ResourceNotFoundException("Medico nao encontrado."));

		Appointment appointment = new Appointment();
		appointment.setPatient(patient);
		appointment.setDoctor(doctor);
		appointment.setScheduledAt(request.scheduledAt());
		appointment.setRoom(request.room());
		appointment.setStatus(AppointmentStatus.SCHEDULED);

		return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
	}

	@Transactional(readOnly = true)
	public List<AppointmentResponse> findAll() {
		return appointmentRepository.findAll()
				.stream()
				.map(AppointmentMapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public AppointmentResponse findById(Long id) {
		return AppointmentMapper.toResponse(getById(id));
	}

	@Transactional
	public AppointmentResponse update(Long id, AppointmentRequest request) {
		Appointment appointment = getById(id);

		if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
			throw new BusinessException("Somente consultas agendadas podem ser alteradas.");
		}

		validateScheduling(request, id);

		Patient patient = patientRepository.findById(request.patientId())
				.orElseThrow(() -> new ResourceNotFoundException("Paciente nao encontrado."));
		Doctor doctor = doctorRepository.findById(request.doctorId())
				.orElseThrow(() -> new ResourceNotFoundException("Medico nao encontrado."));

		appointment.setPatient(patient);
		appointment.setDoctor(doctor);
		appointment.setScheduledAt(request.scheduledAt());
		appointment.setRoom(request.room());

		return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
	}

	@Transactional
	public AppointmentResponse cancel(Long id) {
		Appointment appointment = getById(id);

		if (appointment.getStatus() == AppointmentStatus.CANCELED) {
			throw new BusinessException("Consulta ja esta cancelada.");
		}

		if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
			throw new BusinessException("Consulta concluida nao pode ser cancelada.");
		}

		LocalDateTime cancellationLimit = LocalDateTime.now().plusHours(cancellationMinHours);
		if (appointment.getScheduledAt().isBefore(cancellationLimit)) {
			throw new BusinessException("Consulta so pode ser cancelada com pelo menos "
					+ cancellationMinHours + " horas de antecedencia.");
		}

		appointment.setStatus(AppointmentStatus.CANCELED);
		return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
	}

	@Transactional
	public AppointmentResponse complete(Long id) {
		Appointment appointment = getById(id);

		if (appointment.getStatus() == AppointmentStatus.CANCELED) {
			throw new BusinessException("Consulta cancelada nao pode ser concluida.");
		}

		if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
			throw new BusinessException("Consulta ja esta concluida.");
		}

		if (appointment.getScheduledAt().isAfter(LocalDateTime.now())) {
			throw new BusinessException("Consulta futura nao pode ser concluida.");
		}

		appointment.setStatus(AppointmentStatus.COMPLETED);
		return AppointmentMapper.toResponse(appointmentRepository.save(appointment));
	}

	private Appointment getById(Long id) {
		return appointmentRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Consulta nao encontrada."));
	}

	private void validateScheduling(AppointmentRequest request, Long currentAppointmentId) {
		if (!appointmentValidator.isFutureDateTime(request.scheduledAt())) {
			throw new BusinessException("Data e horario da consulta devem estar no futuro.");
		}

		boolean doctorAlreadyScheduled = appointmentRepository
				.findByDoctorIdAndScheduledAt(request.doctorId(), request.scheduledAt())
				.filter(appointment -> currentAppointmentId == null || !appointment.getId().equals(currentAppointmentId))
				.isPresent();

		if (doctorAlreadyScheduled) {
			throw new BusinessException("Medico ja possui consulta neste horario.");
		}
	}
}
