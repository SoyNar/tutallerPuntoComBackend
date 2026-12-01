package com.tutallerPuntoCom.generation.Config;

import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Models.GarageSchedule;
import com.tutallerPuntoCom.generation.Models.GarageService;
import com.tutallerPuntoCom.generation.Models.OfferService;
import com.tutallerPuntoCom.generation.Repositories.GarageRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageScheduleRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageServiceRepository;
import com.tutallerPuntoCom.generation.Repositories.OfferServiceRepository;
import com.tutallerPuntoCom.generation.Utils.Enums.CategoryServices;
import com.tutallerPuntoCom.generation.Utils.Enums.DAYS;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.seed.garages", havingValue = "true")
public class GarageSeeder implements CommandLineRunner {


    private final GarageRepository garageRepository;
    private final GarageScheduleRepository garageScheduleRepository;
    private final OfferServiceRepository offerServiceRepository;
    private final GarageServiceRepository garageServiceRepository;

    public GarageSeeder(GarageRepository garageRepository,
                        GarageScheduleRepository garageScheduleRepository,
                        OfferServiceRepository offerServiceRepository,
                        GarageServiceRepository garageServiceRepository) {
        this.garageRepository = garageRepository;
        this.garageScheduleRepository = garageScheduleRepository;
        this.offerServiceRepository = offerServiceRepository;
        this.garageServiceRepository = garageServiceRepository;
    }

    private record GarageData(String name, String nit, String phone, String email,
                              String address, String city, String latitude, String longitude) {}

    private record ServiceData(String name, String price) {}

    private static final List<GarageData> GARAGES = List.of(
            new GarageData("Taller Mecánico El Poblado", "900100001-1", "+57 300 111 1111",
                    "taller.poblado@tutaller.com", "Calle 10 #43-20", "Medellín", "6.208800", "-75.567200"),
            new GarageData("Taller Motos Laureles", "900100002-2", "+57 300 222 2222",
                    "taller.laureles@tutaller.com", "Carrera 70 #48-15", "Medellín", "6.245300", "-75.593500"),
            new GarageData("Taller Automotriz Envigado", "900100003-3", "+57 300 333 3333",
                    "taller.envigado@tutaller.com", "Calle 37 Sur #43A-30", "Envigado", "6.171900", "-75.583100")
    );

    private static final List<ServiceData> SERVICES = List.of(
            new ServiceData("Cambio de aceite", "50000"),
            new ServiceData("Revisión general", "80000"),
            new ServiceData("Cambio de frenos", "150000"),
            new ServiceData("Alineación y balanceo", "70000"),
            new ServiceData("Cambio de llantas", "120000"),
            new ServiceData("Cambio de batería", "180000"),
            new ServiceData("Revisión de suspensión", "95000"),
            new ServiceData("Cambio de filtros", "60000"),
            new ServiceData("Diagnóstico electrónico", "40000"),
            new ServiceData("Lavado completo", "35000")
    );

    @Override
    @Transactional
    public void run(String... args) {
        List<OfferService> catalog = seedCatalog();

        for (int i = 0; i < GARAGES.size(); i++) {
            GarageData data = GARAGES.get(i);

            Garage garage = garageRepository.findByEmail(data.email())
                    .orElseGet(() -> garageRepository.save(buildGarage(data)));

            if (!garageScheduleRepository.existsByGarage(garage)) {
                createSchedules(garage);
            }
            if (!garageServiceRepository.existsByGarage(garage)) {
                assignServices(garage, catalog, i);
            }
        }
    }

    /** Crea los servicios que falten, sin duplicar los que ya existen por nombre. */
    private List<OfferService> seedCatalog() {
        for (ServiceData data : SERVICES) {
            if (!offerServiceRepository.existsByName(data.name())) {
                OfferService service = new OfferService();
                service.setName(data.name());
                service.setCategoryServices(CategoryServices.MECANICA_GENERAL);
                service.setPrice(new BigDecimal(data.price()));
                offerServiceRepository.save(service);
            }
        }
        return offerServiceRepository.findAll();
    }

    private Garage buildGarage(GarageData data) {
        Garage garage = new Garage();
        garage.setName(data.name());
        garage.setNit(data.nit());
        garage.setPhone(data.phone());
        garage.setEmail(data.email());
        garage.setAddress(data.address());
        garage.setCity(data.city());
        garage.setLatitude(new BigDecimal(data.latitude()));
        garage.setLongitude(new BigDecimal(data.longitude()));
        return garage;
    }

    private void createSchedules(Garage garage) {
        for (DAYS day : DAYS.values()) {
            if (day == DAYS.DOMINGO) {
                continue;
            }
            GarageSchedule schedule = new GarageSchedule();
            schedule.setGarage(garage);
            schedule.setDaysOfWeek(day);
            schedule.setOpenAt(LocalTime.of(8, 0));
            schedule.setClosesAt(LocalTime.of(18, 0));
            garageScheduleRepository.save(schedule);
        }
    }

    private void assignServices(Garage garage, List<OfferService> catalog, int garageIndex) {
        int first = (garageIndex * 2) % catalog.size();
        int second = (first + 1) % catalog.size();

        for (OfferService offer : List.of(catalog.get(first), catalog.get(second))) {
            GarageService garageService = new GarageService();
            garageService.setGarage(garage);
            garageService.setOfferService(offer);
            garageService.setPrice(offer.getPrice());
            garageServiceRepository.save(garageService);
        }
    }

    }
