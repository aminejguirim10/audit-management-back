package tn.enicarthage.auditmanagementback.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.enicarthage.auditmanagementback.dto.User.FindOneUserDto;
import tn.enicarthage.auditmanagementback.dto.User.UpdateUserDto;
import tn.enicarthage.auditmanagementback.dto.User.UserStatistiquesDto;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;
import tn.enicarthage.auditmanagementback.model.User;
import tn.enicarthage.auditmanagementback.repository.UserRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private UserService userService;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        userService = new UserService(userRepository);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void findAllShouldFilterByRoleAndDepartmentAndMapUsers() {
        when(userRepository.findByRoleAndDepartment(Role.AUDITEUR, Department.INFORMATIQUE)).thenReturn(List.of(
            user(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE),
            user(2L, "Sarra Ben Salah", "sarra.bensalah@enicar.ucar.tn", "51234567", null, Role.AUDITEUR, Department.INFORMATIQUE)
        ));

        List<FindOneUserDto> result = userService.findAll(Role.AUDITEUR, Department.INFORMATIQUE);

        assertEquals(List.of(
            new FindOneUserDto(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE),
            new FindOneUserDto(2L, "Sarra Ben Salah", "sarra.bensalah@enicar.ucar.tn", "51234567", null, Role.AUDITEUR, Department.INFORMATIQUE)
        ), result);

        verify(userRepository).findByRoleAndDepartment(Role.AUDITEUR, Department.INFORMATIQUE);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void findByIdShouldReturnMappedUserDto() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(
                user(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE)
        ));

        FindOneUserDto result = userService.findById(1L);

        assertEquals(new FindOneUserDto(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE), result);
    }

    @Test
    void findByEmailShouldReturnMappedUserDto() {
        when(userRepository.findByEmail("mohamed.amine.jguirim@enicar.ucar.tn")).thenReturn(Optional.of(
            user(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE)
        ));

        FindOneUserDto result = userService.findByEmail("mohamed.amine.jguirim@enicar.ucar.tn");

        assertEquals(new FindOneUserDto(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE), result);
    }

    @Test
    void updateShouldTrimValuesAndPersistChanges() {
        User existing = user(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE);
        UpdateUserDto dto = new UpdateUserDto("  Mohamed Amine Jguirim  ", null, "  https://cdn.enicar.ucar.tn/avatar.png  ");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FindOneUserDto result = userService.update(1L, dto);

        assertEquals(new FindOneUserDto(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "https://cdn.enicar.ucar.tn/avatar.png", Role.AUDITEUR, Department.INFORMATIQUE), result);
        assertEquals("Mohamed Amine Jguirim", existing.getName());
        assertEquals("https://cdn.enicar.ucar.tn/avatar.png", existing.getProfilePhotoUrl());
    }

    @Test
    void updateByEmailShouldNullifyBlankProfilePhotoUrl() {
        User existing = user(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", "photo-1", Role.AUDITEUR, Department.INFORMATIQUE);
        UpdateUserDto dto = new UpdateUserDto("  Mohamed Amine Jguirim  ", null, "   ");

        when(userRepository.findByEmail("mohamed.amine.jguirim@enicar.ucar.tn")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FindOneUserDto result = userService.updateByEmail("mohamed.amine.jguirim@enicar.ucar.tn", dto);

        assertEquals(new FindOneUserDto(1L, "Mohamed Amine Jguirim", "mohamed.amine.jguirim@enicar.ucar.tn", "20123456", null, Role.AUDITEUR, Department.INFORMATIQUE), result);
        assertEquals("Mohamed Amine Jguirim", existing.getName());
        assertNull(existing.getProfilePhotoUrl());
    }

    @Test
    void getStatistiquesShouldReturnCountsByRoleAndDepartment() {
        when(userRepository.count()).thenReturn(42L);
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(2L);
        when(userRepository.countByRole(Role.AUDITEUR)).thenReturn(8L);
        when(userRepository.countByRole(Role.AUDITE)).thenReturn(12L);
        when(userRepository.countByRole(Role.ETUDIANT)).thenReturn(20L);
        when(userRepository.countByDepartment(Department.INFORMATIQUE)).thenReturn(21L);
        when(userRepository.countByDepartment(Department.ELECTRIQUE)).thenReturn(11L);
        when(userRepository.countByDepartment(Department.INDUS)).thenReturn(10L);

        UserStatistiquesDto result = userService.getStatistiques();

        assertEquals(42L, result.totalUtilisateurs());
        assertEquals(Map.of(
                "ADMIN", 2L,
                "AUDITEUR", 8L,
                "AUDITE", 12L,
                "ETUDIANT", 20L
        ), result.parRole());
        assertEquals(Map.of(
                "INFORMATIQUE", 21L,
                "ELECTRIQUE", 11L,
                "INDUS", 10L
        ), result.parDepartement());
    }

    @Test
    void deleteShouldRemoveExistingUser() {
        when(userRepository.existsById(7L)).thenReturn(true);

        userService.delete(7L);

        verify(userRepository).deleteById(7L);
    }

    private User user(Long id, String name, String email, String phoneNumber, String profilePhotoUrl, Role role, Department department) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setProfilePhotoUrl(profilePhotoUrl);
        user.setRole(role);
        user.setDepartment(department);
        return user;
    }
}