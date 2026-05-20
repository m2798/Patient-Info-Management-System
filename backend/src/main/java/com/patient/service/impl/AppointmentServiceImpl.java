package com.patient.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.patient.common.BusinessException;
import com.patient.dto.AppointmentDTO;
import com.patient.entity.Appointment;
import com.patient.entity.DoctorSchedule;
import com.patient.entity.OperationLog;
import com.patient.mapper.AppointmentMapper;
import com.patient.mapper.DoctorScheduleMapper;
import com.patient.mapper.OperationLogMapper;
import com.patient.service.AppointmentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    @Resource
    private AppointmentMapper appointmentMapper;
    @Resource
    private DoctorScheduleMapper doctorScheduleMapper;
    @Resource
    private OperationLogMapper operationLogMapper;

    @Override
    @Transactional
    public Appointment create(AppointmentDTO dto) {
        DoctorSchedule schedule = doctorScheduleMapper.selectOne(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, dto.getDoctorId())
                        .eq(DoctorSchedule::getWorkDate, dto.getScheduleDate())
                        .eq(DoctorSchedule::getTimeSlot, dto.getTimeSlot())
                        .eq(DoctorSchedule::getIsAvailable, true));
        if (schedule == null) {
            throw new BusinessException("该时段无可预约名额");
        }
        if (schedule.getCurrentAppointments() >= schedule.getMaxAppointments()) {
            throw new BusinessException("该时段已被预约满");
        }

        Appointment appointment = new Appointment();
        appointment.setPatientId(dto.getPatientId());
        appointment.setDoctorId(dto.getDoctorId());
        appointment.setScheduleDate(dto.getScheduleDate());
        appointment.setTimeSlot(dto.getTimeSlot());
        appointment.setStatus("CONFIRMED");
        appointment.setRemark(dto.getRemark());
        appointment.setCreateTime(LocalDateTime.now());
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.insert(appointment);

        schedule.setCurrentAppointments(schedule.getCurrentAppointments() + 1);
        if (schedule.getCurrentAppointments() >= schedule.getMaxAppointments()) {
            schedule.setIsAvailable(false);
        }
        doctorScheduleMapper.updateById(schedule);

        return appointment;
    }

    @Override
    @Transactional
    public Appointment adjust(Long appointId, AppointmentDTO dto) {
        Appointment appointment = appointmentMapper.selectById(appointId);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        if ("CANCELLED".equals(appointment.getStatus())) {
            throw new BusinessException("该预约已取消");
        }

        // 释放旧时段
        releaseSlot(appointment.getDoctorId(), appointment.getScheduleDate(), appointment.getTimeSlot());

        // 预约新时段
        DoctorSchedule newSchedule = doctorScheduleMapper.selectOne(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, dto.getDoctorId())
                        .eq(DoctorSchedule::getWorkDate, dto.getScheduleDate())
                        .eq(DoctorSchedule::getTimeSlot, dto.getTimeSlot())
                        .eq(DoctorSchedule::getIsAvailable, true));
        if (newSchedule == null || newSchedule.getCurrentAppointments() >= newSchedule.getMaxAppointments()) {
            // 回滚旧时段
            occupySlot(appointment.getDoctorId(), appointment.getScheduleDate(), appointment.getTimeSlot());
            throw new BusinessException("新时段不可用");
        }

        appointment.setDoctorId(dto.getDoctorId());
        appointment.setScheduleDate(dto.getScheduleDate());
        appointment.setTimeSlot(dto.getTimeSlot());
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);

        occupySlot(dto.getDoctorId(), dto.getScheduleDate(), dto.getTimeSlot());
        return appointment;
    }

    @Override
    @Transactional
    public void cancel(Long appointId, String reason) {
        Appointment appointment = appointmentMapper.selectById(appointId);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        if ("CANCELLED".equals(appointment.getStatus())) {
            throw new BusinessException("该预约已取消");
        }
        appointment.setStatus("CANCELLED");
        appointment.setRemark(reason);
        appointment.setUpdateTime(LocalDateTime.now());
        appointmentMapper.updateById(appointment);

        releaseSlot(appointment.getDoctorId(), appointment.getScheduleDate(), appointment.getTimeSlot());
    }

    @Override
    public Appointment getById(Long appointId) {
        Appointment appointment = appointmentMapper.selectById(appointId);
        if (appointment == null) {
            throw new BusinessException("预约记录不存在");
        }
        return appointment;
    }

    @Override
    public List<DoctorSchedule> getDoctorSchedule(String doctorId, LocalDate date) {
        return doctorScheduleMapper.selectList(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, doctorId)
                        .eq(date != null, DoctorSchedule::getWorkDate, date)
                        .eq(DoctorSchedule::getIsAvailable, true)
                        .orderByAsc(DoctorSchedule::getWorkDate)
                        .orderByAsc(DoctorSchedule::getTimeSlot));
    }

    @Override
    public Page<Appointment> getPatientAppointments(String patientId, int page, int size) {
        return appointmentMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Appointment>()
                        .eq(Appointment::getPatientId, patientId)
                        .orderByDesc(Appointment::getCreateTime));
    }

    @Override
    public Page<Appointment> getDoctorAppointments(String doctorId, LocalDate date, int page, int size) {
        LambdaQueryWrapper<Appointment> wrapper = new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getDoctorId, doctorId)
                .orderByDesc(Appointment::getCreateTime);
        if (date != null) {
            wrapper.eq(Appointment::getScheduleDate, date);
        }
        return appointmentMapper.selectPage(new Page<>(page, size), wrapper);
    }

    private void releaseSlot(String doctorId, LocalDate date, String timeSlot) {
        DoctorSchedule schedule = doctorScheduleMapper.selectOne(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, doctorId)
                        .eq(DoctorSchedule::getWorkDate, date)
                        .eq(DoctorSchedule::getTimeSlot, timeSlot));
        if (schedule != null) {
            schedule.setCurrentAppointments(Math.max(0, schedule.getCurrentAppointments() - 1));
            schedule.setIsAvailable(true);
            doctorScheduleMapper.updateById(schedule);
        }
    }

    private void occupySlot(String doctorId, LocalDate date, String timeSlot) {
        DoctorSchedule schedule = doctorScheduleMapper.selectOne(
                new LambdaQueryWrapper<DoctorSchedule>()
                        .eq(DoctorSchedule::getDoctorId, doctorId)
                        .eq(DoctorSchedule::getWorkDate, date)
                        .eq(DoctorSchedule::getTimeSlot, timeSlot));
        if (schedule != null) {
            schedule.setCurrentAppointments(schedule.getCurrentAppointments() + 1);
            if (schedule.getCurrentAppointments() >= schedule.getMaxAppointments()) {
                schedule.setIsAvailable(false);
            }
            doctorScheduleMapper.updateById(schedule);
        }
    }
}
