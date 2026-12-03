
package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsUserAccount;
import edu.unicauca.concesionaria.Repository.EmployeeRepository;
import edu.unicauca.concesionaria.Repository.UserAccountRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserAccountRepository userRepository;
    private final EmployeeRepository employeeRepository;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();
    
    private Integer currentUserAccountId = null;
    private Integer currentEmployeeId = null;

    public AuthService(
            UserAccountRepository userRepository,
            EmployeeRepository employeeRepository) {

        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
    }


    // Validar usuario y contraseña
    public clsEmployee opLogin(String username, String password) {
        
        opClearSession();
        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            return null;
        }

        // 1. Buscar la cuenta por nombre de usuario
        clsUserAccount account =
                userRepository.opGetUserByUsername(
                        username.trim());

        if (account == null) {
            return null;
        }

        // 2. Verificar que la cuenta esté activa
        if (!"active".equalsIgnoreCase(account.getAttState())) {
            return null;
        }

        // 3. Comprobar la contraseña
        String passwordHash = account.getAttPasswordHash();

        if (passwordHash == null ||
                !encoder.matches(password, passwordHash)) {
            return null;
        }

        // 4. Buscar el empleado relacionado
        clsEmployee employee =
                employeeRepository.opGetEmployeeById(
                        account.getAttEmployeeId());

        if (employee == null) {
            return null;
        }

        // 5. Verificar que el empleado esté activo
        if (!"active".equalsIgnoreCase(employee.getAttState())) {
            return null;
        }

        // 6. Comprobar que tenga un rol permitido
        if (!employee.opIsManager() && !employee.opIsSeller()) {
            return null;
        }

        currentUserAccountId = account.getAttUserId();
        currentEmployeeId = employee.getAttEmployeeId();
        // 7. Devolver el empleado autenticado
        return employee;
    }

    // Generar un hash para almacenar una contraseña
    public String opEncryptPassword(String password) {

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres");
        }

        if (password.getBytes(
                java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                    "La contraseña es demasiado larga para BCrypt");
        }

        return encoder.encode(password);
    }
    // Obtener la cuenta del gerente autenticado
        public int opGetAuthenticatedManagerAccountId() {

            if (currentUserAccountId == null ||
                    currentEmployeeId == null) {
                throw new SecurityException(
                        "Debe iniciar sesión");
            }

            clsEmployee employee =
                    employeeRepository.opGetEmployeeById(
                            currentEmployeeId);

            if (employee == null ||
                    !"active".equalsIgnoreCase(employee.getAttState()) ||
                    !employee.opIsManager()) {

                throw new SecurityException(
                        "Solo un gerente activo puede autorizar usuarios");
            }

            return currentUserAccountId;
        }

        // Cerrar la sesión actual
        public void opClearSession() {
            currentUserAccountId = null;
            currentEmployeeId = null;
        }
        // Obtener el ID del vendedor autenticado
    public int opGetAuthenticatedSellerEmployeeId() {

            if (currentEmployeeId == null ||
                    currentUserAccountId == null) {

                throw new SecurityException(
                        "Debe iniciar sesión para consultar sus metas");
            }

            clsEmployee employee =
                    employeeRepository.opGetEmployeeById(
                            currentEmployeeId);

            if (employee == null ||
                    !"active".equalsIgnoreCase(employee.getAttState()) ||
                    !employee.opIsSeller()) {

                throw new SecurityException(
                        "No tiene permiso para consultar esta información");
            }

            return employee.getAttEmployeeId();
        }
}
