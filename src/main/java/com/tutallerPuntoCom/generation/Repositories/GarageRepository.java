package com.tutallerPuntoCom.generation.Repositories;

import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GarageRepository extends JpaRepository<Garage, Long> {
    long countByGarageStatus(GarageStatus garageStatus);
}
