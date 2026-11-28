package com.apexcare.appointment.service;

import com.apexcare.appointment.client.PatientClient;
import com.apexcare.appointment.dto.PatientDTO;
import com.apexcare.appointment.entity.Appointment;
import com.apexcare.appointment.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientClient patientClient;

    // BOOK APPOINTMENT
    public Appointment bookAppointment(Appointment appointment) {

        // 1. Verify patient exists via Feign
        try {
            PatientDTO patient = patientClient.getPatientById(appointment.getPatientId());
            if (patient == null || patient.getPatientId() == null) {
                throw new RuntimeException("Patient not found with id: " + appointment.getPatientId());
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to verify patient. Reason: " + e.getMessage());
        }

        // 2. Check doctor + date/time overlap
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointments(
                appointment.getDoctorName(),
                appointment.getAppointmentDate());

        if (!conflicts.isEmpty()) {
            throw new RuntimeException("Doctor " + appointment.getDoctorName()
                    + " already has an appointment at " + appointment.getAppointmentDate());
        }

        // 3. Save
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id);
    }

    public Appointment updateAppointment(Long id, Appointment updated) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));

        existing.setPatientId(updated.getPatientId());
        existing.setDoctorName(updated.getDoctorName());
        existing.setAppointmentDate(updated.getAppointmentDate());
        return appointmentRepository.save(existing);
    }

    public void cancelAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new RuntimeException("Appointment not found with id: " + id);
        }
        appointmentRepository.deleteById(id);
    }

    // ==========================================
    // NEW FEATURE: ADD MEDICAL NOTES
    // ==========================================
    public Appointment addMedicalNotes(Long id, String notes) {
        Appointment existing = appointmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Appointment not found with id: " + id));

        existing.setMedicalNotes(notes);
        return appointmentRepository.save(existing);
    }
}