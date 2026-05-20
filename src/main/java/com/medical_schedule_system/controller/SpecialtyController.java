package com.medical_schedule_system.controller;

import com.medical_schedule_system.dto.request.SpecialtyRequest;
import com.medical_schedule_system.dto.response.SpecialtyResponse;
import com.medical_schedule_system.service.SpecialtyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialties")
public class SpecialtyController {

	private final SpecialtyService specialtyService;

	public SpecialtyController(SpecialtyService specialtyService) {
		this.specialtyService = specialtyService;
	}

	@PostMapping
	public ResponseEntity<SpecialtyResponse> create(@Valid @RequestBody SpecialtyRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(specialtyService.create(request));
	}

	@GetMapping
	public List<SpecialtyResponse> findAll() {
		return specialtyService.findAll();
	}

	@GetMapping("/{id}")
	public SpecialtyResponse findById(@PathVariable Long id) {
		return specialtyService.findById(id);
	}

	@PutMapping("/{id}")
	public SpecialtyResponse update(@PathVariable Long id, @Valid @RequestBody SpecialtyRequest request) {
		return specialtyService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		specialtyService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
