package fatec.les.livraria.controller;

import fatec.les.livraria.model.client.CreditCard;
import fatec.les.livraria.service.client.CreditCardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/library/cards")
@CrossOrigin(origins = "*")
public class CreditCardController {

    @Autowired
    private CreditCardService creditCardService;

    @PostMapping
    public ResponseEntity<String> add(@RequestBody CreditCard card) {
        try {
            creditCardService.add(card);
            return new ResponseEntity<>("Credit card registered successfully!", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<?> listByClient(@PathVariable int clientId) {
        try {
            List<CreditCard> cards = creditCardService.listByClientId(clientId);
            if (cards == null || cards.isEmpty()) {
                return new ResponseEntity<>("No credit cards found for this client.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(cards, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable int id) {
        try {
            CreditCard card = creditCardService.findById(id);
            if (card == null) {
                return new ResponseEntity<>("Credit card not found.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(card, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable int id, @RequestBody CreditCard card) {
        try {
            card.setId(id);
            creditCardService.update(card);
            return new ResponseEntity<>("Credit card updated successfully!", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Update error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable int id) {
        try {
            creditCardService.delete(id);
            return new ResponseEntity<>("Credit card deleted successfully!", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Deletion error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}