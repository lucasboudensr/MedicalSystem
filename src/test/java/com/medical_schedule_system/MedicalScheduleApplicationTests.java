package com.medical_schedule_system;

import com.medical_schedule_system.repository.AppointmentRepository;
import com.medical_schedule_system.repository.DoctorRepository;
import com.medical_schedule_system.repository.PatientRepository;
import com.medical_schedule_system.repository.SpecialtyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = {
		"spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
				+ "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration"
})
class MedicalScheduleApplicationTests {

	@MockitoBean
	private DoctorRepository doctorRepository;

	@MockitoBean
	private PatientRepository patientRepository;

	@MockitoBean
	private SpecialtyRepository specialtyRepository;

	@MockitoBean
	private AppointmentRepository appointmentRepository;

	@Test
	void contextLoads() {
	}
}
