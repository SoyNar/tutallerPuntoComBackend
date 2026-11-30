package com.tutallerPuntoCom.generation.DTos.RequestDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactRequestDTO (@NotBlank(message = "El nombre es obligatorio")
                                    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
                                    String name,

                                 @NotBlank(message = "El correo electrónico es obligatorio")
                                    @Email(message = "El correo electrónico no es válido")
                                    String email,

                                 @NotBlank(message = "El asunto es obligatorio")
                                    @Size(max = 150, message = "El asunto no puede superar los 150 caracteres")
                                    String subject,

                                 @NotBlank(message = "El teléfono es obligatorio")
                                    @Pattern(regexp = "^[0-9]{7,15}$", message = "El teléfono debe contener entre 7 y 15 números")
                                    String phone,

                                 @NotBlank(message = "El mensaje es obligatorio")
                                    @Size(max = 1000, message = "El mensaje no puede superar los 1000 caracteres")
                                    String message){
}
