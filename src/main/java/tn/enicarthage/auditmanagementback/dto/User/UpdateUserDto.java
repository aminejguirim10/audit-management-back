package tn.enicarthage.auditmanagementback.dto.User;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import tn.enicarthage.auditmanagementback.model.Department;

public record UpdateUserDto(

        String nom,

        @Email(message = "L'adresse email n'est pas valide !")
        String email,

        @Pattern(
                regexp = "^[+]?[0-9]{8,15}$",
                message = "Le numéro de téléphone n'est pas valide !"
        )
        String numeroDeTelephone,

        Department departement
) {}