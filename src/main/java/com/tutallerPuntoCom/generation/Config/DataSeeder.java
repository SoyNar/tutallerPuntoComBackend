package com.tutallerPuntoCom.generation.Config;

import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Models.GarageSchedule;
import com.tutallerPuntoCom.generation.Models.OfferService;
import com.tutallerPuntoCom.generation.Models.User;
import com.tutallerPuntoCom.generation.Repositories.GarageRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageScheduleRepository;
import com.tutallerPuntoCom.generation.Repositories.OfferServiceRepository;
import com.tutallerPuntoCom.generation.Repositories.UserRepository;
import com.tutallerPuntoCom.generation.Utils.Enums.CategoryServices;
import com.tutallerPuntoCom.generation.Utils.Enums.DAYS;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.Roles;
import com.tutallerPuntoCom.generation.Utils.Enums.TypeVehicle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final OfferServiceRepository serviceRepository;
    private final GarageRepository garageRepository;
    private final GarageScheduleRepository scheduleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${seed.admin.name:Administrador}")
    private String adminName;
    @Value("${seed.admin.email:}")
    private String adminEmail;
    @Value("${seed.admin.password:}")
    private String adminPassword;

    public DataSeeder(UserRepository userRepository,
                      OfferServiceRepository serviceRepository,
                      GarageRepository garageRepository,
                      GarageScheduleRepository scheduleRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.garageRepository = garageRepository;
        this.scheduleRepository = scheduleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        seedServices();
        seedWorkshops();
    }

    private void seedAdmin() {
        if (userRepository.count() == 0 && !adminEmail.isBlank() && !adminPassword.isBlank()) {
            User admin = new User();
            admin.setName(adminName);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Roles.ADMIN);
            userRepository.save(admin);
        }
    }

    private void seedServices() {
        if (serviceRepository.count() > 0) return;

        saveService("Mecánica general", CategoryServices.MECANICA_GENERAL, "80000.00");
        saveService("Latonería y pintura", CategoryServices.LATONERIA_PINTURA, "150000.00");
        saveService("Electrónica", CategoryServices.ELECTRONICA, "90000.00");
        saveService("Equipamiento del vehículo", CategoryServices.EQUIPAMENTO_VEHICULO, "70000.00");
    }

    private void saveService(String name, CategoryServices category, String price) {
        OfferService service = new OfferService();
        service.setName(name);
        service.setCategoryServices(category);
        service.setPrice(new BigDecimal(price));
        service.setActive(true);
        serviceRepository.save(service);
    }

    private void seedWorkshops() {
        if (garageRepository.count() > 0) return;

        Garage garage = new Garage();
        garage.setName("Taller de prueba TuTaller");
        garage.setNit("900000001-1");
        garage.setPhone("3000000000");
        garage.setEmail("taller.demo@tutaller.com");
        garage.setAddress("Calle 100 # 10-20");
        garage.setCity("Bogotá");
        garage.setLatitude(new BigDecimal("4.682000"));
        garage.setLongitude(new BigDecimal("-74.045000"));
        garage.setTypeVehicle(TypeVehicle.AMBOS);
        garage.setGarageStatus(GarageStatus.ACTIVO);
        garageRepository.save(garage);

        for (DAYS day : List.of(DAYS.LUNES, DAYS.MARTES, DAYS.MIERCOLES,
                DAYS.JUEVES, DAYS.VIERNES, DAYS.SABADO)) {
            GarageSchedule schedule = new GarageSchedule();
            schedule.setGarage(garage);
            schedule.setDaysOfWeek(day);
            schedule.setOpenAt(LocalTime.of(8, 0));
            schedule.setClosesAt(LocalTime.of(17, 0));
            scheduleRepository.save(schedule);
        }
    }
}
