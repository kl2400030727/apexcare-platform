package com.apexcare.patient;

import com.apexcare.patient.entity.Patient;
import com.apexcare.patient.repository.PatientRepository;
import com.apexcare.patient.service.PatientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    @Test
    public void testAddPatient_Success() {
        // 1. Arrange (Setup the mock data)
        Patient patient = new Patient(null, "John Doe", 30, "9876543210");
        Patient savedPatient = new Patient(1L, "John Doe", 30, "9876543210");

        // Mock the repository behavior
        when(patientRepository.save(any(Patient.class))).thenReturn(savedPatient);

        // 2. Act (Call the actual method)
        Patient result = patientService.addPatient(patient);

        // 3. Assert (Verify the result)
        assertNotNull(result);
        assertEquals(1L, result.getPatientId());
        assertEquals("John Doe", result.getName());
    }

    @Test
    public void testUpdatePatient_Success() {
        // Arrange
        Patient existing = new Patient(1L, "Old Name", 40, "1111111111");
        Patient updated = new Patient(null, "New Name", 41, "2222222222");

        when(patientRepository.findById(1L)).thenReturn(java.util.Optional.of(existing));
        when(patientRepository.save(any(Patient.class))).thenReturn(existing);

        // Act
        Patient result = patientService.updatePatient(1L, updated);

        // Assert
        assertEquals("New Name", result.getName());
        assertEquals(41, result.getAge());
    }
}