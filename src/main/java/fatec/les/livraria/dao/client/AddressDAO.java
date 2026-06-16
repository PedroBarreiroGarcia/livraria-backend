package fatec.les.livraria.dao.client;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.client.Address;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AddressDAO {

    public void save(Address addr) throws Exception {
        String sql = "INSERT INTO addresses (client_id, address_name, residence_type, street_type, street_name, " +
                "number, neighborhood, zip_code, city, state, country, observations, is_billing_address, is_shipping_address) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, addr.getClientId());
            stmt.setString(2, addr.getAddressName());
            stmt.setString(3, addr.getResidenceType());
            stmt.setString(4, addr.getStreetType());
            stmt.setString(5, addr.getStreetName());
            stmt.setString(6, addr.getNumber());
            stmt.setString(7, addr.getNeighborhood());
            stmt.setString(8, addr.getZipCode());
            stmt.setString(9, addr.getCity());
            stmt.setString(10, addr.getState());
            stmt.setString(11, addr.getCountry());
            stmt.setString(12, addr.getObservations());
            stmt.setBoolean(13, addr.isBillingAddress());
            stmt.setBoolean(14, addr.isShippingAddress());

            stmt.executeUpdate();
        }
    }

    public List<Address> findByClientId(int clientId) throws Exception {
        List<Address> addresses = new ArrayList<>();
        String sql = "SELECT * FROM addresses WHERE client_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    addresses.add(mapResultSetToAddress(rs));
                }
            }
        }
        return addresses;
    }

    public Address findById(int id) throws Exception {
        String sql = "SELECT * FROM addresses WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAddress(rs);
                }
            }
        }
        return null;
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM addresses WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public void update(Address addr) throws Exception {
        String sql = "UPDATE addresses SET address_name=?, residence_type=?, street_type=?, street_name=?, " +
                "number=?, neighborhood=?, zip_code=?, city=?, state=?, country=?, observations=?, " +
                "is_billing_address=?, is_shipping_address=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, addr.getAddressName());
            stmt.setString(2, addr.getResidenceType());
            stmt.setString(3, addr.getStreetType());
            stmt.setString(4, addr.getStreetName());
            stmt.setString(5, addr.getNumber());
            stmt.setString(6, addr.getNeighborhood());
            stmt.setString(7, addr.getZipCode());
            stmt.setString(8, addr.getCity());
            stmt.setString(9, addr.getState());
            stmt.setString(10, addr.getCountry());
            stmt.setString(11, addr.getObservations());
            stmt.setBoolean(12, addr.isBillingAddress());
            stmt.setBoolean(13, addr.isShippingAddress());
            stmt.setInt(14, addr.getId());
            stmt.executeUpdate();
        }
    }

    private Address mapResultSetToAddress(ResultSet rs) throws SQLException {
        Address addr = new Address();
        addr.setId(rs.getInt("id"));
        addr.setClientId(rs.getInt("client_id"));
        addr.setAddressName(rs.getString("address_name"));
        addr.setResidenceType(rs.getString("residence_type"));
        addr.setStreetType(rs.getString("street_type"));
        addr.setStreetName(rs.getString("street_name"));
        addr.setNumber(rs.getString("number"));
        addr.setNeighborhood(rs.getString("neighborhood"));
        addr.setZipCode(rs.getString("zip_code"));
        addr.setCity(rs.getString("city"));
        addr.setState(rs.getString("state"));
        addr.setCountry(rs.getString("country"));
        addr.setObservations(rs.getString("observations"));
        addr.setBillingAddress(rs.getBoolean("is_billing_address"));
        addr.setShippingAddress(rs.getBoolean("is_shipping_address"));
        return addr;
    }
}