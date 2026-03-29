package tn.enicarthage.auditmanagementback.security.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResetPasswordRequest {

    @NotBlank(message = "Token est requis")
    private String token;

    @NotBlank(message = "Nouveau mot de passe est requis")
    @Size(min = 8, message = "Le nouveau mot de passe doit contenir au moins 8 caractères")
    private String newPassword;

    @NotBlank(message = "Confirmation du mot de passe est requise")
    @Size(min = 8, message = "Le mot de passe de confirmation doit contenir au moins 8 caractères")
    private String confirmPassword;
}