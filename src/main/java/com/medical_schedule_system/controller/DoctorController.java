package com.medical_schedule_system.controller;

import com.medical_schedule_system.dto.request.DoctorRequest;
import com.medical_schedule_system.dto.response.DoctorResponse;
import com.medical_schedule_system.service.DoctorService;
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
@RequestMapping("/api/doctors")
public class DoctorController {

	private final DoctorService doctorService;

	public DoctorController(DoctorService doctorService) {
		this.doctorService = doctorService;
	}

	@PostMapping
	public ResponseEntity<DoctorResponse> create(@Valid @RequestBody DoctorRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.create(request));
	}

	@GetMapping
	public List<DoctorResponse> findAll() {
		return doctorService.findAll();
	}

	@GetMapping("/{id}")
	public DoctorResponse findById(@PathVariable Long id) {
		return doctorService.findById(id);
	}

	@PutMapping("/{id}")
	public DoctorResponse update(@PathVariable Long id, @Valid @RequestBody DoctorRequest request) {
		return doctorService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		doctorService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
