package com.apexcare.appointment.repository;

import com.apexcare.appointment.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Check if the same doctor is already booked at the same date/time
    @Query("SELECT a FROM Appointment a WHERE a.doctorName = :doctorName AND a.appointmentDate = :appointmentDate")
    List<Appointment> findConflictingAppointments(
            @Param("doctorName") String doctorName,
            @Param("appointmentDate") LocalDateTime appointmentDate);
}