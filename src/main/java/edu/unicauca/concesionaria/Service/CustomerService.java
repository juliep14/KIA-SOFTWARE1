package edu.unicauca.concesionaria.Service;

import edu.unicauca.concesionaria.Error.excDatabaseException;
import edu.unicauca.concesionaria.Error.excDuplicateDataException;
import edu.unicauca.concesionaria.Error.excNotFoundException;
import edu.unicauca.concesionaria.Model.EnumOptions;
import edu.unicauca.concesionaria.Model.enums.PersonState;
import edu.unicauca.concesionaria.Model.clsCustomer;
import edu.unicauca.concesionaria.Repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository attCustomerRepository;
    private HashMap<Integer, clsCustomer> attCustomers = new HashMap<>();

    public CustomerService(CustomerRepository prmCustomerRepository) {
        this.attCustomerRepository = prmCustomerRepository;
    }

    private clsCustomer opFetchFromDB(int prmId) {
        clsCustomer varCustomer;
        try {
            varCustomer = attCustomerRepository.opGetCustomerById(prmId);
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al obtener el cliente desde BD: ", e);
        }
        if (varCustomer == null) {
            throw new excNotFoundException("Cliente no encontrado");
        }
        return varCustomer;
    }

    private void opRefreshCache(int prmId) {
        attCustomers.remove(prmId);
        clsCustomer varFresh = opFetchFromDB(prmId);
        attCustomers.put(prmId, varFresh);
    }

    public void opRegisterCustomer(Integer prmId, String prmName, String prmEmail, String prmPhone, String prmState) {

        clsValidations.opValidateId(prmId);

        if (attCustomerRepository.opCustomerExist(prmId)) {
            throw new excDuplicateDataException("Cliente ya registrado");
        }

        clsValidations.opValidateName(prmName, 3, 50);
        clsValidations.opValidatePhone(prmPhone);
        if (prmEmail != null && !prmEmail.isBlank()) {
            clsValidations.opValidateEmail(prmEmail);
        }

        String varPhone = prmPhone.trim();
        if (attCustomerRepository.opPhoneExists(varPhone)) {
            throw new excDuplicateDataException("El teléfono ya está registrado para otro cliente");
        }

        String varStateValue = (prmState != null && !prmState.isBlank())
                ? prmState : EnumOptions.opValue(PersonState.ACTIVE);
        clsValidations.opValidateState(varStateValue);
        PersonState varState = EnumOptions.opFromValue(PersonState.class, varStateValue);

        clsCustomer varTemp = new clsCustomer();
        varTemp.setAttCustomerId(prmId);
        varTemp.setAttName(prmName.trim());
        varTemp.setAttEmail(prmEmail == null || prmEmail.isBlank() ? null : prmEmail.toLowerCase().trim());
        varTemp.setAttPhone(varPhone);
        varTemp.setAttState(EnumOptions.opValue(varState));

        try {
            attCustomerRepository.opRegisterCustomer(varTemp);
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al registrar cliente: ", e);
        }

        opRefreshCache(prmId);
    }

    public void opUpdateCustomer(int prmId, String prmName, String prmPhone, String prmEmail, String prmState) {
        clsValidations.opValidateId(prmId);

        if (!attCustomerRepository.opCustomerExist(prmId)) {
            throw new excNotFoundException("Cliente no encontrado");
        }

        if (prmName != null && !prmName.isBlank())
            clsValidations.opValidateName(prmName, 3, 50);
        if (prmPhone != null && !prmPhone.isBlank()) {
            clsValidations.opValidatePhone(prmPhone);
            if (attCustomerRepository.opPhoneExistsInOther(prmPhone.trim(), prmId)) {
                throw new excDuplicateDataException("El teléfono ya está registrado para otro cliente");
            }
        }
        if (prmEmail != null && !prmEmail.isBlank())
            clsValidations.opValidateEmail(prmEmail);
        if (prmState != null && !prmState.isBlank())
            clsValidations.opValidateState(prmState);

        clsCustomer varCustomer = opFetchFromDB(prmId);
        if (prmName != null && !prmName.isBlank())
            varCustomer.setAttName(prmName.trim());
        if (prmPhone != null && !prmPhone.isBlank())
            varCustomer.setAttPhone(prmPhone.trim());
        if (prmEmail != null)
            varCustomer.setAttEmail(prmEmail.isBlank() ? null : prmEmail.toLowerCase().trim());
        if (prmState != null && !prmState.isBlank())
            varCustomer.setAttState(EnumOptions.opValue(EnumOptions.opFromValue(PersonState.class, prmState)));

        try {
            attCustomerRepository.opUpdateCustomer(varCustomer);
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al actualizar cliente: ", e);
        }

        opRefreshCache(prmId);
    }

    public clsCustomer opGetCustomerById(int prmId) {
        clsValidations.opValidateId(prmId);

        clsCustomer varCustomer = attCustomers.get(prmId);
        if (varCustomer != null) {
            return varCustomer;
        }

        varCustomer = opFetchFromDB(prmId);
        attCustomers.put(prmId, varCustomer);
        return varCustomer;
    }

    public List<clsCustomer> opGetAllCustomers() {
        try {
            return attCustomerRepository.opGetAllCustomers();
        } catch (excDatabaseException e) {
            throw new excDatabaseException("Error al obtener clientes: ", e);
        }
    }
}
