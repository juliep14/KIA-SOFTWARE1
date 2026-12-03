
package edu.unicauca.concesionaria.Model;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class clsUserInvitation {

    private int attInvitationId;
    private int attEmployeeId;
    private String attTokenHash;
    private int attCreatedBy;

    private LocalDateTime attCreatedAt;
    private LocalDateTime attExpiresAt;
    private LocalDateTime attUsedAt;
}
