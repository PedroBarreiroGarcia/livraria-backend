package fatec.les.livraria.dao.book;

import fatec.les.livraria.dao.stock.StockDAO;
import fatec.les.livraria.database.DatabaseConnection;
import fatec.les.livraria.model.book.Book;
import fatec.les.livraria.model.book.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    private PricingGroupDAO pricingDAO = new PricingGroupDAO();
    private StockDAO stockDAO = new StockDAO();

    public void save(Book book) throws Exception {
        String sqlBook = "INSERT INTO books (code, title, author, publisher, published_year, edition, isbn, " +
                "pages, synopsis, bar_code, height, width, weight, depth, status, pricing_group_id, image_url) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement stmt = conn.prepareStatement(sqlBook, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, book.getCode());
                stmt.setString(2, book.getTitle());
                stmt.setString(3, book.getAuthor());
                stmt.setString(4, book.getPublisher());
                stmt.setString(5, book.getYear());
                stmt.setString(6, book.getEdition());
                stmt.setString(7, book.getIsbn());
                stmt.setInt(8, book.getPages());
                stmt.setString(9, book.getSynopsis());
                stmt.setString(10, book.getBarCode());
                stmt.setDouble(11, book.getHeight());
                stmt.setDouble(12, book.getWidth());
                stmt.setDouble(13, book.getWeight());
                stmt.setDouble(14, book.getDepth());
                stmt.setString(15, book.getStatus());
                stmt.setLong(16, book.getPricingGroup().getId());
                stmt.setString(17, book.getImageUrl());
                stmt.executeUpdate();

                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    book.setId(rs.getLong(1));
                }

                saveBookCategories(book, conn);

                stockDAO.createInitialStock(book.getId(), conn);

                conn.commit();
            }
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    public void update(Book book) throws Exception {
        String sql = "UPDATE books SET title=?, author=?, publisher=?, published_year=?, edition=?, " +
                "isbn=?, pages=?, synopsis=?, bar_code=?, height=?, width=?, weight=?, depth=?, " +
                "pricing_group_id=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, book.getTitle());
                stmt.setString(2, book.getAuthor());
                stmt.setString(3, book.getPublisher());
                stmt.setString(4, book.getYear());
                stmt.setString(5, book.getEdition());
                stmt.setString(6, book.getIsbn());
                stmt.setInt(7, book.getPages());
                stmt.setString(8, book.getSynopsis());
                stmt.setString(9, book.getBarCode());
                stmt.setDouble(10, book.getHeight());
                stmt.setDouble(11, book.getWidth());
                stmt.setDouble(12, book.getWeight());
                stmt.setDouble(13, book.getDepth());
                stmt.setLong(14, book.getPricingGroup().getId());
                stmt.setLong(15, book.getId());
                stmt.executeUpdate();

                deleteBookCategories(book.getId(), conn);
                saveBookCategories(book, conn);

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void updateStatus(Book book) throws Exception {
        String sql = "UPDATE books SET status = ?, status_justification = ?, status_category = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.getStatus());
            stmt.setString(2, book.getStatusJustification());
            stmt.setString(3, book.getStatusCategory());
            stmt.setLong(4, book.getId());
            stmt.executeUpdate();
        }
    }

    public Book findById(long id) throws Exception {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Book book = mapResultSetToBook(rs);
                    book.setCategories(findCategoriesByBookId(id));
                    return book;
                }
            }
        }
        return null;
    }

    private void saveBookCategories(Book book, Connection conn) throws SQLException {
        String sql = "INSERT INTO books_categories (book_id, category_id) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Category cat : book.getCategories()) {
                stmt.setLong(1, book.getId());
                stmt.setLong(2, cat.getId());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void deleteBookCategories(long bookId, Connection conn) throws SQLException {
        String sql = "DELETE FROM books_categories WHERE book_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, bookId);
            stmt.executeUpdate();
        }
    }

    private List<Category> findCategoriesByBookId(long bookId) throws Exception {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT c.* FROM categories c INNER JOIN books_categories bc ON c.id = bc.category_id WHERE bc.book_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Category cat = new Category();
                    cat.setId(rs.getLong("id"));
                    cat.setName(rs.getString("name"));
                    categories.add(cat);
                }
            }
        }
        return categories;
    }

    private Book mapResultSetToBook(ResultSet rs) throws Exception {
        Book b = new Book();
        b.setId(rs.getLong("id"));
        b.setCode(rs.getString("code"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setPublisher(rs.getString("publisher"));
        b.setYear(rs.getString("published_year"));
        b.setEdition(rs.getString("edition"));
        b.setIsbn(rs.getString("isbn"));
        b.setPages(rs.getInt("pages"));
        b.setSynopsis(rs.getString("synopsis"));
        b.setBarCode(rs.getString("bar_code"));
        b.setHeight(rs.getDouble("height"));
        b.setWidth(rs.getDouble("width"));
        b.setWeight(rs.getDouble("weight"));
        b.setDepth(rs.getDouble("depth"));
        b.setStatus(rs.getString("status"));
        b.setStatusJustification(rs.getString("status_justification"));
        b.setStatusCategory(rs.getString("status_category"));
        b.setSalePrice(rs.getDouble("sale_price"));
        b.setImageUrl(rs.getString("image_url"));

        b.setPricingGroup(pricingDAO.findById(rs.getLong("pricing_group_id")));

        return b;
    }

    public Book findByIsbn(String isbn) throws Exception {
        String sql = "SELECT * FROM books WHERE isbn = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Book book = mapResultSetToBook(rs);
                    book.setCategories(findCategoriesByBookId(book.getId()));
                    return book;
                }
            }
        }
        return null;
    }

    public void updateSalePrice(long bookId, double newPrice, Connection conn) throws SQLException {
        String sql = "UPDATE books SET sale_price = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, newPrice);
            stmt.setLong(2, bookId);
            stmt.executeUpdate();
        }
    }

    public List<Book> findAllActiveForAI() throws Exception {
        List<Book> books = new ArrayList<>();

        String sql = "SELECT b.id, b.title, b.author, b.synopsis, b.sale_price, b.published_year, b.publisher, b.image_url, " +
                "c.id AS cat_id, c.name AS cat_name " +
                "FROM books b " +
                "LEFT JOIN books_categories bc ON b.id = bc.book_id " +
                "LEFT JOIN categories c ON bc.category_id = c.id " +
                "WHERE b.status = 'ACTIVE'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            Book currentBook = null;

            while (rs.next()) {
                long bookId = rs.getLong("id");

                if (currentBook == null || currentBook.getId() != bookId) {
                    currentBook = new Book();
                    currentBook.setId(bookId);
                    currentBook.setTitle(rs.getString("title"));
                    currentBook.setAuthor(rs.getString("author"));
                    currentBook.setSynopsis(rs.getString("synopsis"));
                    currentBook.setSalePrice(rs.getDouble("sale_price"));
                    currentBook.setYear(rs.getString("published_year"));
                    currentBook.setPublisher(rs.getString("publisher"));

                    currentBook.setImageUrl(rs.getString("image_url"));

                    currentBook.setCategories(new ArrayList<>());
                    books.add(currentBook);
                }

                long catId = rs.getLong("cat_id");
                if (catId > 0) {
                    Category cat = new Category();
                    cat.setId(catId);
                    cat.setName(rs.getString("cat_name"));
                    currentBook.getCategories().add(cat);
                }
            }
        }
        return books;
    }

    public List<String> findPurchasedBooksByClient(long clientId) throws Exception {
        List<String> purchasedBooks = new ArrayList<>();

        String sql = "SELECT DISTINCT b.title FROM orders o " +
                "INNER JOIN order_items oi ON o.id = oi.order_id " +
                "INNER JOIN books b ON oi.book_id = b.id " +
                "WHERE o.client_id = ? AND o.status IN ('PAGAMENTO APROVADO', 'EM TRANSPORTE', 'ENTREGUE', 'TROCADO')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    purchasedBooks.add(rs.getString("title"));
                }
            }
        }
        return purchasedBooks;
    }

    public List<String> findFeedbacksByClient(long clientId) throws Exception {
        List<String> feedbacks = new ArrayList<>();
        String sql = "SELECT book_title, is_positive FROM ai_feedbacks WHERE client_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String status = rs.getBoolean("is_positive") ? "GOSTOU" : "NÃO GOSTOU";
                    feedbacks.add("- O cliente " + status + " da recomendação do livro: " + rs.getString("book_title"));
                }
            }
        }
        return feedbacks;
    }

    public void saveAIFeedback(long clientId, String bookTitle, boolean isPositive) throws Exception {
        String sql = "INSERT INTO ai_feedbacks (client_id, book_title, is_positive) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, clientId);
            stmt.setString(2, bookTitle);
            stmt.setBoolean(3, isPositive);
            stmt.executeUpdate();
        }
    }
}
