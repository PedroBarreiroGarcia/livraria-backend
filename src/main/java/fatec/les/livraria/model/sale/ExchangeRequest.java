package fatec.les.livraria.model.sale;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ExchangeRequest {
    private Long id;
    private Long orderId;
    private OrderItem orderItem;
    private Integer quantity = 0;
    private String reason;
    private String status;
    private LocalDateTime requestDate;

    public static final String PENDENTE = "PENDENTE";
    public static final String APROVADA = "APROVADA";
    public static final String REPROVADA = "REPROVADA";
    public static final String TROCADO = "TROCADO";

    public ExchangeRequest() {
        this.quantity = 0;
        this.status = PENDENTE;
        this.requestDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public OrderItem getOrderItem() { return orderItem; }
    public void setOrderItem(OrderItem orderItem) { this.orderItem = orderItem; }
    public Integer getQuantity() {
        return (quantity == null) ? 0 : quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = (quantity == null) ? 0 : quantity;
    }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }
}