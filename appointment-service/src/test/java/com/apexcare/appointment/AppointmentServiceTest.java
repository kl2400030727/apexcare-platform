package com.apexcare.appointment;

import com.apexcare.appointment.client.PatientClient;
import com.apexcare.appointment.dto.PatientDTO;
import com.apexcare.appointment.entity.Appointment;
import com.apexcare.appointment.repository.AppointmentRepository;
import com.apexcare.appointment.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientClient patientClient;

    @InjectMocks
    private AppointmentService appointmentService;

    @Test
    public void testBookAppointment_Success() {
        // 1. Arrange
        Appointment req = new Appointment();
        req.setPatientId(1L);
        req.setDoctorName("Dr. Rao");
        req.setAppointmentDate(LocalDateTime.now());

        // Mock: Patient exists (Feign client returns a valid patient)
        PatientDTO mockPatient = new PatientDTO();
        mockPatient.setPatientId(1L);
        when(patientClient.getPatientById(anyLong())).thenReturn(mockPatient);

        // Mock: No overlapping appointments
        when(appointmentRepository.findConflictingAppointments(anyString(), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        
        // Mock: Save returns the appointment
        when(appointmentRepository.save(any(Appointment.class))).thenReturn(req);

        // 2. Act
        Appointment result = appointmentService.bookAppointment(req);

        // 3. Assert
        assertNotNull(result);
    }

    @Test
    public void testBookAppointment_ThrowsConflict() {
        // 1. Arrange
        Appointment req = new Appointment();
        req.setPatientId(1L);
        req.setDoctorName("Dr. Rao");
        req.setAppointmentDate(LocalDateTime.now());

        // Mock: Patient exists
        PatientDTO mockPatient = new PatientDTO();
        mockPatient.setPatientId(1L);
        when(patientClient.getPatientById(anyLong())).thenReturn(mockPatient);

        // Mock: An overlapping appointment IS found
        Appointment existing = new Appointment();
        when(appointmentRepository.findConflictingAppointments(anyString(), any(LocalDateTime.class)))
                .thenReturn(Collections.singletonList(existing));

        // 2. Act & 3. Assert
        assertThrows(RuntimeException.class, () -> {
            appointmentService.bookAppointment(req);
        });
    }
}