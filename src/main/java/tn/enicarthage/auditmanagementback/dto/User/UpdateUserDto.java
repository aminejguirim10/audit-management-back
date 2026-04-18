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
        String phoneNumber,

        @Size(max = 2048, message = "L'URL de la photo de profil est trop longue !")
        String profilePhotoUrl

        // Validation : objet vide non accepté
) {
    public UpdateUserDto {
        if (name == null && phoneNumber == null && profilePhotoUrl == null) {
            throw new IllegalArgumentException(
                    "Au moins un champ doit être renseigné !"
            );
        }
    }
}