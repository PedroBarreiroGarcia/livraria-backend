package fatec.les.livraria.dao.stock;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.stock.StockEntry;
import java.sql.*;

public class StockEntryDAO {

    public void save(StockEntry entry) throws Exception {
        String sql = "INSERT INTO stock_entries (book_id, quantity, cost_price, supplier, entry_date, user_responsible) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, entry.getBook().getId());
            stmt.setInt(2, entry.getQuantity());
            stmt.setDouble(3, entry.getCostPrice());
            stmt.setString(4, entry.getSupplier());
            stmt.setTimestamp(5, Timestamp.valueOf(entry.getEntryDate()));
            stmt.setString(6, entry.getUserResponsible());

            stmt.executeUpdate();
        }
    }

    public Double findMaxCostPriceByBookId(long bookId) throws Exception {
        String sql = "SELECT MAX(cost_price) as max_cost FROM stock_entries WHERE book_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getDouble("max_cost");
            }
        }
        return 0.0;
    }
}
