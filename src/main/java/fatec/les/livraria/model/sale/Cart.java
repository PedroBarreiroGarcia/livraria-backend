package fatec.les.livraria.model.sale;

import java.util.ArrayList;
import java.util.List;

public class Cart {
    private List<CartItem> items;

    public Cart() {
        this.items = new ArrayList<>();
    }

    public void addItem(CartItem newItem) {
        for (CartItem ci : items) {
            if (ci.getBook().getId().equals(newItem.getBook().getId())) {
                ci.setQuantity(ci.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        this.items.add(newItem);
    }

    public void removeItem(Long bookId) {
        items.removeIf(item -> item.getBook().getId().equals(bookId));
    }

    public Double getTotalAmount() {
        return items.stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public Double getTotalValue() {
        return items.stream().mapToDouble(CartItem::getSubtotal).sum();
    }
}