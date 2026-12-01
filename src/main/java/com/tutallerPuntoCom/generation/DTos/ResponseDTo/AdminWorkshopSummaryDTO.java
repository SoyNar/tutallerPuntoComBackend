package com.tutallerPuntoCom.generation.DTos.ResponseDTo;


import com.tutallerPuntoCom.generation.Models.Garage;
import com.tutallerPuntoCom.generation.Utils.Enums.GarageStatus;
import com.tutallerPuntoCom.generation.Utils.Enums.TypeVehicle;

import java.util.List;

public record AdminWorkshopSummaryDTO(
        Long id,
        String name,
        String nit,
        String address,
        String city,
        String photoUrl,
        TypeVehicle typeVehicle,
        GarageStatus garageStatus,
        List<String> services
) {
    public static AdminWorkshopSummaryDTO from(Garage g,List<String> services){
        return new AdminWorkshopSummaryDTO(
                g.getId(),
                g.getName(),
                g.getNit(),
                g.getAddress(),
                g.getCity(),
                g.getPhotoUrl(),
                g.getTypeVehicle(),
                g.getGarageStatus(),
                services
        );
    }
}
