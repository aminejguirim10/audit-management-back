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

    // LISTE AVEC FILTRES OPTIONNELS
    public List<FindOneUserDto> findAll(Role role, Department department) {
        if (role != null && department != null) {
            return userRepository.findByRoleAndDepartment(role, department)
                    .stream().map(this::toDto).toList();
        } else if (role != null) {
            return userRepository.findByRole(role)
                    .stream().map(this::toDto).toList();
        } else if (department != null) {
            return userRepository.findByDepartment(department)
                    .stream().map(this::toDto).toList();
        } else {
            return userRepository.findAll()
                    .stream().map(this::toDto).toList();
        }
    }

    // RECHERCHE PAR ID
    public FindOneUserDto findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return toDto(user);
    }

    // RECHERCHE PAR EMAIL
    public FindOneUserDto findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        return toDto(user);
    }

    // MISE À JOUR
    public FindOneUserDto update(Long id, UpdateUserDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        applyUpdates(user, dto);
        return toDto(userRepository.save(user));
    }

    // MISE À JOUR PAR EMAIL
    public FindOneUserDto updateByEmail(String email, UpdateUserDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email));
        applyUpdates(user, dto);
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
                user.getProfilePhotoUrl(),
                user.getRole(),
                user.getDepartment()
        );
    }

    private void applyUpdates(User user, UpdateUserDto dto) {
        if (dto.name() != null) {
            user.setName(dto.name().trim());
        }

        if (dto.phoneNumber() != null) {
            user.setPhoneNumber(dto.phoneNumber().trim());
        }

        if (dto.profilePhotoUrl() != null) {
            String photoUrl = dto.profilePhotoUrl().trim();
            user.setProfilePhotoUrl(photoUrl.isEmpty() ? null : photoUrl);
        }
    }
}