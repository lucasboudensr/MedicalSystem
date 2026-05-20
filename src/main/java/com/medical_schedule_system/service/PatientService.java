package com.medical_schedule_system.service;

import com.medical_schedule_system.dto.request.PatientRequest;
import com.medical_schedule_system.dto.response.PatientResponse;
import com.medical_schedule_system.entity.Patient;
import com.medical_schedule_system.exception.BusinessException;
import com.medical_schedule_system.exception.ResourceNotFoundException;
import com.medical_schedule_system.mapper.PatientMapper;
import com.medical_schedule_system.repository.PatientRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {

	private final PatientRepository patientRepository;

	public PatientService(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	@Transactional
	public PatientResponse create(PatientRequest request) {
		validateUniqueFields(request, null);

		Patient patient = new Patient();
		applyRequest(patient, request);

		return PatientMapper.toResponse(patientRepository.save(patient));
	}

	@Transactional(readOnly = true)
	public List<PatientResponse> findAll() {
		return patientRepository.findAll()
				.stream()
				.map(PatientMapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public PatientResponse findById(Long id) {
		return PatientMapper.toResponse(getById(id));
	}

	@Transactional
	public PatientResponse update(Long id, PatientRequest request) {
		Patient patient = getById(id);
		validateUniqueFields(request, id);
		applyRequest(patient, request);

		return PatientMapper.toResponse(patientRepository.save(patient));
	}

	@Transactional
	public void delete(Long id) {
		Patient patient = getById(id);

		try {
			patientRepository.delete(patient);
			patientRepository.flush();
		} catch (DataIntegrityViolationException exception) {
			throw new BusinessException("Paciente nao pode ser removido porque possui consultas vinculadas.");
		}
	}

	private Patient getById(Long id) {
		return patientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Paciente nao encontrado."));
	}

	private void applyRequest(Patient patient, PatientRequest request) {
		patient.setName(request.name());
		patient.setCpf(request.cpf());
		patient.setEmail(request.email());
		patient.setPhone(request.phone());
	}

	private void validateUniqueFields(PatientRequest request, Long id) {
		boolean cpfExists = id == null
				? patientRepository.existsByCpf(request.cpf())
				: patientRepository.existsByCpfAndIdNot(request.cpf(), id);

		if (cpfExists) {
			throw new BusinessException("Ja existe um paciente com este CPF.");
		}

		if (request.email() == null || request.email().isBlank()) {
			return;
		}

		boolean emailExists = id == null
				? patientRepository.existsByEmailIgnoreCase(request.email())
				: patientRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id);

		if (emailExists) {
			throw new BusinessException("Ja existe um paciente com este e-mail.");
		}
	}
}
