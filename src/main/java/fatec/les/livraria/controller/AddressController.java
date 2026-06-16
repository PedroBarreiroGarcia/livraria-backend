package fatec.les.livraria.controller;

import fatec.les.livraria.model.client.Address;
import fatec.les.livraria.service.client.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/library/addresses")
@CrossOrigin(origins = "*")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @PostMapping
    public ResponseEntity<String> add(@RequestBody Address address) {
        try {
            addressService.add(address);
            return new ResponseEntity<>("Address registered successfully!", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<?> listByClient(@PathVariable int clientId) {
        try {
            List<Address> addresses = addressService.listByClientId(clientId);
            if (addresses == null || addresses.isEmpty()) {
                return new ResponseEntity<>("No addresses found for this client.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(addresses, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable int id) {
        try {
            Address address = addressService.findById(id);
            if (address == null) {
                return new ResponseEntity<>("Address not found.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(address, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@PathVariable int id, @RequestBody Address address) {
        try {
            address.setId(id);
            addressService.update(address);
            return new ResponseEntity<>("Address updated successfully!", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Update error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable int id, @RequestParam int clientId) {
        try {
            addressService.delete(id, clientId);
            return new ResponseEntity<>("Address deleted successfully!", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Deletion error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }
}