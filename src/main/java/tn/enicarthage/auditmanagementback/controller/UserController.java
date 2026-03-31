package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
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
public class UserController {

    private final UserService userService;

    // GET /utilisateurs
    @GetMapping
    public ApiResponse<List<FindOneUserDto>> findAll() {
        ApiResponse<List<FindOneUserDto>> response = new ApiResponse<>();
        response.setData(userService.findAll());
        response.setMessage("Liste des utilisateurs récupérée avec succès");
        return response;
    }

    // GET /utilisateurs/role?role=AUDITEUR
    @GetMapping("/role")
    public ApiResponse<List<FindOneUserDto>> findByRole(@RequestParam Role role) {
        ApiResponse<List<FindOneUserDto>> response = new ApiResponse<>();
        response.setData(userService.findByRole(role));
        response.setMessage("Liste filtrée par rôle récupérée avec succès");
        return response;
    }

    // GET /utilisateurs/departement?departement=INFORMATIQUE
    @GetMapping("/departement")
    public ApiResponse<List<FindOneUserDto>> findByDepartement(
            @RequestParam Department departement) {
        ApiResponse<List<FindOneUserDto>> response = new ApiResponse<>();
        response.setData(userService.findByDepartement(departement));
        response.setMessage("Liste filtrée par département récupérée avec succès");
        return response;
    }

    // GET /utilisateurs/filtre?role=AUDITEUR&departement=INFORMATIQUE
    @GetMapping("/filtre")
    public ApiResponse<List<FindOneUserDto>> findByRoleAndDepartement(
            @RequestParam Role role,
            @RequestParam Department departement) {
        ApiResponse<List<FindOneUserDto>> response = new ApiResponse<>();
        response.setData(userService.findByRoleAndDepartement(role, departement));
        response.setMessage("Liste filtrée récupérée avec succès");
        return response;
    }

    // GET /utilisateurs/{id}
    @GetMapping("/{id}")
    public ApiResponse<FindOneUserDto> findById(@PathVariable Long id) {
        ApiResponse<FindOneUserDto> response = new ApiResponse<>();
        response.setData(userService.findById(id));
        response.setMessage("Utilisateur récupéré avec succès");
        return response;
    }

    // GET /utilisateurs/statistiques
    @GetMapping("/statistiques")
    public ApiResponse<UserStatistiquesDto> getStatistiques() {
        ApiResponse<UserStatistiquesDto> response = new ApiResponse<>();
        response.setData(userService.getStatistiques());
        response.setMessage("Statistiques récupérées avec succès");
        return response;
    }

    // PUT /utilisateurs/{id}
    @PutMapping("/{id}")
    public ApiResponse<FindOneUserDto> update(
            @PathVariable Long id,
            @RequestBody @Valid UpdateUserDto dto) {
        ApiResponse<FindOneUserDto> response = new ApiResponse<>();
        response.setData(userService.update(id, dto));
        response.setMessage("Utilisateur mis à jour avec succès");
        return response;
    }

    // DELETE /utilisateurs/{id}
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        ApiResponse<Void> response = new ApiResponse<>();
        userService.delete(id);
        response.setMessage("Utilisateur supprimé avec succès");
        return response;
    }
}
