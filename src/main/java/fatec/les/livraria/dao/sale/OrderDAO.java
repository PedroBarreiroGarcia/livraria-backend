package fatec.les.livraria.dao.sale;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.sale.Order;
import fatec.les.livraria.model.sale.OrderItem;
import fatec.les.livraria.model.sale.Payment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public void save(Order order, Connection conn) throws Exception {
        String sqlOrder = "INSERT INTO orders (client_id, address_id, total_value, shipping_cost, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement psOrder = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
            psOrder.setLong(1, order.getClient().getId());
            psOrder.setLong(2, order.getAddress().getId());
            psOrder.setDouble(3, order.getTotalValue());
            psOrder.setDouble(4, order.getShippingCost());
            psOrder.setString(5, order.getStatus());
            psOrder.executeUpdate();

            try (ResultSet rs = psOrder.getGeneratedKeys()) {
                if (rs.next()) order.setId(rs.getLong(1));
            }
        }

        String sqlItem = "INSERT INTO order_items (order_id, book_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
            for (OrderItem item : order.getItems()) {
                psItem.setLong(1, order.getId());
                psItem.setLong(2, item.getBook().getId());
                psItem.setInt(3, item.getQuantity());
                psItem.setDouble(4, item.getUnitPrice());
                psItem.addBatch();
            }
            psItem.executeBatch();
        }

        String sqlPay = "INSERT INTO payments (order_id, credit_card_id, coupon_id, value_paid) VALUES (?, ?, ?, ?)";
        try (PreparedStatement psPay = conn.prepareStatement(sqlPay)) {
            for (Payment pay : order.getPayments()) {
                psPay.setLong(1, order.getId());

                if (pay.getCreditCard() != null) psPay.setLong(2, pay.getCreditCard().getId());
                else psPay.setNull(2, Types.INTEGER);

                if (pay.getCoupon() != null) psPay.setLong(3, pay.getCoupon().getId());
                else psPay.setNull(3, Types.INTEGER);

                psPay.setDouble(4, pay.getValuePaid());
                psPay.addBatch();
            }
            psPay.executeBatch();
        }
    }

    public List<Order> findByClientId(int clientId) throws Exception {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE client_id = ? ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getLong("id"));
                    o.setTotalValue(rs.getDouble("total_value"));
                    o.setShippingCost(rs.getDouble("shipping_cost"));
                    o.setStatus(rs.getString("status"));

                    Timestamp timestamp = rs.getTimestamp("order_date");
                    if (timestamp != null) {
                        o.setOrderDate(timestamp.toLocalDateTime());
                    }

                    o.setItems(findItemsByOrderId(o.getId(), conn));
                    o.setPayments(findPaymentsByOrderId(o.getId(), conn));

                    orders.add(o);
                }
            }
        }
        return orders;
    }

    private List<Payment> findPaymentsByOrderId(Long orderId, Connection conn) throws Exception {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT p.*, c.code as coupon_code, cc.card_number as cc_number " +
                "FROM payments p " +
                "LEFT JOIN coupons c ON p.coupon_id = c.id " +
                "LEFT JOIN credit_cards cc ON p.credit_card_id = cc.id " +
                "WHERE p.order_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Payment p = new Payment();
                    p.setValuePaid(rs.getDouble("value_paid"));

                    if (rs.getString("cc_number") != null) {
                        fatec.les.livraria.model.client.CreditCard card = new fatec.les.livraria.model.client.CreditCard();
                        String num = rs.getString("cc_number");
                        card.setCardNumber("**** " + (num.length() > 4 ? num.substring(num.length() - 4) : num));
                        p.setCreditCard(card);
                    }

                    if (rs.getString("coupon_code") != null) {
                        fatec.les.livraria.model.sale.Coupon coup = new fatec.les.livraria.model.sale.Coupon();
                        coup.setCode(rs.getString("coupon_code"));
                        p.setCoupon(coup);
                    }

                    payments.add(p);
                }
            }
        }
        return payments;
    }

    public List<Order> findAll() throws Exception {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.name as client_name FROM orders o " +
                "INNER JOIN clients c ON o.client_id = c.id ORDER BY o.id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Order o = new Order();
                o.setId(rs.getLong("id"));
                o.setClientName(rs.getString("client_name"));
                o.setTotalValue(rs.getDouble("total_value"));
                o.setShippingCost(rs.getDouble("shipping_cost"));
                o.setStatus(rs.getString("status"));

                Timestamp timestamp = rs.getTimestamp("order_date");
                if (timestamp != null) {
                    o.setOrderDate(timestamp.toLocalDateTime());
                }

                o.setItems(findItemsByOrderId(o.getId(), conn));
                o.setPayments(findPaymentsByOrderId(o.getId(), conn));

                orders.add(o);
            }
        }
        return orders;
    }

    public java.util.Map<Integer, java.util.Map<String, Integer>> findSalesDataGrouped() throws Exception {
        java.util.Map<Integer, java.util.Map<String, Integer>> data = new java.util.HashMap<>();

        String sql = "SELECT bc.category_id, " +
                "       DATE_FORMAT(o.order_date, '%m/%y') as mes_ano, " +
                "       SUM(oi.quantity) as total_vendido " +
                "FROM order_items oi " +
                "INNER JOIN orders o ON oi.order_id = o.id " +
                "INNER JOIN books_categories bc ON oi.book_id = bc.book_id " +
                "WHERE o.status = 'ENTREGUE' " +
                "GROUP BY bc.category_id, DATE_FORMAT(o.order_date, '%m/%y')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int categoryId = rs.getInt("category_id");
                String mesAno = rs.getString("mes_ano");
                int totalVendido = rs.getInt("total_vendido");

                data.putIfAbsent(categoryId, new java.util.HashMap<>());
                data.get(categoryId).put(mesAno, totalVendido);
            }
        }
        return data;
    }

    public void updateStatus(Long orderId, String newStatus) throws Exception {
        try (Connection conn = DatabaseConnection.getConnection()) {
            updateStatus(orderId, newStatus, conn);
        }
    }

    public void updateStatus(Long orderId, String newStatus, Connection conn) throws Exception {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setLong(2, orderId);
            ps.executeUpdate();
        }
    }

    public Order findById(Long id) throws Exception {
        Order order = null;
        String sqlOrder = "SELECT o.*, c.name as client_name FROM orders o " +
                "INNER JOIN clients c ON o.client_id = c.id WHERE o.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement psOrder = conn.prepareStatement(sqlOrder)) {

            psOrder.setLong(1, id);

            try (ResultSet rsOrder = psOrder.executeQuery()) {
                if (rsOrder.next()) {
                    order = new Order();
                    order.setId(rsOrder.getLong("id"));
                    order.setTotalValue(rsOrder.getDouble("total_value"));
                    order.setShippingCost(rsOrder.getDouble("shipping_cost"));
                    order.setStatus(rsOrder.getString("status"));
                    order.setClientName(rsOrder.getString("client_name"));

                    fatec.les.livraria.model.client.Client client = new fatec.les.livraria.model.client.Client();
                    client.setId(rsOrder.getInt("client_id"));
                    order.setClient(client);

                    Timestamp ts = rsOrder.getTimestamp("order_date");
                    if (ts != null) {
                        order.setOrderDate(ts.toLocalDateTime());
                    }

                    order.setItems(findItemsByOrderId(id, conn));
                    order.setPayments(findPaymentsByOrderId(id, conn));
                }
            }
        }
        return order;
    }

    private List<OrderItem> findItemsByOrderId(Long orderId, Connection conn) throws Exception {
        List<OrderItem> items = new ArrayList<>();
        String sqlItems = "SELECT oi.*, b.title FROM order_items oi " +
                "INNER JOIN books b ON oi.book_id = b.id WHERE oi.order_id = ?";

        try (PreparedStatement psItems = conn.prepareStatement(sqlItems)) {
            psItems.setLong(1, orderId);
            try (ResultSet rsItems = psItems.executeQuery()) {
                while (rsItems.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rsItems.getLong("id"));
                    item.setQuantity(rsItems.getInt("quantity"));
                    item.setUnitPrice(rsItems.getDouble("unit_price"));
                    fatec.les.livraria.model.book.Book book = new fatec.les.livraria.model.book.Book();
                    book.setId(rsItems.getLong("book_id"));
                    book.setTitle(rsItems.getString("title"));

                    item.setBook(book);
                    items.add(item);
                }
            }
        }
        return items;
    }
}
