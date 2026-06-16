package fatec.les.livraria.dao.client;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.client.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    private AddressDAO addressDAO = new AddressDAO();
    private CreditCardDAO cardDAO = new CreditCardDAO();

    public int save(Client client) throws Exception {
        String sql = "INSERT INTO clients (client_code, gender, name, birth_date, cpf, phone_type, " +
                "phone_ddd, phone_number, email, password_hash, status, ranking) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, client.getClientCode());
            stmt.setString(2, client.getGender());
            stmt.setString(3, client.getName());
            stmt.setDate(4, Date.valueOf(client.getBirthDate()));
            stmt.setString(5, client.getCpf());
            stmt.setString(6, client.getPhoneType());
            stmt.setString(7, client.getPhoneDDD());
            stmt.setString(8, client.getPhoneNumber());
            stmt.setString(9, client.getEmail());
            stmt.setString(10, client.getPasswordHash());
            stmt.setBoolean(11, client.isStatus());
            stmt.setInt(12, client.getRanking());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public void update(Client client) throws Exception {
        String sql = "UPDATE clients SET gender=?, name=?, birth_date=?, phone_type=?, phone_ddd=?, " +
                "phone_number=?, email=?, ranking=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, client.getGender());
            stmt.setString(2, client.getName());
            stmt.setDate(3, Date.valueOf(client.getBirthDate()));
            stmt.setString(4, client.getPhoneType());
            stmt.setString(5, client.getPhoneDDD());
            stmt.setString(6, client.getPhoneNumber());
            stmt.setString(7, client.getEmail());
            stmt.setInt(8, client.getRanking());
            stmt.setInt(9, client.getId());
            stmt.executeUpdate();
        }
    }

    public void updateStatus(int id, boolean status) throws Exception {
        String sql = "UPDATE clients SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, status);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    public void updatePassword(int id, String newPasswordHash) throws Exception {
        String sql = "UPDATE clients SET password_hash = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newPasswordHash);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    public List<Client> listAll() throws Exception {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Client c = mapResultSetToClient(rs);

                c.setAddresses(addressDAO.findByClientId(c.getId()));
                c.setCards(cardDAO.findByClientId(c.getId()));

                clients.add(c);
            }
        }
        return clients;
    }

    public Client findById(int id) throws Exception {
        String sql = "SELECT * FROM clients WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Client c = mapResultSetToClient(rs);

                    c.setAddresses(addressDAO.findByClientId(c.getId()));
                    c.setCards(cardDAO.findByClientId(c.getId()));

                    return c;
                }
            }
        }
        return null;
    }

    public List<Client> findByFilter(String filter) throws Exception {
        List<Client> clients = new ArrayList<>();

        String sql = "SELECT * FROM clients WHERE name LIKE ? " +
                "OR cpf LIKE ? " +
                "OR email LIKE ? " +
                "OR client_code LIKE ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String partialFilter = "%" + filter + "%";

            stmt.setString(1, partialFilter);
            stmt.setString(2, partialFilter);
            stmt.setString(3, partialFilter);
            stmt.setString(4, partialFilter);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    clients.add(mapResultSetToClient(rs));
                }
            }
        }
        return clients;
    }

    public void updateRanking(int id, int newRanking) throws Exception {
        String sql = "UPDATE clients SET ranking = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newRanking);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setClientCode(rs.getString("client_code"));
        c.setGender(rs.getString("gender"));
        c.setName(rs.getString("name"));
        c.setBirthDate(rs.getDate("birth_date").toLocalDate());
        c.setCpf(rs.getString("cpf"));
        c.setPhoneType(rs.getString("phone_type"));
        c.setPhoneDDD(rs.getString("phone_ddd"));
        c.setPhoneNumber(rs.getString("phone_number"));
        c.setEmail(rs.getString("email"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setRanking(rs.getInt("ranking"));
        c.setStatus(rs.getBoolean("status"));
        return c;
    }
}