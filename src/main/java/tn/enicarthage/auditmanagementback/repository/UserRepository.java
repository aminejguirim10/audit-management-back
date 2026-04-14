package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // Filtres
    List<User> findByRole(Role role);
    List<User> findByDepartment(Department department);
    List<User> findByRoleAndDepartment(Role role, Department department);

    // Statistiques
    long countByRole(Role role);
    long countByDepartment(Department department);
}