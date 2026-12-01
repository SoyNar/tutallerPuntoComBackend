package com.tutallerPuntoCom.generation.DTos.ResponseDTo;

import com.tutallerPuntoCom.generation.Models.GarageService;
import com.tutallerPuntoCom.generation.Models.OfferService;

import java.math.BigDecimal;

public record ServiceSummaryResponseDTO(Long id, String name, BigDecimal price) {
    public static ServiceSummaryResponseDTO from(GarageService gs) {
        OfferService offer = gs.getOfferService();
        // Precio del taller si lo definió; si no, el del catálogo
        BigDecimal price = gs.getPrice() != null ? gs.getPrice() : offer.getPrice();
        return new ServiceSummaryResponseDTO(offer.getId(), offer.getName(), price);
    }
}