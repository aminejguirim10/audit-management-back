package tn.enicarthage.auditmanagementback.service.unit;

// TU-F-11 : Statistiques utilisateurs par role et departement. Responsable : Wiem
// ADAPTER : User, Role, Department, UserStatsDto (getters des comptages)

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.enicarthage.auditmanagementback.dto.User.UserStatistiquesDto;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.repository.UserRepository;
import tn.enicarthage.auditmanagementback.service.UserService;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks UserService userService;

    @Test
    @DisplayName("TU-F-11 - Comptages exacts par role et par departement")
    void getStatistiques() {
        when(userRepository.count()).thenReturn(5L);
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);
        when(userRepository.countByRole(Role.AUDITEUR)).thenReturn(1L);
        when(userRepository.countByRole(Role.AUDITE)).thenReturn(1L);
        when(userRepository.countByRole(Role.ETUDIANT)).thenReturn(2L);
        when(userRepository.countByDepartment(Department.INFORMATIQUE)).thenReturn(4L);
        when(userRepository.countByDepartment(Department.ELECTRIQUE)).thenReturn(1L);
        when(userRepository.countByDepartment(Department.INDUS)).thenReturn(0L);

        UserStatistiquesDto stats = userService.getStatistiques();

        assertEquals(5L, stats.totalUtilisateurs());
        assertEquals(1L, stats.parRole().get("ADMIN"));
        assertEquals(1L, stats.parRole().get("AUDITEUR"));
        assertEquals(1L, stats.parRole().get("AUDITE"));
        assertEquals(2L, stats.parRole().get("ETUDIANT"));
        assertEquals(4L, stats.parDepartement().get("INFORMATIQUE"));
        assertEquals(1L, stats.parDepartement().get("ELECTRIQUE"));
    }
}
