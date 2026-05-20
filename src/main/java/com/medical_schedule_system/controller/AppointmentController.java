package com.medical_schedule_system.controller;

import com.medical_schedule_system.dto.request.AppointmentRequest;
import com.medical_schedule_system.dto.response.AppointmentResponse;
import com.medical_schedule_system.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

	private final AppointmentService appointmentService;

	public AppointmentController(AppointmentService appointmentService) {
		this.appointmentService = appointmentService;
	}

	@PostMapping
	public ResponseEntity<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(appointmentService.create(request));
	}

	@GetMapping
	public List<AppointmentResponse> findAll() {
		return appointmentService.findAll();
	}

	@GetMapping("/{id}")
	public AppointmentResponse findById(@PathVariable Long id) {
		return appointmentService.findById(id);
	}

	@PutMapping("/{id}")
	public AppointmentResponse update(@PathVariable Long id, @Valid @RequestBody AppointmentRequest request) {
		return appointmentService.update(id, request);
	}

	@PatchMapping("/{id}/cancel")
	public AppointmentResponse cancel(@PathVariable Long id) {
		return appointmentService.cancel(id);
	}

	@PatchMapping("/{id}/complete")
	public AppointmentResponse complete(@PathVariable Long id) {
		return appointmentService.complete(id);
	}
}
