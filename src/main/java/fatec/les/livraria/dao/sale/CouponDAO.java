    package fatec.les.livraria.dao.sale;

    import fatec.les.livraria.database.DatabaseConnection;
    import fatec.les.livraria.model.sale.Coupon;
    import org.springframework.stereotype.Repository;

    import java.sql.*;
    import java.util.ArrayList;
    import java.util.List;

    @Repository
    public class CouponDAO {
        public Coupon findByCode(String code) throws Exception {
            String sql = "SELECT * FROM coupons WHERE code = ? AND status = 'ATIVO'";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Coupon c = new Coupon();
                        c.setId(rs.getLong("id"));
                        c.setCode(rs.getString("code"));
                        c.setValue(rs.getDouble("value"));
                        c.setType(rs.getString("type"));
                        c.setStatus(rs.getString("status"));
                        c.setClientId(rs.getLong("client_id"));
                        return c;
                    }
                }
            }
            return null;
        }

        public void updateStatus(Long couponId, String status, Connection conn) throws SQLException {
            String sql = "UPDATE coupons SET status = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setLong(2, couponId);
                ps.executeUpdate();
            }
        }

        public void save(Coupon coupon, Connection conn) throws SQLException {
            String sql = "INSERT INTO coupons (code, value, type, status, client_id) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, coupon.getCode());
                ps.setDouble(2, coupon.getValue());
                ps.setString(3, coupon.getType());
                ps.setString(4, "ATIVO");
                ps.setLong(5, coupon.getClientId());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) coupon.setId(rs.getLong(1));
                }
            }
        }

        public List<Coupon> findByClientId(Long clientId) throws Exception {
            List<Coupon> coupons = new ArrayList<>();
            String sql = "SELECT * FROM coupons WHERE client_id = ? ORDER BY id DESC";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setLong(1, clientId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Coupon c = new Coupon();
                        c.setId(rs.getLong("id"));
                        c.setCode(rs.getString("code"));
                        c.setValue(rs.getDouble("value"));
                        c.setType(rs.getString("type"));
                        c.setStatus(rs.getString("status"));
                        c.setClientId(rs.getLong("client_id"));
                        coupons.add(c);
                    }
                }
            }
            return coupons;
        }
    }