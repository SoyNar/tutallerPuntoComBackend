package com.tutallerPuntoCom.generation.Repositories;

import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.TypeVehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GarageRepository extends JpaRepository<Garage, Long> {

    //Contrato

    // Validar si ya existe el correo ingresado
    boolean existsByEmail (String email);
    Optional<Garage> findByEmail(String email);

    // Validar que no exista el correo con otro taller relacionado
    boolean existsByEmailAndIdNot(String email, Long id);

    // Cantidad de tallers por estado
    long countByGarageStatus(GarageStatus status);

    // Consultas para el filtro de catalogo
    @Query("""
        SELECT g FROM Garage g
        WHERE g.garageStatus = :status
          AND (:city IS NULL OR LOWER(g.city) = LOWER(:city))
          AND (:vehicleType IS NULL
               OR g.typeVehicle = :vehicleType
               OR g.typeVehicle = com.tutallerPuntoCom.generation.Utils.Enums.TypeVehicle.AMBOS)
          AND (:serviceId IS NULL OR EXISTS (
               SELECT gs.id FROM GarageService gs
               WHERE gs.garage = g AND gs.offerService.id = :serviceId))
          AND (:q IS NULL OR :q = ''
               OR LOWER(g.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(g.city) LIKE LOWER(CONCAT('%', :q, '%')))
        """)
    Page<Garage> search(
            @Param("status") GarageStatus status,
            @Param("city") String city,
            @Param("vehicleType") TypeVehicle vehicleType,
            @Param("serviceId") Long serviceId,
            @Param("q") String q,
            Pageable pageable
    );

    // Listado del panel de admin: cualquier estado (o uno concreto) + búsqueda por nombre o ciudad
    @Query("""
        SELECT g FROM Garage g
        WHERE (:status IS NULL OR g.garageStatus = :status)
          AND (:q IS NULL OR :q = ''
               OR LOWER(g.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(g.city) LIKE LOWER(CONCAT('%', :q, '%')))
        """)
    Page<Garage> searchAdmin(
            @Param("status") GarageStatus status,
            @Param("q") String q,
            Pageable pageable
    );
}
