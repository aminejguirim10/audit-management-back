package tn.enicarthage.auditmanagementback.service.unit;

// TU-F-09 : Rejet d'un commentaire vide (@NotBlank). Responsable : Fares
// ADAPTER : CommentDto (champs content, ideaId)
// Le code HTTP 400 se verifie avec Postman (voir le guide d'execution).

import static org.junit.jupiter.api.Assertions.*;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tn.enicarthage.auditmanagementback.dto.Comment.AddCommentDto;

class CommentServiceTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    @DisplayName("TU-F-09 - Commentaire avec espaces seuls rejete par @NotBlank")
    void commentaireVide_estRejete() {
        AddCommentDto dto = new AddCommentDto("   ", 1L);

        Set<ConstraintViolation<AddCommentDto>> violations = validator.validate(dto);

        assertFalse(violations.isEmpty(), "Un commentaire vide doit etre rejete");
        assertTrue(violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("content")));
    }

    @Test
    @DisplayName("TU-F-09 - Commentaire valide accepte")
    void commentaireValide_estAccepte() {
        AddCommentDto dto = new AddCommentDto("Bonne idee !", 1L);
        assertTrue(validator.validate(dto).isEmpty());
    }
}
