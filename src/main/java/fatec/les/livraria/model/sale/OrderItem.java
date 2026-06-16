package fatec.les.livraria.model.sale;

import fatec.les.livraria.model.book.Book;

public class OrderItem {
    private Long id;
    private Book book;
    private Integer quantity = 0;
    private Double unitPrice;

    public OrderItem() {}

    public Double getSubtotal() {
        return this.unitPrice * this.quantity;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public Integer getQuantity() {
        return quantity == null ? 0 : quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = (quantity == null) ? 0 : quantity;
    }

    public Double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Double unitPrice) { this.unitPrice = unitPrice; }
}