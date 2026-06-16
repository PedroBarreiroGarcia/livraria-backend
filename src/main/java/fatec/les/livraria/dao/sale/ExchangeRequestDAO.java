package fatec.les.livraria.dao.sale;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.sale.ExchangeRequest;
import fatec.les.livraria.model.sale.OrderItem;
import fatec.les.livraria.model.book.Book;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ExchangeRequestDAO {

    public void save(ExchangeRequest request, Connection conn) throws SQLException {
        String sql = "INSERT INTO exchange_requests (order_id, order_item_id, quantity, reason, status) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, request.getOrderId());
            ps.setLong(2, request.getOrderItem().getId());
            if (request.getQuantity() <= 0) {
                throw new RuntimeException("Quantidade da troca deve ser maior que zero");
            }
            ps.setInt(3, request.getQuantity());
            ps.setString(4, request.getReason());
            ps.setString(5, request.getStatus());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) request.setId(rs.getLong(1));
            }
        }
    }

    public void updateStatus(Long requestId, String status, Connection conn) throws SQLException {
        String sql = "UPDATE exchange_requests SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setLong(2, requestId);
            ps.executeUpdate();
        }
    }

    public List<ExchangeRequest> findAll() throws Exception {
        List<ExchangeRequest> list = new ArrayList<>();
        // Adicionamos oi.book_id explicitamente para não dar erro de coluna faltando
        String sql = "SELECT er.*, oi.unit_price, oi.book_id, b.title " +
                "FROM exchange_requests er " +
                "INNER JOIN order_items oi ON er.order_item_id = oi.id " +
                "INNER JOIN books b ON oi.book_id = b.id " +
                "ORDER BY er.request_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapResultSetToExchangeRequest(rs));
            }
        }
        return list;
    }

    public ExchangeRequest findById(Long id) throws Exception {
        String sql = "SELECT er.*, oi.unit_price, oi.book_id, b.title " +
                "FROM exchange_requests er " +
                "INNER JOIN order_items oi ON er.order_item_id = oi.id " +
                "INNER JOIN books b ON oi.book_id = b.id " +
                "WHERE er.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToExchangeRequest(rs);
            }
        }
        return null;
    }

    private ExchangeRequest mapResultSetToExchangeRequest(ResultSet rs) throws SQLException {
        ExchangeRequest er = new ExchangeRequest();

        er.setId(rs.getLong("id"));
        er.setOrderId(rs.getLong("order_id"));

        int val = rs.getInt("quantity");
        if (rs.wasNull()) {
            er.setQuantity(0);
        } else {
            er.setQuantity(val);
        }

        er.setReason(rs.getString("reason"));
        er.setStatus(rs.getString("status"));

        Timestamp ts = rs.getTimestamp("request_date");
        if (ts != null) {
            er.setRequestDate(ts.toLocalDateTime());
        }

        OrderItem oi = new OrderItem();
        oi.setId(rs.getLong("order_item_id"));
        oi.setUnitPrice(rs.getDouble("unit_price"));

        fatec.les.livraria.model.book.Book b = new fatec.les.livraria.model.book.Book();
        b.setId(rs.getLong("book_id"));
        b.setTitle(rs.getString("title"));
        oi.setBook(b);

        er.setOrderItem(oi);
        return er;
    }
}