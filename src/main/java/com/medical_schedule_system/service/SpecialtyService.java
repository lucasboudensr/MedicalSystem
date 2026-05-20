package com.medical_schedule_system.service;

import com.medical_schedule_system.dto.request.SpecialtyRequest;
import com.medical_schedule_system.dto.response.SpecialtyResponse;
import com.medical_schedule_system.entity.Specialty;
import com.medical_schedule_system.exception.BusinessException;
import com.medical_schedule_system.exception.ResourceNotFoundException;
import com.medical_schedule_system.mapper.SpecialtyMapper;
import com.medical_schedule_system.repository.SpecialtyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SpecialtyService {

	private final SpecialtyRepository specialtyRepository;

	public SpecialtyService(SpecialtyRepository specialtyRepository) {
		this.specialtyRepository = specialtyRepository;
	}

	@Transactional
	public SpecialtyResponse create(SpecialtyRequest request) {
		validateUniqueName(request.name(), null);

		Specialty specialty = new Specialty();
		specialty.setName(request.name());

		return SpecialtyMapper.toResponse(specialtyRepository.save(specialty));
	}

	@Transactional(readOnly = true)
	public List<SpecialtyResponse> findAll() {
		return specialtyRepository.findAll()
				.stream()
				.map(SpecialtyMapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public SpecialtyResponse findById(Long id) {
		return SpecialtyMapper.toResponse(getById(id));
	}

	@Transactional
	public SpecialtyResponse update(Long id, SpecialtyRequest request) {
		Specialty specialty = getById(id);
		validateUniqueName(request.name(), id);

		specialty.setName(request.name());

		return SpecialtyMapper.toResponse(specialtyRepository.save(specialty));
	}

	@Transactional
	public void delete(Long id) {
		Specialty specialty = getById(id);

		try {
			specialtyRepository.delete(specialty);
			specialtyRepository.flush();
		} catch (DataIntegrityViolationException exception) {
			throw new BusinessException("Especialidade nao pode ser removida porque esta vinculada a medicos.");
		}
	}

	private Specialty getById(Long id) {
		return specialtyRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Especialidade nao encontrada."));
	}

	private void validateUniqueName(String name, Long id) {
		boolean exists = id == null
				? specialtyRepository.existsByNameIgnoreCase(name)
				: specialtyRepository.existsByNameIgnoreCaseAndIdNot(name, id);

		if (exists) {
			throw new BusinessException("Ja existe uma especialidade com este nome.");
		}
	}
}
