package fatec.les.livraria.controller;

import fatec.les.livraria.dao.book.BookDAO;
import fatec.les.livraria.model.book.Book;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/library/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookDAO bookDAO = new BookDAO();

    @GetMapping("/active")
    public ResponseEntity<?> listActiveBooks() {
        try {
            List<Book> books = bookDAO.findAllActiveForAI();
            return ResponseEntity.ok(books);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Erro ao carregar o catálogo de livros: " + e.getMessage());
        }
    }
}