package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.dto.User.FindOneUserDto;
import tn.enicarthage.auditmanagementback.dto.User.UpdateUserDto;
import tn.enicarthage.auditmanagementback.dto.User.UserStatistiquesDto;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/utilisateurs")
@AllArgsConstructor
@Tag(name = "Utilisateurs", description = "Endpoints pour consulter et gérer les utilisateurs")
public class UserController {

    private final UserService userService;

    // GET /utilisateurs?role=AUDITEUR&departement=INFORMATIQUE
    @Operation(summary = "Lister les utilisateurs", description = "Retourne les utilisateurs avec un filtrage optionnel par rôle et département.")
    @GetMapping
    public ApiResponse<List<FindOneUserDto>> findAll(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Department departement) {
        ApiResponse<List<FindOneUserDto>> response = new ApiResponse<>();
        response.setData(userService.findAll(role, departement));
        response.setMessage("Liste des utilisateurs récupérée avec succès");
        return response;
    }

    // GET /utilisateurs/statistiques
    @Operation(summary = "Consulter les statistiques utilisateurs", description = "Retourne les totaux par rôle et par département.")
    @GetMapping("/statistiques")
    public ApiResponse<UserStatistiquesDto> getStatistiques() {
        ApiResponse<UserStatistiquesDto> response = new ApiResponse<>();
        response.setData(userService.getStatistiques());
        response.setMessage("Statistiques récupérées avec succès");
        return response;
    }

    // GET /utilisateurs/{id}
    @Operation(summary = "Consulter un utilisateur", description = "Retourne les informations détaillées d'un utilisateur par identifiant.")
    @GetMapping("/{id}")
    public ApiResponse<FindOneUserDto> findById(@PathVariable Long id) {
        ApiResponse<FindOneUserDto> response = new ApiResponse<>();
        response.setData(userService.findById(id));
        response.setMessage("Utilisateur récupéré avec succès");
        return response;
    }

    // GET /utilisateurs/me
    @Operation(summary = "Consulter mon profil", description = "Retourne le profil de l'utilisateur connecté.")
    @GetMapping("/me")
    public ApiResponse<FindOneUserDto> findCurrentUser(Authentication authentication) {
        ApiResponse<FindOneUserDto> response = new ApiResponse<>();
        response.setData(userService.findByEmail(authentication.getName()));
        response.setMessage("Profil récupéré avec succès");
        return response;
    }

    // PUT /utilisateurs/{id}
    @Operation(summary = "Modifier un utilisateur", description = "Met à jour les informations d'un utilisateur identifié par son id.")
    @PutMapping("/{id}")
    public ApiResponse<FindOneUserDto> update(
            @PathVariable Long id,
            @RequestBody @Valid UpdateUserDto dto) {
        ApiResponse<FindOneUserDto> response = new ApiResponse<>();
        response.setData(userService.update(id, dto));
        response.setMessage("Utilisateur mis à jour avec succès");
        return response;
    }

    // PUT /utilisateurs/me
    @Operation(summary = "Mettre à jour mon profil", description = "Met à jour le profil de l'utilisateur connecté.")
    @PutMapping("/me")
    public ApiResponse<FindOneUserDto> updateCurrentUser(
            Authentication authentication,
            @RequestBody @Valid UpdateUserDto dto) {
        ApiResponse<FindOneUserDto> response = new ApiResponse<>();
        response.setData(userService.updateByEmail(authentication.getName(), dto));
        response.setMessage("Profil mis à jour avec succès");
        return response;
    }

    // DELETE /utilisateurs/{id}
    @Operation(summary = "Supprimer un utilisateur", description = "Supprime un utilisateur à partir de son identifiant.")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        ApiResponse<Void> response = new ApiResponse<>();
        userService.delete(id);
        response.setMessage("Utilisateur supprimé avec succès");
        return response;
    }
}