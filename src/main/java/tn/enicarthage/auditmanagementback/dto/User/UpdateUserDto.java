package tn.enicarthage.auditmanagementback.dto.User;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserDto(

        @Size(min = 3, max = 50, message = "Le nom doit contenir entre 3 et 50 caractères !")
        String name,

        @Pattern(
                regexp = "^[+]?[0-9]{8,15}$",
                message = "Le numéro de téléphone n'est pas valide !"
        )
        String phoneNumber
) {}