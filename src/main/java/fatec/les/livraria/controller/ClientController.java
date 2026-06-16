package fatec.les.livraria.controller;

import fatec.les.livraria.model.client.Client;
import fatec.les.livraria.dto.RegistrationDTO;
import fatec.les.livraria.service.client.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/library")
@CrossOrigin(origins = "*")
public class ClientController {

    @Autowired
    private ClientService clientService;

    @PostMapping("/clients")
    public ResponseEntity<String> register(@RequestBody RegistrationDTO registration) {
        try {
            clientService.register(
                    registration.client,
                    registration.address,
                    registration.passwordConfirmation
            );
            return new ResponseEntity<>("Client registered successfully!", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/clients")
    public ResponseEntity<?> selectEntities(@RequestParam(required = false) String filter) {
        try {
            List<Client> clients = clientService.findByFilter(filter);
            if (clients == null || clients.isEmpty()) {
                return new ResponseEntity<>("No clients found.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(clients, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Internal error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/clients/{id}")
    public ResponseEntity<?> selectEntity(@PathVariable int id) {
        try {
            // Ajustado para findById (método adicionado na Service)
            Client client = clientService.findById(id);
            if (client == null) {
                return new ResponseEntity<>("Client not found.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(client, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/clients/{id}")
    public ResponseEntity<String> update(@PathVariable int id, @RequestBody Client client) {
        try {
            client.setId(id);
            clientService.update(client);
            return new ResponseEntity<>("Client updated successfully!", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Update error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PatchMapping("/clients/{id}/status")
    public ResponseEntity<String> toggleStatus(@PathVariable int id, @RequestParam boolean active) {
        try {
            clientService.updateStatus(id, active);
            String state = active ? "activated" : "deactivated";
            return new ResponseEntity<>("Client " + state + " successfully!", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Status update error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PatchMapping("/clients/{id}/password")
    public ResponseEntity<String> updatePassword(
            @PathVariable int id,
            @RequestParam String newPassword,
            @RequestParam String confirmation) {
        try {
            clientService.updatePassword(id, newPassword, confirmation);
            return new ResponseEntity<>("Password changed successfully!", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Password update error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}