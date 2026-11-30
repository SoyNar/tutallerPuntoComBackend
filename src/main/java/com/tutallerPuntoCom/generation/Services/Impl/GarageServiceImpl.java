package com.tutallerPuntoCom.generation.Services.Impl;

import com.tutallerPuntoCom.generation.DTos.RequestDTO.ScheduleDTO;
import com.tutallerPuntoCom.generation.DTos.RequestDTO.WorkshopRequestDTO;
import com.tutallerPuntoCom.generation.DTos.RequestDTO.WorkshopServicesRequestDTO;
import com.tutallerPuntoCom.generation.DTos.RequestDTO.WorkshopStatusRequestDTO;
import com.tutallerPuntoCom.generation.DTos.ResponseDTo.*;
import com.tutallerPuntoCom.generation.Exceptions.Customs.EmailAlreadyExistsException;
import com.tutallerPuntoCom.generation.Exceptions.Customs.NotFoundModelException;
import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Models.GarageSchedule;
import com.tutallerPuntoCom.generation.Models.GarageService;
import com.tutallerPuntoCom.generation.Repositories.GarageRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageScheduleRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageServiceRepository;
import com.tutallerPuntoCom.generation.Services.Contracts.GarageScheduleServiceI;
import com.tutallerPuntoCom.generation.Services.Contracts.GarageServiceI;
import com.tutallerPuntoCom.generation.Services.Contracts.GarageServiceSI;
import com.tutallerPuntoCom.generation.Utils.Enums.DAYS;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.TypeVehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GarageServiceImpl implements GarageServiceI {

    private static final ZoneId ZONE = ZoneId.of("America/Bogota");

    private final GarageRepository garageRepository;
    private final GarageScheduleRepository scheduleRepository;
    private final GarageServiceRepository garageServiceRepository;
    private final GarageScheduleServiceI scheduleService;
    private final GarageServiceSI garageServicesService;

    public GarageServiceImpl(GarageRepository garageRepository,
                             GarageScheduleRepository scheduleRepository,
                             GarageServiceRepository garageServiceRepository,
                             GarageScheduleServiceI scheduleService,
                             GarageServiceSI garageServicesService) {
        this.garageRepository = garageRepository;
        this.scheduleRepository = scheduleRepository;
        this.garageServiceRepository = garageServiceRepository;
        this.scheduleService = scheduleService;
        this.garageServicesService = garageServicesService;
    }

    // Crea un nuevo taller en la BD
    @Override
    @Transactional
    public WorkshopResponseDTO create(WorkshopRequestDTO request) {
        if (garageRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Ya existe un taller registrado con ese correo");
        }

        Garage garage = new Garage();
        applyData(garage, request);
        Garage saved = garageRepository.save(garage);

        List<ScheduleDTO> schedule = scheduleService.replace(saved.getId(), request.schedule());
        List<ServiceResponseDTO> services = garageServicesService.replace(
                saved.getId(), new WorkshopServicesRequestDTO(request.services()));

        return WorkshopResponseDTO.from(saved, schedule, services);
    }

    // Filtra para buscar todos los talleres activos y devuelve informacion
    // necesaria de los talleres
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<WorkshopSummaryDTO> findAll(
            String city,
            Long serviceId,
            TypeVehicle vehicleType,
            Pageable pageable)
    {
        String cleanCity = (city == null || city.isBlank()) ? null : city.trim();

        Page<Garage> page = garageRepository.search(
                GarageStatus.ACTIVO, cleanCity, vehicleType, serviceId, pageable);

        // Dos consultas extra para toda la pagina: horarios y servicios
        List<Long> ids = page.getContent().stream().map(Garage::getId).toList();

        Map<Long, List<GarageSchedule>> schedulesByGarage = ids.isEmpty()
                ? Map.of()
                : scheduleRepository.findByGarageIdIn(ids).stream()
                .collect(Collectors.groupingBy(s -> s.getGarage().getId()));

        Map<Long, List<ServiceSummaryResponseDTO>> servicesByGarage = ids.isEmpty()
                ? Map.of()
                : garageServiceRepository.findActiveByGarageIds(ids).stream()
                .collect(Collectors.groupingBy(
                        gs -> gs.getGarage().getId(),
                        Collectors.mapping(ServiceSummaryResponseDTO::from, Collectors.toList())));

        LocalDateTime now = LocalDateTime.now(ZONE);

        return PageResponseDTO.from(page.map(garage -> WorkshopSummaryDTO.from(
                garage,
                isOpenAt(schedulesByGarage.getOrDefault(garage.getId(), List.of()), now),
                servicesByGarage.getOrDefault(garage.getId(), List.of()))));
    }

    // Panel Admin: Filtra por todos los talleres sin importar el estado
    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<AdminWorkshopSummaryDTO> findAllForAdmin(
            GarageStatus status,
            String search,
            Pageable pageable
    ) {
        String cleanSearch = search == null ? "" : search.trim();
        Page<Garage> page = garageRepository.searchAdmin(status, cleanSearch, pageable);
        List<Long> ids = page.getContent().stream().map(Garage::getId).toList();
        Map<Long, List<String>> servicesByGarage = activeServiceNamesByGarage(ids);

        return PageResponseDTO.from(page.map(garage -> AdminWorkshopSummaryDTO.from(
                garage,
                servicesByGarage.getOrDefault(garage.getId(), List.of()))));
    }

    // Panel Admin: Cantidad de tallers sin importar su estado
    @Override
    @Transactional(readOnly = true)
    public WorkshopStatusCountsDTO countByStatus() {
        return new WorkshopStatusCountsDTO(
                garageRepository.countByGarageStatus(GarageStatus.ACTIVO),
                garageRepository.countByGarageStatus(GarageStatus.PENDIENTE),
                garageRepository.countByGarageStatus(GarageStatus.SUSPENDIDO));
    }

    // Busca y valida si existe un taller segun su id
    @Override
    @Transactional(readOnly = true)
    public WorkshopResponseDTO findById(Long id) {
        return toResponse(findGarage(id));
    }

    // Actualizacion de info en una sola transaccion
    @Override
    @Transactional
    public WorkshopResponseDTO update(Long id, WorkshopRequestDTO request) {
        Garage garage = findGarage(id);

        // Validacion que el correo no pertenezca a otro taller
        if (garageRepository.existsByEmailAndIdNot(request.email(), id)){
            throw new EmailAlreadyExistsException("Ya existe un taller registrado con ese correo");
        }
        applyData(garage, request);

        List<ScheduleDTO> schedule = scheduleService.replace(id, request.schedule());
        List<ServiceResponseDTO> services = garageServicesService.replace(
                id, new WorkshopServicesRequestDTO(request.services()));

        return WorkshopResponseDTO.from(garage, schedule, services);
    }

    // Cambiar unicamente el taller
    @Override
    @Transactional
    public WorkshopResponseDTO changeStatus(Long id, WorkshopStatusRequestDTO request) {
        Garage garage = findGarage(id);
        garage.setGarageStatus(request.garageStatus());
        return toResponse(garage);
    }

    // Cambia el estado del taller a SUSPENDIDO
    @Override
    @Transactional
    public void delete(Long id) {
        Garage garage = findGarage(id);
        garage.setGarageStatus(GarageStatus.SUSPENDIDO);
    }

    // Metodos privados

    private Garage findGarage(Long id){
        return garageRepository.findById(id)
                .orElseThrow(() -> new NotFoundModelException("No existe un taller con id " + id));
    }

    // Copiar datos del request a la entidad
    private void applyData(Garage garage, WorkshopRequestDTO request){
        garage.setName(request.name());
        garage.setNit(request.nit());
        garage.setPhone(request.phone());
        garage.setEmail(request.email());
        garage.setAddress(request.address());
        garage.setCity(request.city());
        garage.setLatitude(request.latitude());
        garage.setLongitude(request.longitude());
        garage.setTypeVehicle(request.typeVehicle());
        garage.setGarageStatus(request.garageStatus());

        // Remplaza la foto si la trae el request, si no la deja como esta
        if (request.photoUrl() != null) {
            garage.setPhotoUrl(request.photoUrl());
        }
    }

    // Arma la respuesta completa
    private WorkshopResponseDTO toResponse(Garage garage){
        return WorkshopResponseDTO.from(
                garage,
                scheduleService.findByGarage(garage.getId()),
                garageServicesService.findByGarage(garage.getId()));
    }

    // Agrupa servicios activos por taller aplicando el mapeador indicado
    private <T> Map<Long, List<T>> activeServicesByGarage(
            List<Long> garageIds,
            Function<GarageService, T> mapper) {
        if (garageIds.isEmpty()) {
            return Map.of();
        }
        return garageServiceRepository.findActiveByGarageIds(garageIds).stream()
                .collect(Collectors.groupingBy(
                        gs -> gs.getGarage().getId(),
                        Collectors.mapping(mapper, Collectors.toList())));
    }


    // Nombres de los servicios activos de varios talleres
    private Map<Long, List<String>> activeServiceNamesByGarage(List<Long> garageIds) {
        return activeServicesByGarage(garageIds, gs -> gs.getOfferService().getName());
    }

    private boolean isOpenAt(List<GarageSchedule> schedules, LocalDateTime now) {
        DAYS today = DAYS.values()[now.getDayOfWeek().getValue() - 1];
        LocalTime time = now.toLocalTime();
        return schedules.stream().anyMatch(s ->
                s.getDaysOfWeek() == today
                        && !time.isBefore(s.getOpenAt())
                        && time.isBefore(s.getClosesAt()));
    }
}
