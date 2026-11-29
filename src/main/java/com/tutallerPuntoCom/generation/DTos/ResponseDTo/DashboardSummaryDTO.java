package com.tutallerPuntoCom.generation.DTos.ResponseDTo;

import java.util.Map;

public record DashboardSummaryDTO(
        long totalActiveWorkshops,
        long totalClients,
        long appointmentsToday,
        Map<String, Long> appointmentsByStatus
) {}
