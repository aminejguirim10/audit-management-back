package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.Reponse.AddReponseDto;
import tn.enicarthage.auditmanagementback.dto.Reponse.UpdateReponseDto;
import tn.enicarthage.auditmanagementback.service.ReponseService;

@RestController
@RequestMapping("/reponses")
public class ReponseController {

    private final ReponseService reponseService;

    public ReponseController(ReponseService reponseService) {
        this.reponseService = reponseService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<String>> addReponse(
            @Valid @RequestBody AddReponseDto dto) {

        reponseService.addReponse(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Réponse enregistrée avec succès", null)
        );
    }
    @PutMapping
    public ResponseEntity<ApiResponse<String>> updateReponse(
            @Valid @RequestBody UpdateReponseDto dto) {

        reponseService.updateReponse(dto);

        return ResponseEntity.ok(
                new ApiResponse<>("Réponse mise à jour avec succès", null)
        );
    }
}
