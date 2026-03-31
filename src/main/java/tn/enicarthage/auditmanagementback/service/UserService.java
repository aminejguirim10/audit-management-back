package tn.enicarthage.auditmanagementback.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.enicarthage.auditmanagementback.dto.User.FindOneUserDto;
import tn.enicarthage.auditmanagementback.dto.User.UpdateUserDto;
import tn.enicarthage.auditmanagementback.dto.User.UserStatistiquesDto;
import tn.enicarthage.auditmanagementback.exception.UserNotFoundException;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.UserRepository;

import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // LISTE DE TOUS LES UTILISATEURS
    public List<FindOneUserDto> findAll() {
        return userRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    // FILTRER PAR RÔLE
    public List<FindOneUserDto> findByRole(Role role) {
        return userRepository.findByRole(role)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // FILTRER PAR DÉPARTEMENT
    public List<FindOneUserDto> findByDepartement(Department department) {
        return userRepository.findByDepartment(department)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // FILTRER PAR RÔLE ET DÉPARTEMENT
    public List<FindOneUserDto> findByRoleAndDepartement(Role role, Department department) {
        return userRepository.findByRoleAndDepartment(role, department)
                .stream()
                .map(this::toDto)
                .toList();
    }

    // RECHERCHE PAR ID
    public FindOneUserDto findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return toDto(user);
    }

    // MISE À JOUR
    // MISE À JOUR
    public FindOneUserDto update(Long id, UpdateUserDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (dto.name() != null) user.setName(dto.name());
        if (dto.phoneNumber() != null) user.setPhoneNumber(dto.phoneNumber());

        return toDto(userRepository.save(user));
    }
    // SUPPRESSION
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    // STATISTIQUES
    public UserStatistiquesDto getStatistiques() {
        long total = userRepository.count();

        Map<String, Long> parRole = Map.of(
                "ADMIN", userRepository.countByRole(Role.ADMIN),
                "AUDITEUR", userRepository.countByRole(Role.AUDITEUR),
                "AUDITE", userRepository.countByRole(Role.AUDITE),
                "ETUDIANT", userRepository.countByRole(Role.ETUDIANT)
        );

        Map<String, Long> parDepartement = Map.of(
                "INFORMATIQUE", userRepository.countByDepartment(Department.INFORMATIQUE),
                "ELECTRIQUE", userRepository.countByDepartment(Department.ELECTRIQUE),
                "INDUS", userRepository.countByDepartment(Department.INDUS)
        );

        return new UserStatistiquesDto(total, parRole, parDepartement);
    }

    // CONVERSION ENTITÉ → DTO
    private FindOneUserDto toDto(User user) {
        return new FindOneUserDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole(),
                user.getDepartment()
        );
    }
}