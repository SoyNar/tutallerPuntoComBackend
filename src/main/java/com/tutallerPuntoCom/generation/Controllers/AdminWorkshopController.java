package com.tutallerPuntoCom.generation.Controllers;

import com.tutallerPuntoCom.generation.DTos.ResponseDTo.AdminWorkshopSummaryDTO;
import com.tutallerPuntoCom.generation.DTos.ResponseDTo.PageResponseDTO;
import com.tutallerPuntoCom.generation.DTos.ResponseDTo.WorkshopStatusCountsDTO;
import com.tutallerPuntoCom.generation.Services.Contracts.GarageServiceI;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/workshops")
@PreAuthorize("hasRole('ADMIN')")
public class AdminWorkshopController {

    private final GarageServiceI garageService;

    public AdminWorkshopController(GarageServiceI garageService) {
        this.garageService = garageService;
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<AdminWorkshopSummaryDTO>> findAll(
            @RequestParam(name = "estado", required = false) GarageStatus status,
            @RequestParam(name = "q", required = false) String search,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        return ResponseEntity.ok(garageService.findAllForAdmin(status, search, pageable));
    }

    @GetMapping("/status-counts")
    public ResponseEntity<WorkshopStatusCountsDTO> statusCounts() {
        return ResponseEntity.ok(garageService.countByStatus());
    }
}