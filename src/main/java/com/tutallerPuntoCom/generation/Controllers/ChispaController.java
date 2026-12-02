package com.tutallerPuntoCom.generation.Controllers;

import com.tutallerPuntoCom.generation.DTos.RequestDTO.ChispaRequestDTO;
import com.tutallerPuntoCom.generation.Services.Contracts.ChispaServiceI;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/chispa")
public class ChispaController {


    private final ChispaServiceI chispaServiceI;

    public  ChispaController(ChispaServiceI chispaServiceI){
        this.chispaServiceI = chispaServiceI;
    }


    @PostMapping
    public Map<String,String> ask(@Valid @RequestBody ChispaRequestDTO request){
        return Map.of("texto", chispaServiceI.ask(request.question()));
    }

    @PostMapping("/personal")
    public Map<String, String> askPersonal(@Valid @RequestBody ChispaRequestDTO request,
                                           Authentication authentication) {
        String email = authentication.getName();
        return Map.of("texto", chispaServiceI.askWithUserData(request.question(), email));
    }
}
