package com.patient.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.dto.AppointmentDTO;
import com.patient.entity.Appointment;
import com.patient.entity.DoctorSchedule;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentService {
    Appointment create(AppointmentDTO dto);
    Appointment adjust(Long appointId, AppointmentDTO dto);
    void cancel(Long appointId, String reason);
    Appointment getById(Long appointId);
    List<DoctorSchedule> getDoctorSchedule(String doctorId, LocalDate date);
    Page<Appointment> getPatientAppointments(String patientId, int page, int size);
    Page<Appointment> getDoctorAppointments(String doctorId, LocalDate date, int page, int size);
}
