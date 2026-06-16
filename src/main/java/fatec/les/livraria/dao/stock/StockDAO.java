package fatec.les.livraria.dao.stock;

import fatec.les.livraria.database.DatabaseConnection;
import java.sql.*;

public class StockDAO {

    public void updateQuantity(long bookId, int newQuantity, Connection conn) throws SQLException {
        String sql = "UPDATE stock SET quantity = ? WHERE book_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newQuantity);
            stmt.setLong(2, bookId);
            stmt.executeUpdate();
        }
    }

    public Integer findQuantityByBookId(long bookId) throws Exception {
        String sql = "SELECT quantity FROM stock WHERE book_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt("quantity");
            }
        }
        return 0;
    }

    public void createInitialStock(long bookId, Connection conn) throws SQLException {
        String sql = "INSERT INTO stock (book_id, quantity) VALUES (?, 0)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, bookId);
            stmt.executeUpdate();
        }
    }
}