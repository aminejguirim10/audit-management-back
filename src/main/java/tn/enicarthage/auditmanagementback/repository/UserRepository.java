package tn.enicarthage.auditmanagementback.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    @Query("select u.id from User u where u.email = :email")
    Optional<Long> findIdByEmail(@Param("email") String email);

    boolean existsByEmail(String email);

    // Filtres
    List<User> findByRole(Role role);
    List<User> findByDepartment(Department department);
    List<User> findByRoleAndDepartment(Role role, Department department);

    // Statistiques
    long countByRole(Role role);
    long countByDepartment(Department department);
}