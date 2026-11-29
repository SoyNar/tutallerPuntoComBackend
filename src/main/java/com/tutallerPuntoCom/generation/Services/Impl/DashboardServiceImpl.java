package com.tutallerPuntoCom.generation.Services.Impl;

import com.tutallerPuntoCom.generation.DTos.ResponseDTo.DashboardSummaryDTO;
import com.tutallerPuntoCom.generation.Repositories.AppointmentRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageRepository;
import com.tutallerPuntoCom.generation.Repositories.UserRepository;
import com.tutallerPuntoCom.generation.Services.Contracts.DashboardServiceI;
import com.tutallerPuntoCom.generation.Utils.Enums.AppointmentStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.Roles;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardServiceI {

    private final GarageRepository garageRepository;
    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;

    public DashboardServiceImpl(GarageRepository garageRepository,
                                UserRepository userRepository,
                                AppointmentRepository appointmentRepository) {
        this.garageRepository = garageRepository;
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    public DashboardSummaryDTO getDashboardSummary() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (AppointmentStatus status : AppointmentStatus.values()) {
            counts.put(status.name(), appointmentRepository.countByStatus(status));
        }
        return new DashboardSummaryDTO(
                garageRepository.countByGarageStatus(GarageStatus.ACTIVO),
                userRepository.countByRole(Roles.CLIENTE),
                appointmentRepository.countByDate(LocalDate.now(ZoneId.of("America/Bogota"))),
                counts
        );
    }
}
