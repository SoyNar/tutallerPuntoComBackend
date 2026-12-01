package com.tutallerPuntoCom.generation.DTos.ResponseDTo;

public record WorkshopStatusCountsDTO(
        long active,
        long pending,
        long suspended
) {}
