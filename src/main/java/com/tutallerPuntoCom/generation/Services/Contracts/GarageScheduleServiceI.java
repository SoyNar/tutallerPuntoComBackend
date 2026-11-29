package com.tutallerPuntoCom.generation.Services.Contracts;

import com.tutallerPuntoCom.generation.DTos.ResponseDTo.AvailabilityResponseDTO;

import java.time.LocalDate;

public interface GarageScheduleServiceI {
    AvailabilityResponseDTO getAvailability(Long garageId, LocalDate date);
}
