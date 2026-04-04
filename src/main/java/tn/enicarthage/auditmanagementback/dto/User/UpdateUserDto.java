package tn.enicarthage.auditmanagementback.dto.User;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserDto(

        @Size(min = 3, max = 50, message = "Le nom doit contenir entre 3 et 50 caractères !")
        String name,

        @Pattern(
                regexp = "^[0-9]{8}$",
                message = "Le numéro de téléphone n'est pas valide !"
        )
        String phoneNumber

        // Validation : objet vide non accepté
) {
    public UpdateUserDto {
        if (name == null && phoneNumber == null) {
            throw new IllegalArgumentException(
                    "Au moins un champ doit être renseigné !"
            );
        }
    }
}