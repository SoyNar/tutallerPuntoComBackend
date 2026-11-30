package com.tutallerPuntoCom.generation.Services.Impl;

import com.tutallerPuntoCom.generation.DTos.RequestDTO.ContactRequestDTO;
import com.tutallerPuntoCom.generation.Services.Contracts.ContactServiceI;
import com.tutallerPuntoCom.generation.Services.Contracts.EmailServiceI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ContactServiceImpl implements ContactServiceI {

    private static final int MAX_REQUESTS = 3;
    private static final int WINDOW_MINUTES = 10;
    private static final String DEFAULT_SUBJECT = "Contacto desde la web";
    private static final String PLATFORM_NAME = "TuTaller";

    private final EmailServiceI emailService;

    @Value("${app.contact.email:}")
    private String contactEmail;

    private final Map<String, List<LocalDateTime>> requests = new ConcurrentHashMap<>();

    public ContactServiceImpl(EmailServiceI emailService) {
        this.emailService = emailService;
    }

    @Override
    public void sendContactRequest(ContactRequestDTO request, String ip) {

        validateRateLimit(request.email(), ip);

        if (contactEmail == null || contactEmail.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "El correo de contacto no está configurado");
        }

        String subject = (request.subject() == null || request.subject().isBlank())
                ? DEFAULT_SUBJECT
                : request.subject().trim();

        Map<String, Object> variables = new HashMap<>();
        variables.put("clientName", request.name());
        variables.put("clientEmail", request.email());
        variables.put("clientPhone", request.phone());
        variables.put("subject", subject);
        variables.put("message", request.message());
        variables.put("platformName", PLATFORM_NAME);

        emailService.sendTemplate(
                contactEmail,
                "[Web] " + subject,
                "contact_request",
                variables
        );
    }

    private synchronized void validateRateLimit(String email, String ip) {

        LocalDateTime now = LocalDateTime.now();

        String emailKey = "EMAIL:" + email.toLowerCase().trim();
        String ipKey = "IP:" + ip;

        List<LocalDateTime> emailRequests = getRecentRequests(emailKey, now);
        List<LocalDateTime> ipRequests = getRecentRequests(ipKey, now);

        if (emailRequests.size() >= MAX_REQUESTS || ipRequests.size() >= MAX_REQUESTS) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Has superado el límite de solicitudes. Intenta nuevamente en 10 minutos."
            );
        }

        emailRequests.add(now);
        ipRequests.add(now);
    }

    private List<LocalDateTime> getRecentRequests(String key, LocalDateTime now) {

        List<LocalDateTime> dates = requests.computeIfAbsent(key, k -> new ArrayList<>());
        dates.removeIf(date -> date.isBefore(now.minusMinutes(WINDOW_MINUTES)));

        return dates;
    }
}