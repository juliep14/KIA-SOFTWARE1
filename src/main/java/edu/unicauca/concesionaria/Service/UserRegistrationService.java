
package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsUserAccount;
import edu.unicauca.concesionaria.Model.clsUserInvitation;

import edu.unicauca.concesionaria.Repository.EmployeeRepository;
import edu.unicauca.concesionaria.Repository.UserAccountRepository;
import edu.unicauca.concesionaria.Repository.UserInvitationRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class UserRegistrationService {

    private final UserInvitationRepository invitationRepository;
    private final UserAccountRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final AuthService authService;
    private final JdbcTemplate jdbcTemplate;

    private final SecureRandom secureRandom = new SecureRandom();

    public UserRegistrationService(
            UserInvitationRepository invitationRepository,
            UserAccountRepository userRepository,
            EmployeeRepository employeeRepository,
            AuthService authService,
            JdbcTemplate jdbcTemplate) {

        this.invitationRepository = invitationRepository;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.authService = authService;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Generar la huella SHA-256 de una invitación
    private String opHashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "No fue posible generar el código seguro", e);
        }
    }

    // El gerente autoriza el registro de un empleado
    @Transactional
    public String opGenerateInvitation(int employeeId) {

        int managerAccountId =
                authService.opGetAuthenticatedManagerAccountId();

        clsEmployee employee =
                employeeRepository.opGetEmployeeById(employeeId);

        if (employee == null) {
            throw new IllegalArgumentException(
                    "El empleado no existe");
        }

        if (!"active".equalsIgnoreCase(employee.getAttState())) {
            throw new IllegalArgumentException(
                    "El empleado no está activo");
        }

        if (!employee.opIsSeller()) {
            throw new IllegalArgumentException(
                    "Por ahora solo se autorizan vendedores");
        }

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TBL_USER_ACCOUNT WHERE EMP_ID = ?",
                Integer.class,
                employeeId
        );

        if (count != null && count > 0) {
            throw new IllegalArgumentException(
                    "Este empleado ya tiene una cuenta");
        }

        // Invalidar invitaciones anteriores aún no utilizadas
        jdbcTemplate.update("""
                UPDATE TBL_USER_INVITATION
                SET INV_USED_AT = SYSTIMESTAMP
                WHERE EMP_ID = ?
                  AND INV_USED_AT IS NULL
                """, employeeId);

        // Crear un código aleatorio seguro
        byte[] randomBytes = new byte[24];
        secureRandom.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String tokenHash = opHashToken(token);

        invitationRepository.opCreateInvitation(
                employeeId,
                tokenHash,
                managerAccountId
        );

        // El código original se entrega al gerente una sola vez
        return token;
    }

    // El vendedor utiliza la invitación para crear su cuenta
    @Transactional
    public void opRegisterWithInvitation(
            String token,
            String username,
            String password) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "Ingrese el código de invitación");
        }

        if (username == null ||
                !username.trim().matches("[a-zA-Z0-9._-]{3,50}")) {
            throw new IllegalArgumentException(
                    "El usuario debe tener entre 3 y 50 caracteres");
        }

        username = username.trim();

        if (userRepository.opUsernameExists(username)) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado");
        }

        // Buscar el código autorizado
        String tokenHash = opHashToken(token.trim());

        clsUserInvitation invitation =
                invitationRepository.opFindByTokenHash(tokenHash);

        if (invitation == null) {
            throw new IllegalArgumentException(
                    "Código de invitación inválido");
        }

        // Bloquear la invitación de forma atómica
        // Si el registro falla, la transacción se revierte
        boolean marked = invitationRepository.opMarkAsUsed(
                invitation.getAttInvitationId());

        if (!marked) {
            throw new IllegalArgumentException(
                    "La invitación venció o ya fue utilizada");
        }

        clsEmployee employee =
                employeeRepository.opGetEmployeeById(
                        invitation.getAttEmployeeId());

        if (employee == null ||
                !"active".equalsIgnoreCase(employee.getAttState()) ||
                !employee.opIsSeller()) {
            throw new IllegalArgumentException(
                    "El empleado no está autorizado");
        }

        Integer existingAccount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM TBL_USER_ACCOUNT WHERE EMP_ID = ?",
                Integer.class,
                employee.getAttEmployeeId()
        );

        if (existingAccount != null && existingAccount > 0) {
            throw new IllegalArgumentException(
                    "El empleado ya tiene una cuenta");
        }

        String passwordHash =
                authService.opEncryptPassword(password);

        clsUserAccount account = new clsUserAccount();

        account.setAttEmployeeId(employee.getAttEmployeeId());
        account.setAttUsername(username);
        account.setAttPasswordHash(passwordHash);
        account.setAttState("active");

        // Crear la cuenta en Oracle
        userRepository.opRegisterUser(account);
    }
}
