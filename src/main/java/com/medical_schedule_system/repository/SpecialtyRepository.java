package com.medical_schedule_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medical_schedule_system.entity.Specialty;

public interface SpecialtyRepository extends JpaRepository<Specialty, Long> {

	boolean existsByNameIgnoreCase(String name);

	boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
