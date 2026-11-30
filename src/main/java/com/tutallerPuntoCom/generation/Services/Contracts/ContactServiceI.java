package com.tutallerPuntoCom.generation.Services.Contracts;

import com.tutallerPuntoCom.generation.DTos.RequestDTO.ContactRequestDTO;

public interface ContactServiceI {
    public void sendContactRequest(ContactRequestDTO request, String ip);

}
