package com.tutallerPuntoCom.generation.Services.Impl;

import com.tutallerPuntoCom.generation.DTos.RequestDTO.ContactRequestDTO;
import com.tutallerPuntoCom.generation.Services.Contracts.ContactServiceI;
import com.tutallerPuntoCom.generation.Services.Contracts.EmailServiceI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class ContactServiceImpl implements ContactServiceI {

    private final EmailServiceI emailService;

    @Value("${app.contact.to:${app.mail.from}}")
    private String contactEmail;

    public ContactServiceImpl(EmailServiceI emailService) {
        this.emailService = emailService;
    }

    @Override
    public void sendContactRequest(ContactRequestDTO request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", request.name());
        variables.put("email", request.email());
        variables.put("subject", request.subject());
        variables.put("phone", request.phone());
        variables.put("message", request.message());

        emailService.sendTemplateAndWait(
                contactEmail,
                "Contacto TuTaller: " + request.subject(),
                "contact-request",
                variables
        );
    }
}
