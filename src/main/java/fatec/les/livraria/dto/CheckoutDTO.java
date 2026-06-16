package fatec.les.livraria.dto;

import fatec.les.livraria.model.sale.OrderItem;
import java.util.List;

public class CheckoutDTO {
    public Long clientId;
    public Long addressId;
    public List<OrderItem> items;
    public List<PaymentDTO> payments;
    public List<String> couponCodes;

    public static class PaymentDTO {
        public Long cardId;
        public Double value;
    }
}