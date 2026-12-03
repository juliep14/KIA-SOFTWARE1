package edu.unicauca.concesionaria.Repository;

import edu.unicauca.concesionaria.Model.clsUserAccount;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserAccountRepository extends BaseRepository {

    private final JdbcTemplate attJdbcTemplate;

    public UserAccountRepository(JdbcTemplate prmJdbcTemplate) {
        this.attJdbcTemplate = prmJdbcTemplate;
    }

    // Buscar una cuenta por su nombre de usuario
    public clsUserAccount opGetUserByUsername(String prmUsername) {

        String sql = """
                SELECT USR_ID,
                       EMP_ID,
                       USR_USERNAME,
                       USR_PASSWORD_HASH,
                       USR_STATE
                FROM TBL_USER_ACCOUNT
                WHERE LOWER(USR_USERNAME) = LOWER(?)
                """;

        try {
            List<clsUserAccount> users = attJdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> {

                        clsUserAccount user = new clsUserAccount();

                        user.setAttUserId(rs.getInt("USR_ID"));
                        user.setAttEmployeeId(rs.getInt("EMP_ID"));
                        user.setAttUsername(rs.getString("USR_USERNAME"));
                        user.setAttPasswordHash(
                                rs.getString("USR_PASSWORD_HASH"));
                        user.setAttState(rs.getString("USR_STATE"));

                        return user;
                    },
                    prmUsername
            );

            return users.isEmpty() ? null : users.get(0);

        } catch (Exception e) {
            throw opWrap(e);
        }
    }

    // Comprobar si un nombre de usuario ya existe
    public boolean opUsernameExists(String prmUsername) {

        String sql = """
                SELECT COUNT(*)
                FROM TBL_USER_ACCOUNT
                WHERE LOWER(USR_USERNAME) = LOWER(?)
                """;

        try {
            Integer count = attJdbcTemplate.queryForObject(
                    sql,
                    Integer.class,
                    prmUsername
            );

            return count != null && count > 0;

        } catch (Exception e) {
            throw opWrap(e);
        }
    }

    // Registrar una nueva cuenta
    public void opRegisterUser(clsUserAccount prmUser) {

        String sql = """
                INSERT INTO TBL_USER_ACCOUNT
                    (EMP_ID, USR_USERNAME,
                     USR_PASSWORD_HASH, USR_STATE)
                VALUES (?, ?, ?, ?)
                """;

        try {
            attJdbcTemplate.update(
                    sql,
                    prmUser.getAttEmployeeId(),
                    prmUser.getAttUsername(),
                    prmUser.getAttPasswordHash(),
                    prmUser.getAttState()
            );

        } catch (Exception e) {
            throw opWrap(e);
        }
    }
}