package fatec.les.livraria.service.stock;

import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.dao.book.BookDAO;
import fatec.les.livraria.dao.stock.StockDAO;
import fatec.les.livraria.dao.stock.StockEntryDAO;
import fatec.les.livraria.model.book.Book;
import fatec.les.livraria.model.stock.StockEntry;
import fatec.les.livraria.service.book.BookService;

import java.sql.Connection;
import java.time.LocalDateTime;

public class StockService {

    private StockDAO stockDAO = new StockDAO();
    private StockEntryDAO entryDAO = new StockEntryDAO();
    private BookDAO bookDAO = new BookDAO();
    private BookService bookService = new BookService();

    public String receiveStock(StockEntry entry) {
        Connection conn = null;
        try {
            String error = validateEntry(entry);
            if (error != null) return error;

            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            entry.setEntryDate(LocalDateTime.now());
            entryDAO.save(entry);

            int currentQty = stockDAO.findQuantityByBookId(entry.getBook().getId());
            int newTotalQty = currentQty + entry.getQuantity();
            stockDAO.updateQuantity(entry.getBook().getId(), newTotalQty, conn);

            updateBookPricing(entry.getBook().getId(), entry.getCostPrice(), conn);

            conn.commit();
            return "Entrada de stock realizada com sucesso!";

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (Exception ignored) {}
            return "Erro ao processar entrada de stock: " + e.getMessage();
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (Exception ignored) {}
        }
    }

    public String dischargeStock(long bookId, int quantityToReduce) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            int currentQty = stockDAO.findQuantityByBookId(bookId);

            if (currentQty < quantityToReduce) {
                return "Erro: Stock insuficiente.";
            }

            int newQty = currentQty - quantityToReduce;
            stockDAO.updateQuantity(bookId, newQty, conn);

            if (newQty == 0) {
                Book book = bookDAO.findById(bookId);
                bookService.autoInactivate(book);
            }

            return "Baixa de stock realizada.";
        } catch (Exception e) {
            return "Erro ao processar baixa: " + e.getMessage();
        }
    }

    private void updateBookPricing(long bookId, Double newCost, Connection conn) throws Exception {
        Double maxCost = entryDAO.findMaxCostPriceByBookId(bookId);
        Double finalCost = Math.max(maxCost, newCost);

        Book book = bookDAO.findById(bookId);

        double margin = book.getPricingGroup().getProfitMargin() / 100.0;
        double newSalePrice = finalCost * (1 + margin);
    }

    private String validateEntry(StockEntry e) {
        if (e.getBook() == null || e.getBook().getId() == null) return "Livro não informado.";
        if (e.getQuantity() <= 0) return "Quantidade deve ser maior que zero.";
        if (e.getCostPrice() <= 0) return "Valor de custo é obrigatório.";
        if (e.getSupplier() == null || e.getSupplier().isEmpty()) return "Fornecedor é obrigatório.";
        return null;
    }
}