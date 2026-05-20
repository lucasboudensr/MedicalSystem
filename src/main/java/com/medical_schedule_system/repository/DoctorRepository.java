package com.medical_schedule_system.repository;

import com.medical_schedule_system.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

	boolean existsByCrmIgnoreCase(String crm);

	boolean existsByCrmIgnoreCaseAndIdNot(String crm, Long id);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
