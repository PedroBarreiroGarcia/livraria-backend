package fatec.les.livraria.model.sale;

import fatec.les.livraria.model.client.Client;
import fatec.les.livraria.model.client.Address;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import com.fasterxml.jackson.annotation.JsonFormat;

public class Order {
    private Long id;
    private Client client;
    private Address address;
    private Double totalValue;
    private Double shippingCost;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime orderDate;
    private List<OrderItem> items = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();
    private String clientName;

    public static final String STATUS_PROCESSAMENTO = "EM PROCESSAMENTO";
    public static final String STATUS_APROVADO = "PAGAMENTO APROVADO";
    public static final String STATUS_REJEITADO = "PAGAMENTO REJEITADO";
    public static final String STATUS_TRANSPORTE = "EM TRANSPORTE";
    public static final String STATUS_ENTREGUE = "ENTREGUE";
    public static final String STATUS_TROCA_SOLICITADA = "EM TROCA";
    public static final String STATUS_TROCA_APROVADA = "TROCA APROVADA";
    public static final String STATUS_TROCA_REJEITADA = "TROCA REJEITADA";

    public Order() {
        this.status = "EM PROCESSAMENTO";
    }

    public Double calculateFinalTotal() {
        double itemsTotal = items.stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
        return itemsTotal + (shippingCost != null ? shippingCost : 0.0);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }
    public Double getTotalValue() { return totalValue; }
    public void setTotalValue(Double totalValue) { this.totalValue = totalValue; }
    public Double getShippingCost() { return shippingCost; }
    public void setShippingCost(Double shippingCost) { this.shippingCost = shippingCost; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
}