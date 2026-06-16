package fatec.les.livraria.service.sale;

import fatec.les.livraria.dao.sale.OrderDAO;
import fatec.les.livraria.dao.sale.CouponDAO;
import fatec.les.livraria.dao.stock.StockDAO;
import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.sale.*;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.util.List;

@Service
public class SaleService {
    private OrderDAO orderDAO = new OrderDAO();
    private StockDAO stockDAO = new StockDAO();
    private CouponDAO couponDAO = new CouponDAO();
    private fatec.les.livraria.dao.sale.ExchangeRequestDAO exchangeDAO = new fatec.les.livraria.dao.sale.ExchangeRequestDAO();

    /**
     * MÉTODO PRINCIPAL: Processa a venda validando regras de negócio e persistência.
     */
    public String processPurchase(Order order) {
        try {
            if (order.getItems() == null || order.getItems().isEmpty()) {
                return "Erro: O carrinho está vazio.";
            }
            order.setShippingCost(15.00);
            order.setTotalValue(order.calculateFinalTotal());

            String stockError = checkStockAvailability(order.getItems());
            if (stockError != null) return stockError;

            String paymentError = validatePayments(order);
            if (paymentError != null) return paymentError;

            return executeSaleTransaction(order);

        } catch (Exception e) {
            return "Erro inesperado no processamento: " + e.getMessage();
        }
    }

    /**
     * Valida se há livros suficientes no stock
     */
    private String checkStockAvailability(List<OrderItem> items) throws Exception {
        for (OrderItem item : items) {
            int available = stockDAO.findQuantityByBookId(item.getBook().getId());
            if (available < item.getQuantity()) {
                return "Erro: Stock insuficiente para o livro '" + item.getBook().getTitle() +
                        "'. Disponível: " + available;
            }
        }
        return null;
    }

    /**
     * Valida regras de cartões e cupons
     */
    private String validatePayments(Order order) {
        double totalPaid = 0;
        int promoCouponsCount = 0;
        boolean hasCoupon = false;

        for (Payment p : order.getPayments()) {
            totalPaid += p.getValuePaid();

            if (p.getCoupon() != null) {
                hasCoupon = true;
                if ("PROMOCIONAL".equals(p.getCoupon().getType())) {
                    promoCouponsCount++;
                }
            }

            if (p.getCreditCard() != null && p.getValuePaid() < 10.0 && !hasCoupon) {
                return "Erro: O valor mínimo por cartão de crédito deve ser R$ 10,00.";
            }
        }

        if (promoCouponsCount > 1) {
            return "Erro: É permitido apenas um cupom promocional por venda.";
        }

        if (Math.abs(totalPaid - order.getTotalValue()) > 0.001) {
            return "Erro: O valor total pago (R$ " + totalPaid + ") difere do total do pedido (R$ " + order.getTotalValue() + ").";
        }

        return null;
    }

    /**
     * Persistência Atómica: Grava pedido e baixa stock na mesma conexão
     */
    private String executeSaleTransaction(Order order) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            order.setStatus("EM PROCESSAMENTO");
            orderDAO.save(order, conn);

            for (OrderItem item : order.getItems()) {
                int currentQty = stockDAO.findQuantityByBookId(item.getBook().getId());
                int newQty = currentQty - item.getQuantity();
                stockDAO.updateQuantity(item.getBook().getId(), newQty, conn);
            }

            for (Payment pay : order.getPayments()) {
                if (pay.getCoupon() != null && pay.getCoupon().getId() != null) {
                    couponDAO.updateStatus(pay.getCoupon().getId(), "USADO", conn);
                }
            }

            conn.commit();
            return "Sucesso: Pedido #" + order.getId() + " finalizado com sucesso!";

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception rbEx) { rbEx.printStackTrace(); }
            return "Erro ao gravar venda: " + e.getMessage();
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (Exception clEx) { clEx.printStackTrace(); }
        }
    }

    public List<Order> listAllOrders() throws Exception {
        return orderDAO.findAll();
    }

    public java.util.Map<Integer, java.util.Map<String, Integer>> getSalesChartData() throws Exception {
        return orderDAO.findSalesDataGrouped();
    }

    public List<Order> listClientOrders(int clientId) throws Exception {
        return orderDAO.findByClientId(clientId);
    }

    public String updateOrderStatus(Long orderId, String newStatus) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            Order order = orderDAO.findById(orderId);
            if (order == null) return "Erro: Pedido não encontrado.";

            orderDAO.updateStatus(orderId, newStatus);

            if (newStatus.equals("TROCA APROVADA")) {
                Coupon exchangeCoupon = new Coupon();

                String code = "TR" + order.getId() + (int)(Math.random() * 1000);

                exchangeCoupon.setCode(code);
                exchangeCoupon.setValue(order.getTotalValue());
                exchangeCoupon.setType("TROCA");
                exchangeCoupon.setStatus("ATIVO");

                exchangeCoupon.setClientId((long) order.getClient().getId());

                couponDAO.save(exchangeCoupon, conn);
            }

            if (newStatus.equals("PAGAMENTO REJEITADO") ||
                    newStatus.equals("CANCELADO") ||
                    newStatus.equals("TROCA APROVADA")) {

                for (OrderItem item : order.getItems()) {
                    int currentQty = stockDAO.findQuantityByBookId(item.getBook().getId());
                    stockDAO.updateQuantity(item.getBook().getId(), currentQty + item.getQuantity(), conn);
                }
            }

            conn.commit();
            return "Status atualizado com sucesso!";

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception rbEx) {}
            return "Erro ao atualizar status: " + e.getMessage();
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception clEx) {}
        }
    }

    public Order getOrderById(Long id) throws Exception {
        return orderDAO.findById(id);
    }

    public String requestPartialExchange(Long orderId, List<fatec.les.livraria.model.sale.ExchangeRequest> requests) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            for (fatec.les.livraria.model.sale.ExchangeRequest req : requests) {
                req.setOrderId(orderId);
                req.setStatus("PENDENTE");
                exchangeDAO.save(req, conn);
            }

            orderDAO.updateStatus(orderId, "EM TROCA", conn);

            conn.commit();
            return "Solicitação de troca enviada com sucesso!";
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception rb) {}
            return "Erro ao solicitar troca: " + e.getMessage();
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception cl) {}
        }
    }

    public String rejectExchange(Long requestId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            ExchangeRequest req = exchangeDAO.findById(requestId);
            if (req == null) return "Erro: Solicitação não encontrada.";

            exchangeDAO.updateStatus(requestId, ExchangeRequest.REPROVADA, conn);

            orderDAO.updateStatus(req.getOrderId(), "TROCA REJEITADA", conn);

            conn.commit();
            return "Solicitação de troca rejeitada.";
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception rbEx) {}
            return "Erro ao rejeitar troca: " + e.getMessage();
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception e) {}
        }
    }

    public String approveExchange(Long requestId, boolean returnToStock) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            ExchangeRequest req = exchangeDAO.findById(requestId);
            if (req == null) return "Erro: Solicitação não encontrada.";

            exchangeDAO.updateStatus(requestId, "TROCADO", conn);

            Order order = orderDAO.findById(req.getOrderId());
            Coupon coupon = new Coupon();
            coupon.setCode("TR" + requestId + (int)(Math.random() * 1000));
            coupon.setValue(req.getQuantity() * req.getOrderItem().getUnitPrice());
            coupon.setType("TROCA");
            coupon.setStatus("ATIVO");
            coupon.setClientId((long) order.getClient().getId());
            couponDAO.save(coupon, conn);

            if (returnToStock) {
                int currentQty = stockDAO.findQuantityByBookId(req.getOrderItem().getBook().getId());
                stockDAO.updateQuantity(req.getOrderItem().getBook().getId(), currentQty + req.getQuantity(), conn);
            }

            orderDAO.updateStatus(order.getId(), "TROCADO", conn);

            conn.commit();
            return "Troca processada com sucesso! Cupom gerado.";
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception rb) {}
            return "Erro ao aprovar troca: " + e.getMessage();
        } finally {
            try { if (conn != null) conn.close(); } catch (Exception clEx) {}
        }
    }

}