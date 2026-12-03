
package edu.unicauca.concesionaria;

import edu.unicauca.concesionaria.Model.clsEmployee;
import edu.unicauca.concesionaria.Model.clsUserAccount;
import edu.unicauca.concesionaria.Repository.EmployeeRepository;
import edu.unicauca.concesionaria.Repository.UserAccountRepository;
import edu.unicauca.concesionaria.Service.AuthService;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import java.util.Arrays;

public class InicializarGerente {

    public static void main(String[] args) {

        try (ConfigurableApplicationContext context =
                new SpringApplicationBuilder(ConcesionariaApplication.class)
                        .web(WebApplicationType.NONE)
                        .headless(false)
                        .run(args)) {

            JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);

            Integer total = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM TBL_USER_ACCOUNT",
                    Integer.class
            );

            if (total == null || total != 0) {
                JOptionPane.showMessageDialog(null,
                        "Ya existen cuentas. Inicialización bloqueada.");
                return;
            }

            EmployeeRepository employeeRepository =
                    context.getBean(EmployeeRepository.class);

            clsEmployee gerente =
                    employeeRepository.opGetEmployeeById(1);

            if (gerente == null
                    || !gerente.opIsManager()
                    || !"active".equalsIgnoreCase(gerente.getAttState())) {

                JOptionPane.showMessageDialog(null,
                        "El empleado 1 no es un gerente activo.");
                return;
            }

            String username = JOptionPane.showInputDialog(
                    null, "Nombre de usuario del gerente:", "valeria"
            );

            if (username == null) return;

            username = username.trim();

            if (!username.matches("[a-zA-Z0-9._-]{3,50}")) {
                JOptionPane.showMessageDialog(null,
                        "Usuario inválido: use de 3 a 50 caracteres.");
                return;
            }

            JPasswordField passwordField = new JPasswordField();

            int option = JOptionPane.showConfirmDialog(
                    null,
                    passwordField,
                    "Crear contraseña del gerente",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (option != JOptionPane.OK_OPTION) return;

            char[] passwordChars = passwordField.getPassword();

            try {
                String password = new String(passwordChars);

                AuthService authService =
                        context.getBean(AuthService.class);

                String hash = authService.opEncryptPassword(password);

                clsUserAccount account = new clsUserAccount();

                account.setAttEmployeeId(gerente.getAttEmployeeId());
                account.setAttUsername(username);
                account.setAttPasswordHash(hash);
                account.setAttState("active");

                UserAccountRepository userRepository =
                        context.getBean(UserAccountRepository.class);

                userRepository.opRegisterUser(account);

                JOptionPane.showMessageDialog(null,
                        "Cuenta del gerente creada correctamente.");

            } finally {
                Arrays.fill(passwordChars, '\0');
                passwordField.setText("");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo crear la cuenta: " + e.getMessage());
        }
    }
}
