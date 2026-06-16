package fatec.les.livraria.dao.client;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.client.CreditCard;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CreditCardDAO {

    public void save(CreditCard card) throws Exception {
        String sql = "INSERT INTO credit_cards (client_id, card_number, card_holder_name, card_brand, security_code, is_preferential) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, card.getClientId());
            stmt.setString(2, card.getCardNumber());
            stmt.setString(3, card.getCardHolderName());
            stmt.setString(4, card.getCardBrand());
            stmt.setString(5, card.getSecurityCode());
            stmt.setBoolean(6, card.isPreferential());
            stmt.executeUpdate();
        }
    }

    public void update(CreditCard card) throws Exception {
        String sql = "UPDATE credit_cards SET card_number = ?, card_holder_name = ?, card_brand = ?, " +
                "security_code = ?, is_preferential = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, card.getCardNumber());
            stmt.setString(2, card.getCardHolderName());
            stmt.setString(3, card.getCardBrand());
            stmt.setString(4, card.getSecurityCode());
            stmt.setBoolean(5, card.isPreferential());
            stmt.setInt(6, card.getId());
            stmt.executeUpdate();
        }
    }

    public List<CreditCard> findByClientId(int clientId) throws Exception {
        List<CreditCard> cards = new ArrayList<>();
        String sql = "SELECT * FROM credit_cards WHERE client_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CreditCard card = new CreditCard();
                    card.setId(rs.getInt("id"));
                    card.setClientId(rs.getInt("client_id"));
                    card.setCardNumber(rs.getString("card_number"));
                    card.setCardHolderName(rs.getString("card_holder_name"));
                    card.setCardBrand(rs.getString("card_brand"));
                    card.setSecurityCode(rs.getString("security_code"));
                    card.setPreferential(rs.getBoolean("is_preferential"));
                    cards.add(card);
                }
            }
        }
        return cards;
    }

    public void delete(int id) throws Exception {
        String sql = "DELETE FROM credit_cards WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public boolean hasPreferentialCard(int clientId) throws Exception {
        String sql = "SELECT COUNT(*) FROM credit_cards WHERE client_id = ? AND is_preferential = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public CreditCard findById(int id) throws Exception {
        String sql = "SELECT * FROM credit_cards WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    CreditCard card = new CreditCard();
                    card.setId(rs.getInt("id"));
                    card.setClientId(rs.getInt("client_id"));
                    card.setCardNumber(rs.getString("card_number"));
                    card.setCardHolderName(rs.getString("card_holder_name"));
                    card.setCardBrand(rs.getString("card_brand"));
                    card.setSecurityCode(rs.getString("security_code"));
                    card.setPreferential(rs.getBoolean("is_preferential"));
                    return card;
                }
            }
        }
        return null;
    }

    public void clearPreferential(int clientId) throws Exception {
        String sql = "UPDATE credit_cards SET is_preferential = false WHERE client_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, clientId);
            stmt.executeUpdate();
        }
    }
}