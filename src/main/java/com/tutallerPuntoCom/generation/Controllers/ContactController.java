package com.tutallerPuntoCom.generation.Controllers;

import com.tutallerPuntoCom.generation.DTos.RequestDTO.ContactRequestDTO;
import com.tutallerPuntoCom.generation.Services.Contracts.ContactServiceI;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contact-requests")
public class ContactController {

    private final ContactServiceI contactService;

    public ContactController(ContactServiceI contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    public ResponseEntity<Void> sendContactRequest(@Valid @RequestBody ContactRequestDTO request) {
        contactService.sendContactRequest(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}
