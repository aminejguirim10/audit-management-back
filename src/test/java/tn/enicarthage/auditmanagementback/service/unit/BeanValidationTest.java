package tn.enicarthage.auditmanagementback.service.unit;

// TU-NF-01 : Contraintes JSR-380 (valeurs limites). Responsable : Wiem
// ADAPTER : entites et setters. Ajouter/retirer les cas selon les annotations
// reellement presentes (@NotNull, @Email, @Size(max=255), @PositiveOrZero...)

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;

class BeanValidationTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("TU-NF-01 - Type d'audit : couleur hexadecimale invalide rejetee")
    void typeAudit_couleurInvalide() {
        AddTypeAuditDto dto = new AddTypeAuditDto("Standard", "Description", "bleu");
        assertTrue(validator.validate(dto).stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("color")));
    }

    @Test
    @DisplayName("TU-NF-01 - Type d'audit : couleur hexadecimale valide acceptee")
    void typeAudit_couleurValide() {
        AddTypeAuditDto dto = new AddTypeAuditDto("Standard", "Description", "#1F4E79");
        assertTrue(validator.validate(dto).isEmpty());
    }
}
