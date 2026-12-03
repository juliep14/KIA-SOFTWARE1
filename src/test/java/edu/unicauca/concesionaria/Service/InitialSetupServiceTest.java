package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsManager;
import edu.unicauca.concesionaria.Model.clsUserAccount;
import edu.unicauca.concesionaria.Repository.EmployeeRepository;
import edu.unicauca.concesionaria.Repository.UserAccountRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Date;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InitialSetupServiceTest {

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserAccountRepository userRepository;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private AuthService authService;

    @InjectMocks
    private InitialSetupService initialSetupService;

    @Test
    @DisplayName("opHasEmployees retorna false cuando no hay empleados registrados")
    void testOpHasEmployees_WhenEmpty() {
        when(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TBL_EMPLOYEE", Integer.class))
                .thenReturn(0);

        assertFalse(initialSetupService.opHasEmployees());
    }

    @Test
    @DisplayName("opHasEmployees retorna true cuando hay empleados registrados")
    void testOpHasEmployees_WhenNotEmpty() {
        when(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TBL_EMPLOYEE", Integer.class))
                .thenReturn(2);

        assertTrue(initialSetupService.opHasEmployees());
    }

    @Test
    @DisplayName("opRegisterFirstManagerEmployee registra al gerente activo cuando no hay cuentas")
    void testOpRegisterFirstManagerEmployee_Success() {
        when(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TBL_USER_ACCOUNT", Integer.class))
                .thenReturn(0);

        clsManager manager = new clsManager();
        manager.setAttEmployeeId(10);
        manager.setAttName("Valeria Jaramillo");
        manager.setAttRole("manager");
        manager.setAttState("active");

        when(employeeRepository.opGetEmployeeById(10)).thenReturn(manager);

        Date hireDate = Date.valueOf("2026-01-10");
        clsEmployee result = initialSetupService.opRegisterFirstManagerEmployee(
                10, "Valeria Jaramillo", "3110001122", 8000000.0, hireDate
        );

        assertNotNull(result);
        assertEquals(10, result.getAttEmployeeId());
        verify(employeeService, times(1)).opRegisterEmployee(
                10, "Valeria Jaramillo", "3110001122", 8000000.0, hireDate, "manager", "active"
        );
    }

    @Test
    @DisplayName("opRegisterFirstManagerEmployee lanza error si ya existen cuentas")
    void testOpRegisterFirstManagerEmployee_WhenAccountsExist() {
        when(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TBL_USER_ACCOUNT", Integer.class))
                .thenReturn(1);

        assertThrows(IllegalStateException.class, () ->
                initialSetupService.opRegisterFirstManagerEmployee(
                        1, "Valeria", "3110001122", 8000000.0, Date.valueOf("2026-01-10")
                )
        );
        verifyNoInteractions(employeeService);
    }

    @Test
    @DisplayName("opCreateFirstManager crea la cuenta usando el ID real del gerente activo")
    void testOpCreateFirstManager_SuccessWithAnyManagerId() {
        when(jdbcTemplate.queryForList(
                contains("FROM TBL_EMPLOYEE"),
                eq(Integer.class)
        )).thenReturn(List.of(10));

        when(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM TBL_USER_ACCOUNT", Integer.class))
                .thenReturn(0);

        clsManager manager = new clsManager();
        manager.setAttEmployeeId(10);
        manager.setAttName("Valeria Jaramillo");
        manager.setAttRole("manager");
        manager.setAttState("active");

        when(employeeRepository.opGetEmployeeById(10)).thenReturn(manager);
        when(userRepository.opUsernameExists("valeria")).thenReturn(false);
        when(authService.opEncryptPassword("Secret1234")).thenReturn("$2a$10$hash");

        initialSetupService.opCreateFirstManager("valeria", "Secret1234");

        ArgumentCaptor<clsUserAccount> captor = ArgumentCaptor.forClass(clsUserAccount.class);
        verify(userRepository, times(1)).opRegisterUser(captor.capture());

        assertEquals(10, captor.getValue().getAttEmployeeId());
        assertEquals("valeria", captor.getValue().getAttUsername());
        assertEquals("active", captor.getValue().getAttState());
    }

    @Test
    @DisplayName("opCreateFirstManager falla si no existe gerente registrado")
    void testOpCreateFirstManager_NoManager() {
        when(jdbcTemplate.queryForList(
                contains("FROM TBL_EMPLOYEE"),
                eq(Integer.class)
        )).thenReturn(Collections.emptyList());

        assertThrows(IllegalStateException.class, () ->
                initialSetupService.opCreateFirstManager("valeria", "Secret1234")
        );
        verify(userRepository, never()).opRegisterUser(any());
    }
}
