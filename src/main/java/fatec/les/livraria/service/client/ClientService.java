package fatec.les.livraria.service.client;

import fatec.les.livraria.dao.client.ClientDAO;
import fatec.les.livraria.dao.client.AddressDAO;
import fatec.les.livraria.model.client.Client;
import fatec.les.livraria.model.client.Address;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class ClientService {

    private ClientDAO clientDAO = new ClientDAO();
    private AddressDAO addressDAO = new AddressDAO();

    public void register(Client client, Address address, String passwordConfirmation) throws Exception {
        String generatedCode = generateClientCode();
        client.setClientCode(generatedCode);

        validateClientData(client);

        if (!client.getPasswordHash().equals(passwordConfirmation)) {
            throw new Exception("Passwords do not match.");
        }
        validateStrongPassword(client.getPasswordHash());

        client.setPasswordHash(encryptPassword(client.getPasswordHash()));

        client.setStatus(true);
        client.setRanking(0);

        int clientId = clientDAO.save(client);

        address.setClientId(clientId);
        addressDAO.save(address);
    }

    public void update(Client client) throws Exception {
        validateClientData(client);
        clientDAO.update(client);
    }

    public void updatePassword(int id, String newPassword, String confirmation) throws Exception {
        if (!newPassword.equals(confirmation)) throw new Exception("Passwords do not match.");
        validateStrongPassword(newPassword);
        clientDAO.updatePassword(id, encryptPassword(newPassword));
    }

    public void updateStatus(int id, boolean status) throws Exception {
        clientDAO.updateStatus(id, status);
    }

    public List<Client> findByFilter(String filter) throws Exception {
        if (filter == null || filter.trim().isEmpty()) {
            return clientDAO.listAll();
        }
        return clientDAO.findByFilter(filter);
    }

    private void validateClientData(Client client) throws Exception {
        if (client.getName() == null || client.getName().trim().length() < 2 || client.getName().trim().length() > 50) {
            throw new Exception("Name must be between 2 and 50 characters.");
        }

        String cleanCpf = client.getCpf().replaceAll("\\D", "");
        if (cleanCpf.length() != 11) {
            throw new Exception("CPF must have 11 numeric digits.");
        }
        client.setCpf(cleanCpf);

        if (client.getBirthDate() == null) {
            throw new Exception("Birth date is mandatory.");
        }
        if (client.getBirthDate().isAfter(LocalDate.now())) {
            throw new Exception("Birth date cannot be in the future.");
        }

        if (client.getGender() == null || client.getGender().trim().isEmpty()) {
            throw new Exception("Gender selection is mandatory.");
        }

        if (client.getEmail() == null || !client.getEmail().matches("^\\S+@\\S+\\.\\S+$")) {
            throw new Exception("Invalid e-mail format.");
        }

        if (client.getPhoneDDD() == null || !client.getPhoneDDD().matches("^\\d{2}$")) {
            throw new Exception("Invalid DDD (2 digits).");
        }

        String phoneNum = client.getPhoneNumber().trim();
        if ("telefone".equalsIgnoreCase(client.getPhoneType()) && !phoneNum.matches("^\\d{8}$")) {
            throw new Exception("Landline must have 8 digits.");
        }
        if ("celular".equalsIgnoreCase(client.getPhoneType()) && !phoneNum.matches("^\\d{9}$")) {
            throw new Exception("Mobile phone must have 9 digits.");
        }
    }

    private void validateStrongPassword(String password) throws Exception {
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[\\W_]).{8,}$";
        if (!password.matches(passwordRegex)) {
            throw new Exception("Password must have at least 8 characters, including uppercase, lowercase, and a special character.");
        }
    }

    private String encryptPassword(String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.encode(password);
    }

    public Client findById(int id) throws Exception {
        return clientDAO.findById(id);
    }

    private String generateClientCode() {
        int randomNum = (int) (1000 + Math.random() * 9000);
        return "CLI-2026-" + randomNum;
    }

}