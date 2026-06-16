package fatec.les.livraria.model.sale;

import fatec.les.livraria.model.client.CreditCard;

public class Payment {
    private Long id;
    private CreditCard creditCard;
    private Coupon coupon;
    private Double valuePaid;

    public Payment() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public CreditCard getCreditCard() { return creditCard; }
    public void setCreditCard(CreditCard creditCard) { this.creditCard = creditCard; }
    public Coupon getCoupon() { return coupon; }
    public void setCoupon(Coupon coupon) { this.coupon = coupon; }
    public Double getValuePaid() { return valuePaid; }
    public void setValuePaid(Double valuePaid) { this.valuePaid = valuePaid; }
}
