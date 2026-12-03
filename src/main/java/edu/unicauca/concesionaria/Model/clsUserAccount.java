package edu.unicauca.concesionaria.Model;

import lombok.Data;

@Data
public class clsUserAccount {

    private int attUserId;
    private int attEmployeeId;
    private String attUsername;
    private String attPasswordHash;
    private String attState;

}