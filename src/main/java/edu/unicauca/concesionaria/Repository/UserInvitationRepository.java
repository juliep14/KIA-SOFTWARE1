
package edu.unicauca.concesionaria.Repository;

import edu.unicauca.concesionaria.Model.clsUserInvitation;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class UserInvitationRepository extends BaseRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserInvitationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Guardar una invitación
    public void opCreateInvitation(
            int employeeId,
            String tokenHash,
            int createdBy) {

        String sql = """
                INSERT INTO TBL_USER_INVITATION
                (EMP_ID, INV_TOKEN_HASH, INV_CREATED_BY,
                 INV_EXPIRES_AT)
                VALUES (?, ?, ?,
                        SYSTIMESTAMP + INTERVAL '30' MINUTE)
                """;

        try {
            jdbcTemplate.update(
                    sql,
                    employeeId,
                    tokenHash,
                    createdBy
            );
        } catch (Exception e) {
            throw opWrap(e);
        }
    }

    // Buscar una invitación mediante su hash
    public clsUserInvitation opFindByTokenHash(
            String tokenHash) {

        String sql = """
                SELECT INV_ID, EMP_ID, INV_TOKEN_HASH,
                       INV_CREATED_BY, INV_CREATED_AT,
                       INV_EXPIRES_AT, INV_USED_AT
                FROM TBL_USER_INVITATION
                WHERE INV_TOKEN_HASH = ?
                """;

        try {
            List<clsUserInvitation> invitations =
                    jdbcTemplate.query(
                        sql,
                        (rs, rowNum) -> {

                            clsUserInvitation invitation =
                                    new clsUserInvitation();

                            invitation.setAttInvitationId(
                                    rs.getInt("INV_ID"));

                            invitation.setAttEmployeeId(
                                    rs.getInt("EMP_ID"));

                            invitation.setAttTokenHash(
                                    rs.getString("INV_TOKEN_HASH"));

                            invitation.setAttCreatedBy(
                                    rs.getInt("INV_CREATED_BY"));

                            invitation.setAttCreatedAt(
                                    rs.getTimestamp("INV_CREATED_AT")
                                      .toLocalDateTime());

                            invitation.setAttExpiresAt(
                                    rs.getTimestamp("INV_EXPIRES_AT")
                                      .toLocalDateTime());

                            Timestamp usedAt =
                                    rs.getTimestamp("INV_USED_AT");

                            if (usedAt != null) {
                                invitation.setAttUsedAt(
                                        usedAt.toLocalDateTime());
                            }

                            return invitation;
                        },
                        tokenHash
                    );

            return invitations.isEmpty()
                    ? null : invitations.get(0);

        } catch (Exception e) {
            throw opWrap(e);
        }
    }

    // Marcar una invitación como utilizada
    public boolean opMarkAsUsed(int invitationId) {

        String sql = """
                UPDATE TBL_USER_INVITATION
                SET INV_USED_AT = SYSTIMESTAMP
                WHERE INV_ID = ?
                  AND INV_USED_AT IS NULL
                  AND INV_EXPIRES_AT > SYSTIMESTAMP
                """;

        try {
            int updated = jdbcTemplate.update(
                    sql, invitationId);

            return updated == 1;

        } catch (Exception e) {
            throw opWrap(e);
        }
    }
}