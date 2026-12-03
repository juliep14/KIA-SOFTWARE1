package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsUserAccount;
import edu.unicauca.concesionaria.Model.enums.EmployeeRole;
import edu.unicauca.concesionaria.Model.enums.PersonState;
import edu.unicauca.concesionaria.Repository.EmployeeRepository;
import edu.unicauca.concesionaria.Repository.UserAccountRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

@Service
public class InitialSetupService {

    private final JdbcTemplate jdbcTemplate;
    private final EmployeeRepository employeeRepository;
    private final UserAccountRepository userRepository;
    private final EmployeeService employeeService;
    private final AuthService authService;

    public InitialSetupService(
            JdbcTemplate jdbcTemplate,
            EmployeeRepository employeeRepository,
            UserAccountRepository userRepository,
            EmployeeService employeeService,
            AuthService authService) {

        this.jdbcTemplate = jdbcTemplate;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.employeeService = employeeService;
        this.authService = authService;
    }

    // Comprobar si todavía no existe ninguna cuenta
    public boolean opNeedsSetup() {

        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TBL_USER_ACCOUNT",
                Integer.class
        );

        return total != null && total == 0;
    }

    // Comprobar si existen empleados registrados en la base de datos
    public boolean opHasEmployees() {

        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TBL_EMPLOYEE",
                Integer.class
        );

        return total != null && total > 0;
    }

    // Comprobar si ya existe algún gerente registrado
    public boolean opManagerExists() {
        return employeeRepository.opManagerExists();
    }

    // Obtener el gerente activo actual, si existe
    public clsEmployee opGetActiveManager() {

        List<Integer> managerIds = jdbcTemplate.queryForList(
                "SELECT EMP_ID FROM TBL_EMPLOYEE " +
                "WHERE UPPER(EMP_ROLE) = 'MANAGER' AND LOWER(EMP_STATE) = 'active' " +
                "ORDER BY EMP_ID",
                Integer.class
        );

        if (managerIds.isEmpty()) {
            return null;
        }

        return employeeRepository.opGetEmployeeById(managerIds.get(0));
    }

    // Registrar al gerente en TBL_EMPLOYEE cuando aún no existe ninguno
    @Transactional
    public clsEmployee opRegisterFirstManagerEmployee(
            int employeeId,
            String name,
            String phone,
            double salary,
            Date hireDate) {

        if (!opNeedsSetup()) {
            throw new IllegalStateException(
                    "El sistema ya tiene cuentas registradas");
        }

        employeeService.opRegisterEmployee(
                employeeId,
                name,
                phone,
                salary,
                hireDate,
                EnumOptions.opValue(EmployeeRole.MANAGER),
                EnumOptions.opValue(PersonState.ACTIVE)
        );

        return employeeRepository.opGetEmployeeById(employeeId);
    }

    // Crear la primera cuenta del gerente
    @Transactional
    public void opCreateFirstManager(
            String username,
            String password) {

        // Bloquea el empleado gerente durante la inicialización
        List<Integer> managerIds = jdbcTemplate.queryForList(
                "SELECT EMP_ID FROM TBL_EMPLOYEE " +
                "WHERE UPPER(EMP_ROLE) = 'MANAGER' FOR UPDATE",
                Integer.class
        );

        if (managerIds.isEmpty()) {
            throw new IllegalStateException(
                    "Debe registrar un gerente activo antes de crear la primera cuenta");
        }

        // La configuración inicial solo se permite sin cuentas
        if (!opNeedsSetup()) {
            throw new IllegalStateException(
                    "El sistema ya tiene cuentas registradas");
        }

        clsEmployee manager =
                employeeRepository.opGetEmployeeById(managerIds.get(0));

        if (manager == null ||
                !manager.opIsManager() ||
                !"active".equalsIgnoreCase(manager.getAttState())) {

            throw new IllegalStateException(
                    "El gerente debe encontrarse activo");
        }

        if (username == null ||
                !username.trim().matches("[a-zA-Z0-9._-]{3,50}")) {

            throw new IllegalArgumentException(
                    "El usuario debe tener entre 3 y 50 caracteres");
        }

        String cleanUsername = username.trim();

        if (userRepository.opUsernameExists(cleanUsername)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya existe");
        }

        // BCrypt protege la contraseña
        String hash = authService.opEncryptPassword(password);

        clsUserAccount account = new clsUserAccount();

        account.setAttEmployeeId(manager.getAttEmployeeId());
        account.setAttUsername(cleanUsername);
        account.setAttPasswordHash(hash);
        account.setAttState("active");

        userRepository.opRegisterUser(account);
    }
}
