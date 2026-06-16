package fatec.les.livraria.dao.client;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.client.Transaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void save(Transaction transaction) throws Exception {
        String sql = "INSERT INTO transactions (client_id, transaction_date, product, description, value) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, transaction.getClientId());
            stmt.setTimestamp(2, Timestamp.valueOf(transaction.getTransactionDate()));
            stmt.setString(3, transaction.getProduct());
            stmt.setString(4, transaction.getDescription());
            stmt.setDouble(5, transaction.getValue());

            stmt.executeUpdate();
        }
    }

    public List<Transaction> listByClientId(int clientId) throws Exception {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE client_id = ? ORDER BY transaction_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Transaction t = new Transaction();
                    t.setId(rs.getInt("id"));
                    t.setClientId(rs.getInt("client_id"));
                    t.setTransactionDate(rs.getTimestamp("transaction_date").toLocalDateTime());
                    t.setProduct(rs.getString("product"));
                    t.setDescription(rs.getString("description"));
                    t.setValue(rs.getDouble("value"));
                    list.add(t);
                }
            }
        }
        return list;
    }
}