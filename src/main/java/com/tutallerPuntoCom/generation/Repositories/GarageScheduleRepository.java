package com.tutallerPuntoCom.generation.Repositories;

import com.tutallerPuntoCom.generation.Models.GarageSchedule;
import com.tutallerPuntoCom.generation.Utils.Enums.DAYS;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GarageScheduleRepository extends JpaRepository<GarageSchedule, Long> {
    Optional<GarageSchedule> findByGarageIdAndDaysOfWeek(Long garageId, DAYS daysOfWeek);
}
