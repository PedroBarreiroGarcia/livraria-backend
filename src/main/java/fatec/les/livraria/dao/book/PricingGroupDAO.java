package fatec.les.livraria.dao.book;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.book.PricingGroup;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PricingGroupDAO {

    public void save(PricingGroup group) throws Exception {
        String sql = "INSERT INTO pricing_groups (name, profit_margin) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, group.getName());
            stmt.setDouble(2, group.getProfitMargin());
            stmt.executeUpdate();
        }
    }

    public List<PricingGroup> listAll() throws Exception {
        List<PricingGroup> groups = new ArrayList<>();
        String sql = "SELECT * FROM pricing_groups";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                PricingGroup pg = new PricingGroup();
                pg.setId(rs.getLong("id"));
                pg.setName(rs.getString("name"));
                pg.setProfitMargin(rs.getDouble("profit_margin"));
                groups.add(pg);
            }
        }
        return groups;
    }

    public PricingGroup findById(long id) throws Exception {
        String sql = "SELECT * FROM pricing_groups WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    PricingGroup pg = new PricingGroup();
                    pg.setId(rs.getLong("id"));
                    pg.setName(rs.getString("name"));
                    pg.setProfitMargin(rs.getDouble("profit_margin"));
                    return pg;
                }
            }
        }
        return null;
    }
}