package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Model.clsSalesGoal;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MySalesGoalService {

    private final AuthService authService;
    private final SalesGoalService salesGoalService;

    public MySalesGoalService(
            AuthService authService,
            SalesGoalService salesGoalService) {

        this.authService = authService;
        this.salesGoalService = salesGoalService;
    }

    // Consultar solo las metas del vendedor autenticado
    public List<clsSalesGoal> opGetMySalesGoals() {

        int employeeId =
                authService.opGetAuthenticatedSellerEmployeeId();

        return salesGoalService.opGetSalesGoalsByEmployee(
                employeeId);
    }
}