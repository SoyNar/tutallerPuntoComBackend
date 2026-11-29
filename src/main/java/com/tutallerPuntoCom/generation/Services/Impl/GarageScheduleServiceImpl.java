package com.tutallerPuntoCom.generation.Services.Impl;

import com.tutallerPuntoCom.generation.DTos.ResponseDTo.AvailabilityResponseDTO;
import com.tutallerPuntoCom.generation.Exceptions.Customs.NotFoundModelException;
import com.tutallerPuntoCom.generation.Models.GarageSchedule;
import com.tutallerPuntoCom.generation.Repositories.AppointmentRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageScheduleRepository;
import com.tutallerPuntoCom.generation.Services.Contracts.GarageScheduleServiceI;
import com.tutallerPuntoCom.generation.Utils.Enums.AppointmentStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.DAYS;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class GarageScheduleServiceImpl implements GarageScheduleServiceI {

    private final GarageRepository garageRepository;
    private final GarageScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;

    public GarageScheduleServiceImpl(GarageRepository garageRepository,
                                     GarageScheduleRepository scheduleRepository,
                                     AppointmentRepository appointmentRepository) {
        this.garageRepository = garageRepository;
        this.scheduleRepository = scheduleRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public AvailabilityResponseDTO getAvailability(Long garageId, LocalDate date) {
        if (!garageRepository.existsById(garageId)) {
            throw new NotFoundModelException("No se encontró el taller solicitado");
        }

        DAYS day = convertDay(date.getDayOfWeek());
        GarageSchedule schedule = scheduleRepository.findByGarageIdAndDaysOfWeek(garageId, day)
                .orElse(null);

        if (schedule == null) {
            return new AvailabilityResponseDTO(garageId, date, List.of());
        }

        List<LocalTime> occupied = appointmentRepository
                .findByGarageIdAndDateAndStatusIn(garageId, date, AppointmentStatus.ACTIVE)
                .stream().map(appointment -> appointment.getHour()).toList();

        List<LocalTime> available = new ArrayList<>();
        LocalTime slot = schedule.getOpenAt();
        while (!slot.plusHours(1).isAfter(schedule.getClosesAt())) {
            if (!occupied.contains(slot)) {
                available.add(slot);
            }
            slot = slot.plusHours(1);
        }

        return new AvailabilityResponseDTO(garageId, date, available);
    }

    private DAYS convertDay(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> DAYS.LUNES;
            case TUESDAY -> DAYS.MARTES;
            case WEDNESDAY -> DAYS.MIERCOLES;
            case THURSDAY -> DAYS.JUEVES;
            case FRIDAY -> DAYS.VIERNES;
            case SATURDAY -> DAYS.SABADO;
            case SUNDAY -> DAYS.DOMINGO;
        };
    }
}
