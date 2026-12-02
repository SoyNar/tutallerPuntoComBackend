package com.tutallerPuntoCom.generation.Config;

import com.tutallerPuntoCom.generation.Models.Appointment;
import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Models.GarageSchedule;
import com.tutallerPuntoCom.generation.Models.GarageService;
import com.tutallerPuntoCom.generation.Models.OfferService;
import com.tutallerPuntoCom.generation.Models.User;
import com.tutallerPuntoCom.generation.Models.Vehicle;
import com.tutallerPuntoCom.generation.Repositories.AppointmentRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageServiceRepository;
import com.tutallerPuntoCom.generation.Repositories.OfferServiceRepository;
import com.tutallerPuntoCom.generation.Repositories.UserRepository;
import com.tutallerPuntoCom.generation.Repositories.VehicleRepository;
import com.tutallerPuntoCom.generation.Utils.Enums.AppointmentStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.CategoryServices;
import com.tutallerPuntoCom.generation.Utils.Enums.DAYS;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.Roles;
import com.tutallerPuntoCom.generation.Utils.Enums.TypeVehicle;
import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * Pobla la base de datos con datos de prueba al arrancar la aplicación.
 *
 * <p>Solo se ejecuta si {@code app.seed.enabled=true} (variable de entorno {@code SEED_DATA=true}),
 * y no hace nada si el usuario admin de prueba ya existe, así que es seguro reiniciar la app.
 * Todo se inserta en una sola transacción: si algo falla, no queda nada a medias.
 *
 * <p>Credenciales de prueba:
 * <ul>
 *   <li>admin@tutaller.test / Admin123* (ADMIN)</li>
 *   <li>laura.gomez@tutaller.test / Cliente123* (CLIENTE, 3 vehículos)</li>
 *   <li>carlos.perez@tutaller.test / Cliente123* (CLIENTE, 2 vehículos)</li>
 *   <li>ana.ruiz@tutaller.test / Cliente123* (CLIENTE, sin vehículos)</li>
 * </ul>
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final ZoneId ZONE = ZoneId.of("America/Bogota");
    private static final String ADMIN_EMAIL = "admin@tutaller.test";

    private final UserRepository userRepository;
    private final OfferServiceRepository offerServiceRepository;
    private final GarageRepository garageRepository;
    private final GarageServiceRepository garageServiceRepository;
    private final VehicleRepository vehicleRepository;
    private final AppointmentRepository appointmentRepository;
    private final EntityManager entityManager;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactionTemplate;

    public DataSeeder(UserRepository userRepository,
                      OfferServiceRepository offerServiceRepository,
                      GarageRepository garageRepository,
                      GarageServiceRepository garageServiceRepository,
                      VehicleRepository vehicleRepository,
                      AppointmentRepository appointmentRepository,
                      EntityManager entityManager,
                      PasswordEncoder passwordEncoder,
                      TransactionTemplate transactionTemplate) {
        this.userRepository = userRepository;
        this.offerServiceRepository = offerServiceRepository;
        this.garageRepository = garageRepository;
        this.garageServiceRepository = garageServiceRepository;
        this.vehicleRepository = vehicleRepository;
        this.appointmentRepository = appointmentRepository;
        this.entityManager = entityManager;
        this.passwordEncoder = passwordEncoder;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(ADMIN_EMAIL)) {
            log.info("DataSeeder: los datos de prueba ya existen, se omite.");
            return;
        }
        transactionTemplate.executeWithoutResult(status -> seed());
        log.info("DataSeeder: datos de prueba creados.");
    }

    private void seed() {
        // ------------------------------------------------------------------
        // 1. Usuarios
        // ------------------------------------------------------------------
        user("Admin", "Tu Taller", ADMIN_EMAIL, "Admin123*",
                "3000000000", "Calle 100 # 15-20, Bogota", Roles.ADMIN);
        User laura = user("Laura", "Gomez", "laura.gomez@tutaller.test", "Cliente123*",
                "3001112233", "Carrera 7 # 45-12, Bogota", Roles.CLIENTE);
        User carlos = user("Carlos", "Perez", "carlos.perez@tutaller.test", "Cliente123*",
                "3104445566", "Calle 10 # 40-25, Medellin", Roles.CLIENTE);
        user("Ana", "Ruiz", "ana.ruiz@tutaller.test", "Cliente123*",
                "3207778899", "Avenida 5N # 20-30, Cali", Roles.CLIENTE);

        // ------------------------------------------------------------------
        // 2. Catálogo de servicios
        // ------------------------------------------------------------------
        OfferService aceite     = service("Cambio de aceite y filtro",  CategoryServices.MECANICA_GENERAL,     "120000", true);
        OfferService sincro     = service("Sincronizacion",             CategoryServices.MECANICA_GENERAL,     "250000", true);
        OfferService frenos     = service("Revision de frenos",         CategoryServices.MECANICA_GENERAL,      "90000", true);
        OfferService alineacion = service("Alineacion y balanceo",      CategoryServices.MECANICA_GENERAL,      "80000", true);
        OfferService pintura    = service("Pintura de pieza",           CategoryServices.LATONERIA_PINTURA,    "350000", true);
        OfferService golpes     = service("Reparacion de golpes",       CategoryServices.LATONERIA_PINTURA,    "280000", true);
        OfferService escaner    = service("Diagnostico con escaner",    CategoryServices.ELECTRONICA,           "70000", true);
        OfferService electrico  = service("Revision sistema electrico", CategoryServices.ELECTRONICA,          "110000", true);
        OfferService alarma     = service("Instalacion de alarma",      CategoryServices.EQUIPAMENTO_VEHICULO, "300000", true);
        OfferService polarizado = service("Polarizado de vidrios",      CategoryServices.EQUIPAMENTO_VEHICULO, "200000", true);
        service("Lavado de motor (descontinuado)", CategoryServices.MECANICA_GENERAL, "50000", false);

        // ------------------------------------------------------------------
        // 3. Talleres
        // ------------------------------------------------------------------
        Garage g80 = garage("AutoServicio La 80", "900123456-1", "6014567890", "contacto@autoservicio80.test",
                "Calle 80 # 68-20", "Bogota", "4.693500", "-74.083400",
                "https://picsum.photos/seed/taller1/600/400", TypeVehicle.AMBOS, GarageStatus.ACTIVO);
        Garage motos = garage("Motos Express Chapinero", "900234567-2", "6012345678", "hola@motosexpress.test",
                "Carrera 13 # 54-10", "Bogota", "4.640200", "-74.065100",
                "https://picsum.photos/seed/taller2/600/400", TypeVehicle.MOTO, GarageStatus.ACTIVO);
        Garage poblado = garage("Taller El Poblado", "900345678-3", "6043216549", "servicio@tallerpoblado.test",
                "Carrera 43A # 10-50", "Medellin", "6.209800", "-75.567200",
                "https://picsum.photos/seed/taller3/600/400", TypeVehicle.CARRO, GarageStatus.ACTIVO);
        Garage cali = garage("Pintura y Lamina Cali", "900456789-4", "6028887766", "citas@pinturacali.test",
                "Avenida 6N # 23-45", "Cali", "3.459800", "-76.531900",
                "https://picsum.photos/seed/taller4/600/400", TypeVehicle.AMBOS, GarageStatus.ACTIVO);
        Garage baq = garage("ElectroAuto Barranquilla", "900567890-5", "6053332211", "info@electroauto.test",
                "Calle 72 # 50-30", "Barranquilla", "10.996500", "-74.806800",
                "https://picsum.photos/seed/taller5/600/400", TypeVehicle.CARRO, GarageStatus.PENDIENTE);
        Garage bga = garage("Taller Suspendido Bucaramanga", "900678901-6", "6076543210", "admin@tallerbga.test",
                "Carrera 27 # 36-14", "Bucaramanga", "7.119300", "-73.122700",
                null, TypeVehicle.AMBOS, GarageStatus.SUSPENDIDO);

        // ------------------------------------------------------------------
        // 4. Horarios: lunes a viernes 08:00-17:00, sábado 08:00-12:00
        // ------------------------------------------------------------------
        for (Garage garage : List.of(g80, motos, poblado, cali, baq, bga)) {
            for (DAYS day : List.of(DAYS.LUNES, DAYS.MARTES, DAYS.MIERCOLES, DAYS.JUEVES, DAYS.VIERNES)) {
                schedule(garage, day, "08:00", "17:00");
            }
            schedule(garage, DAYS.SABADO, "08:00", "12:00");
        }

        // ------------------------------------------------------------------
        // 5. Servicios por taller
        // ------------------------------------------------------------------
        garageService(g80, aceite, "115000");
        garageService(g80, sincro, "240000");
        garageService(g80, frenos, "85000");
        garageService(g80, alineacion, "75000");
        garageService(g80, escaner, "65000");

        garageService(motos, aceite, "45000");
        garageService(motos, frenos, "40000");
        garageService(motos, electrico, "60000");

        garageService(poblado, aceite, "130000");
        garageService(poblado, sincro, "260000");
        garageService(poblado, alineacion, "85000");
        garageService(poblado, alarma, "320000");

        garageService(cali, pintura, "340000");
        garageService(cali, golpes, "270000");
        garageService(cali, polarizado, "190000");

        garageService(baq, escaner, "70000");
        garageService(baq, electrico, "110000");

        garageService(bga, aceite, "110000");

        // ------------------------------------------------------------------
        // 6. Vehículos
        // ------------------------------------------------------------------
        Vehicle mazda = vehicle(TypeVehicle.CARRO, "Mazda", "3 Touring 2021", "ABC123", laura);
        Vehicle logan = vehicle(TypeVehicle.CARRO, "Renault", "Logan 2019", "DEF456", laura);
        Vehicle nmax  = vehicle(TypeVehicle.MOTO, "Yamaha", "NMAX 155 2022", "GHI78F", laura);
        Vehicle onix  = vehicle(TypeVehicle.CARRO, "Chevrolet", "Onix 2023", "JKL012", carlos);
        Vehicle cb190 = vehicle(TypeVehicle.MOTO, "Honda", "CB 190R 2020", "MNO34G", carlos);

        // ------------------------------------------------------------------
        // 7. Citas (fechas relativas a hoy; activeSlot lo calcula la entidad)
        // ------------------------------------------------------------------
        LocalDate today = LocalDate.now(ZONE);
        LocalDate nextMonday = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        LocalDate pastMonday = nextMonday.minusWeeks(2);

        // Futuras
        appointment(mazda, g80,     aceite,     nextMonday,             "09:00", AppointmentStatus.PENDIENTE,  false);
        appointment(logan, g80,     frenos,     nextMonday,             "10:00", AppointmentStatus.CONFIRMADA, false);
        appointment(nmax,  motos,   aceite,     nextMonday.plusDays(1), "08:00", AppointmentStatus.PENDIENTE,  false);
        appointment(onix,  poblado, sincro,     nextMonday.plusDays(2), "14:00", AppointmentStatus.CONFIRMADA, true);
        appointment(cb190, motos,   electrico,  nextMonday.plusDays(3), "11:00", AppointmentStatus.PENDIENTE,  false);
        appointment(mazda, cali,    pintura,    nextMonday.plusDays(5), "09:00", AppointmentStatus.PENDIENTE,  false);
        // Futura cancelada (comparte franja con una activa: permitido porque activeSlot = null)
        appointment(onix,  g80,     alineacion, nextMonday,             "09:00", AppointmentStatus.CANCELADA,  false);
        // Pasadas
        appointment(mazda, g80,     escaner,    pastMonday,             "15:00", AppointmentStatus.COMPLETADA, false);
        appointment(logan, poblado, aceite,     pastMonday.plusDays(1), "08:00", AppointmentStatus.COMPLETADA, false);
        appointment(cb190, motos,   frenos,     pastMonday.plusDays(2), "10:00", AppointmentStatus.CANCELADA,  false);
        appointment(onix,  cali,    golpes,     pastMonday.plusDays(4), "13:00", AppointmentStatus.COMPLETADA, true);
    }

    // ======================================================================
    // Helpers
    // ======================================================================

    private User user(String name, String lastname, String email, String rawPassword,
                      String phone, String address, Roles role) {
        User user = new User();
        user.setName(name);
        user.setLastname(lastname);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setPhone(phone);
        user.setAddress(address);
        user.setRole(role);
        return userRepository.save(user);
    }

    private OfferService service(String name, CategoryServices category, String price, boolean active) {
        OfferService service = new OfferService();
        service.setName(name);
        service.setCategoryServices(category);
        service.setPrice(new BigDecimal(price));
        service.setActive(active);
        return offerServiceRepository.save(service);
    }

    private Garage garage(String name, String nit, String phone, String email, String address, String city,
                          String latitude, String longitude, String photoUrl,
                          TypeVehicle typeVehicle, GarageStatus status) {
        Garage garage = new Garage();
        garage.setName(name);
        garage.setNit(nit);
        garage.setPhone(phone);
        garage.setEmail(email);
        garage.setAddress(address);
        garage.setCity(city);
        garage.setLatitude(new BigDecimal(latitude));
        garage.setLongitude(new BigDecimal(longitude));
        garage.setPhotoUrl(photoUrl);
        garage.setTypeVehicle(typeVehicle);
        garage.setGarageStatus(status);
        garage.setCreatedAt(Instant.now());
        return garageRepository.save(garage);
    }

    /** No hay repositorio para GarageSchedule, así que se persiste con el EntityManager. */
    private void schedule(Garage garage, DAYS day, String openAt, String closesAt) {
        GarageSchedule schedule = new GarageSchedule();
        schedule.setGarage(garage);
        schedule.setDaysOfWeek(day);
        schedule.setOpenAt(LocalTime.parse(openAt));
        schedule.setClosesAt(LocalTime.parse(closesAt));
        entityManager.persist(schedule);
    }

    private void garageService(Garage garage, OfferService service, String price) {
        GarageService garageService = new GarageService();
        garageService.setGarage(garage);
        garageService.setOfferService(service);
        garageService.setPrice(new BigDecimal(price));
        garageServiceRepository.save(garageService);
    }

    private Vehicle vehicle(TypeVehicle type, String brand, String model, String plate, User owner) {
        Vehicle vehicle = new Vehicle();
        vehicle.setTypeVehicle(type);
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setPlate(plate);
        vehicle.setUser(owner);
        return vehicleRepository.save(vehicle);
    }

    private void appointment(Vehicle vehicle, Garage garage, OfferService service, LocalDate date,
                             String hour, AppointmentStatus status, boolean rescheduled) {
        Appointment appointment = new Appointment();
        appointment.setVehicle(vehicle);
        appointment.setGarage(garage);
        appointment.setService(service);
        appointment.setDate(date);
        appointment.setHour(LocalTime.parse(hour));
        appointment.setStatus(status);
        appointment.setReschedule(rescheduled);
        appointmentRepository.save(appointment);
    }
}
