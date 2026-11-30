package com.tutallerPuntoCom.generation.Config;

import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Models.GarageSchedule;
import com.tutallerPuntoCom.generation.Repositories.GarageRepository;
import com.tutallerPuntoCom.generation.Repositories.GarageScheduleRepository;
import com.tutallerPuntoCom.generation.Utils.Enums.DAYS;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Component
public class GarageSeeder implements CommandLineRunner {
    private final GarageRepository garageRepository;
    private final GarageScheduleRepository garageScheduleRepository;

    public GarageSeeder(GarageRepository garageRepository,
                        GarageScheduleRepository garageScheduleRepository) {
        this.garageRepository = garageRepository;
        this.garageScheduleRepository = garageScheduleRepository;
    }

    private record GarageData(
            String name,
            String nit,
            String phone,
            String email,
            String address,
            String city,
            String latitude,
            String longitude,
            String photoUrl
    ) {}

    private static final List<GarageData> GARAGES = List.of(
            new GarageData(
                    "Taller Mecánico El Poblado",
                    "900100001-1",
                    "+57 300 111 1111",
                    "taller.poblado@tutaller.com",
                    "Calle 10 #43-20",
                    "Medellín",
                    "6.208800",
                    "-75.567200",
                    null
            ),
            new GarageData(
                    "Taller Motos Laureles",
                    "900100002-2",
                    "+57 300 222 2222",
                    "taller.laureles@tutaller.com",
                    "Carrera 70 #48-15",
                    "Medellín",
                    "6.245300",
                    "-75.593500",
                    null
            ),
            new GarageData(
                    "Taller Automotriz Envigado",
                    "900100003-3",
                    "+57 300 333 3333",
                    "taller.envigado@tutaller.com",
                    "Calle 37 Sur #43A-30",
                    "Envigado",
                    "6.171900",
                    "-75.583100",
                    null
            )
    );

    @Override
    @Transactional
    public void run(String... args) {
        for (GarageData data : GARAGES) {
            if (garageRepository.existsByEmail(data.email())) {
                continue; // ya existe, no se duplica
            }

            Garage garage = new Garage();
            garage.setName(data.name());
            garage.setNit(data.nit());
            garage.setPhone(data.phone());
            garage.setEmail(data.email());
            garage.setAddress(data.address());
            garage.setCity(data.city());
            garage.setLatitude(new BigDecimal(data.latitude()));
            garage.setLongitude(new BigDecimal(data.longitude()));
            garage.setPhotoUrl(data.photoUrl());

            Garage saved = garageRepository.save(garage);
            createSchedules(saved);
        }
    }

    private void createSchedules(Garage garage) {
        for (DAYS day : DAYS.values()) {
            // Omite domingo; ajusta si tus nombres de enum son distintos
            if (day.name().startsWith("SUN") || day.name().startsWith("DOM")) {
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
}
