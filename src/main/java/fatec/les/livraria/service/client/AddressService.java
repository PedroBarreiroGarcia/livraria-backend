package fatec.les.livraria.service.client;

import fatec.les.livraria.dao.client.AddressDAO;
import fatec.les.livraria.model.client.Address;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    private AddressDAO addressDAO = new AddressDAO();

    public void add(Address address) throws Exception {
        validateAddressData(address);

        if (address.getZipCode() != null) {
            address.setZipCode(address.getZipCode().replaceAll("\\D", ""));
        }

        addressDAO.save(address);
    }

    public void update(Address address) throws Exception {
        validateAddressData(address);
        addressDAO.update(address);
    }

    public void delete(int addressId, int clientId) throws Exception {
        List<Address> allAddresses = addressDAO.findByClientId(clientId);
        Address toDelete = addressDAO.findById(addressId);

        if (toDelete == null) throw new Exception("Address not found.");

        boolean isLastBilling = toDelete.isBillingAddress() &&
                allAddresses.stream().filter(Address::isBillingAddress).count() <= 1;

        boolean isLastShipping = toDelete.isShippingAddress() &&
                allAddresses.stream().filter(Address::isShippingAddress).count() <= 1;

        if (isLastBilling || isLastShipping) {
            throw new Exception("Cannot delete the last remaining billing or shipping address.");
        }

        addressDAO.delete(addressId);
    }

    public List<Address> listByClientId(int clientId) throws Exception {
        return addressDAO.findByClientId(clientId);
    }

    public Address findById(int id) throws Exception {
        return addressDAO.findById(id);
    }

    private void validateAddressData(Address addr) throws Exception {
        if (addr.getAddressName() == null || addr.getAddressName().trim().length() < 3 || addr.getAddressName().trim().length() > 30) {
            throw new Exception("Address name must be between 3 and 30 characters.");
        }
        if (isNullOrEmpty(addr.getResidenceType())) throw new Exception("Residence type is mandatory.");
        if (isNullOrEmpty(addr.getStreetType())) throw new Exception("Street type is mandatory.");
        if (isNullOrEmpty(addr.getNeighborhood())) throw new Exception("Neighborhood is mandatory.");
        if (isNullOrEmpty(addr.getCity())) throw new Exception("City is mandatory.");
        if (isNullOrEmpty(addr.getState())) throw new Exception("State is mandatory.");
        if (isNullOrEmpty(addr.getCountry())) throw new Exception("Country is mandatory.");

        if (addr.getStreetName() == null || addr.getStreetName().trim().length() < 2) {
            throw new Exception("Street name must have at least 2 characters.");
        }

        if (addr.getNumber() == null || !addr.getNumber().matches("^\\d+$")) {
            throw new Exception("Number must contain only digits.");
        }

        String cleanZip = addr.getZipCode().replaceAll("\\D", "");
        if (cleanZip.length() != 8) {
            throw new Exception("ZIP code must contain 8 digits.");
        }

        if (!addr.isBillingAddress() && !addr.isShippingAddress()) {
            throw new Exception("Address must be defined as Billing, Shipping, or both.");
        }
    }

    private boolean isNullOrEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}