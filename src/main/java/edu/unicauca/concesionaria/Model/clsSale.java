package edu.unicauca.concesionaria.Model;

import lombok.Data;

import java.util.Date;

@Data
public class clsSale {

    private int attSaleId;
    private clsCustomer attCustomer;
    private clsEmployee attEmployee;
    private clsVehicle attVehicle;

    private String attType;
    private String attStatus;
    private double attPrice;
    private Date attDateStart;
    private Date attDateEnd;
}