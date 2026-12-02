package com.tutallerPuntoCom.generation.DTos.RequestDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.RequestBody;

public record ChispaRequestDTO(@NotBlank @Size(max = 200) String question) {
}
