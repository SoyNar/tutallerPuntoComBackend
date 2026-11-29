package com.tutallerPuntoCom.generation.Controllers;

import com.tutallerPuntoCom.generation.DTos.ResponseDTo.AvailabilityResponseDTO;
import com.tutallerPuntoCom.generation.Services.Contracts.GarageScheduleServiceI;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/workshops")
public class AvailabilityController {

    private final GarageScheduleServiceI garageScheduleService;

    public AvailabilityController(GarageScheduleServiceI garageScheduleService) {
        this.garageScheduleService = garageScheduleService;
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityResponseDTO> getAvailability(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(garageScheduleService.getAvailability(id, fecha));
    }
}
