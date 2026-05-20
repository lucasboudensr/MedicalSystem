package com.medical_schedule_system.service;

import com.medical_schedule_system.dto.request.DoctorRequest;
import com.medical_schedule_system.dto.response.DoctorResponse;
import com.medical_schedule_system.entity.Doctor;
import com.medical_schedule_system.entity.Specialty;
import com.medical_schedule_system.exception.BusinessException;
import com.medical_schedule_system.exception.ResourceNotFoundException;
import com.medical_schedule_system.mapper.DoctorMapper;
import com.medical_schedule_system.repository.DoctorRepository;
import com.medical_schedule_system.repository.SpecialtyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DoctorService {

	private final DoctorRepository doctorRepository;
	private final SpecialtyRepository specialtyRepository;

	public DoctorService(DoctorRepository doctorRepository, SpecialtyRepository specialtyRepository) {
		this.doctorRepository = doctorRepository;
		this.specialtyRepository = specialtyRepository;
	}

	@Transactional
	public DoctorResponse create(DoctorRequest request) {
		validateUniqueFields(request, null);

		Doctor doctor = new Doctor();
		applyRequest(doctor, request);

		return DoctorMapper.toResponse(doctorRepository.save(doctor));
	}

	@Transactional(readOnly = true)
	public List<DoctorResponse> findAll() {
		return doctorRepository.findAll()
				.stream()
				.map(DoctorMapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public DoctorResponse findById(Long id) {
		return DoctorMapper.toResponse(getById(id));
	}

	@Transactional
	public DoctorResponse update(Long id, DoctorRequest request) {
		Doctor doctor = getById(id);
		validateUniqueFields(request, id);
		applyRequest(doctor, request);

		return DoctorMapper.toResponse(doctorRepository.save(doctor));
	}

	@Transactional
	public void delete(Long id) {
		Doctor doctor = getById(id);

		try {
			doctorRepository.delete(doctor);
			doctorRepository.flush();
		} catch (DataIntegrityViolationException exception) {
			throw new BusinessException("Medico nao pode ser removido porque possui consultas vinculadas.");
		}
	}

	private Doctor getById(Long id) {
		return doctorRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Medico nao encontrado."));
	}

	private void applyRequest(Doctor doctor, DoctorRequest request) {
		Specialty specialty = specialtyRepository.findById(request.specialtyId())
				.orElseThrow(() -> new ResourceNotFoundException("Especialidade nao encontrada."));

		doctor.setName(request.name());
		doctor.setCrm(request.crm());
		doctor.setEmail(request.email());
		doctor.setSpecialty(specialty);
	}

	private void validateUniqueFields(DoctorRequest request, Long id) {
		boolean crmExists = id == null
				? doctorRepository.existsByCrmIgnoreCase(request.crm())
				: doctorRepository.existsByCrmIgnoreCaseAndIdNot(request.crm(), id);

		if (crmExists) {
			throw new BusinessException("Ja existe um medico com este CRM.");
		}

		if (request.email() == null || request.email().isBlank()) {
			return;
		}

		boolean emailExists = id == null
				? doctorRepository.existsByEmailIgnoreCase(request.email())
				: doctorRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id);

		if (emailExists) {
			throw new BusinessException("Ja existe um medico com este e-mail.");
		}
	}
}
