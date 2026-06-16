package fatec.les.livraria.service.book;

import fatec.les.livraria.dao.book.BookDAO;
import fatec.les.livraria.model.book.Book;
import java.util.List;
import java.util.UUID;

public class BookService {

    private BookDAO bookDAO = new BookDAO();

    public String save(Book book) {
        try {
            String errorMsg = validateBookData(book);
            if (errorMsg != null) return errorMsg;

            if (bookDAO.findByIsbn(book.getIsbn()) != null) {
                return "Erro: Já existe um livro cadastrado com este ISBN.";
            }

            book.setCode("BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

            book.setStatus("ACTIVE");

            bookDAO.save(book);
            return "Livro cadastrado com sucesso!";

        } catch (Exception e) {
            return "Erro técnico ao cadastrar livro: " + e.getMessage();
        }
    }

    public String update(Book book) {
        try {
            String errorMsg = validateBookData(book);
            if (errorMsg != null) return errorMsg;

            bookDAO.update(book);
            return "Livro atualizado com sucesso!";
        } catch (Exception e) {
            return "Erro ao atualizar livro: " + e.getMessage();
        }
    }

    public String changeStatus(Long id, String newStatus, String justification, String category) {
        try {
            if (justification == null || justification.trim().length() < 5) {
                return "Erro: Justificativa detalhada é obrigatória para alteração de status.";
            }
            if (category == null || category.isEmpty()) {
                return "Erro: A categoria da ativação/inativação deve ser informada.";
            }

            Book book = bookDAO.findById(id);
            if (book == null) return "Livro não encontrado.";

            book.setStatus(newStatus);
            book.setStatusJustification(justification);
            book.setStatusCategory(category);

            bookDAO.updateStatus(book);
            return "Status alterado com sucesso para: " + newStatus;

        } catch (Exception e) {
            return "Erro ao processar alteração de status: " + e.getMessage();
        }
    }

    public void autoInactivate(Book book) throws Exception {
        book.setStatus("INACTIVE");
        book.setStatusCategory("FORA DE MERCADO"); // RN006
        book.setStatusJustification("Inativação automática por falta de estoque.");
        bookDAO.updateStatus(book);
    }

    private String validateBookData(Book b) {
        if (b.getTitle() == null || b.getTitle().isEmpty()) return "Título é obrigatório.";
        if (b.getIsbn() == null || b.getIsbn().isEmpty()) return "ISBN é obrigatório.";
        if (b.getAuthor() == null || b.getAuthor().isEmpty()) return "Autor é obrigatório.";
        if (b.getYear() == null || b.getYear().isEmpty()) return "Ano é obrigatório.";
        if (b.getPublisher() == null || b.getPublisher().isEmpty()) return "Editora é obrigatória.";
        if (b.getEdition() == null || b.getEdition().isEmpty()) return "Edição é obrigatória.";
        if (b.getPages() <= 0) return "Número de páginas deve ser maior que zero.";
        if (b.getSynopsis() == null || b.getSynopsis().isEmpty()) return "Sinopse é obrigatória.";
        if (b.getBarCode() == null || b.getBarCode().isEmpty()) return "Código de barras é obrigatório.";

        if (b.getCategories() == null || b.getCategories().isEmpty()) {
            return "O livro deve estar associado a pelo menos uma categoria."; //
        }

        if (b.getHeight() <= 0 || b.getWidth() <= 0 || b.getWeight() <= 0 || b.getDepth() <= 0) {
            return "Todas as dimensões (Altura, Largura, Peso e Profundidade) são obrigatórias e devem ser positivas."; // [cite: 75]
        }

        if (b.getPricingGroup() == null) return "Grupo de precificação é obrigatório."; // [cite: 75]

        return null;
    }
}
