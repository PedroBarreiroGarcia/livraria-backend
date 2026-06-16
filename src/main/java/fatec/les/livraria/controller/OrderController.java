package fatec.les.livraria.controller;

import fatec.les.livraria.dao.sale.ExchangeRequestDAO;
import fatec.les.livraria.dto.CheckoutDTO;
import fatec.les.livraria.model.sale.ExchangeRequest;
import fatec.les.livraria.model.sale.Order;
import fatec.les.livraria.model.sale.Payment;
import fatec.les.livraria.model.sale.Coupon;
import fatec.les.livraria.model.client.Client;
import fatec.les.livraria.model.client.Address;
import fatec.les.livraria.model.client.CreditCard;
import fatec.les.livraria.service.sale.SaleService;
import fatec.les.livraria.dao.sale.CouponDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/library/orders")
@CrossOrigin(origins = "*")

public class OrderController {

    @Autowired
    private SaleService saleService;

    @Autowired
    private CouponDAO couponDAO;

    @PostMapping("/process")
    public ResponseEntity<String> finalizePurchase(@RequestBody CheckoutDTO checkoutData) {
        try {
            // 1. Montar o objeto Order a partir do DTO
            Order order = new Order();

            // Setar Cliente
            Client client = new Client();
            client.setId(checkoutData.clientId.intValue());
            order.setClient(client);

            // Setar Endereço
            Address address = new Address();
            address.setId(checkoutData.addressId.intValue());
            order.setAddress(address);

            // Setar Itens
            order.setItems(checkoutData.items);

            // 2. Montar Pagamentos
            List<Payment> payments = new ArrayList<>();

            // Adicionar Cartões
            if (checkoutData.payments != null) {
                for (CheckoutDTO.PaymentDTO pDto : checkoutData.payments) {
                    Payment payment = new Payment();
                    CreditCard card = new CreditCard();
                    card.setId(pDto.cardId.intValue());
                    payment.setCreditCard(card);
                    payment.setValuePaid(pDto.value);
                    payments.add(payment);
                }
            }

            // Adicionar Cupom (se houver)
            if (checkoutData.couponCodes != null && !checkoutData.couponCodes.isEmpty()) {
                for (String code : checkoutData.couponCodes) {
                    Coupon coupon = couponDAO.findByCode(code);
                    if (coupon != null) {
                        Payment pCoupon = new Payment();
                        pCoupon.setCoupon(coupon);
                        pCoupon.setValuePaid(coupon.getValue()); // O valor pago pelo cupom é o valor dele
                        payments.add(pCoupon);
                    }
                }
            }

            order.setPayments(payments);

            // 3. Chamar a Service
            String result = saleService.processPurchase(order);

            if (result.startsWith("Sucesso")) {
                return new ResponseEntity<>(result, HttpStatus.CREATED);
            } else {
                return new ResponseEntity<>(result, HttpStatus.BAD_REQUEST);
            }

        } catch (Exception e) {
            return new ResponseEntity<>("Erro ao processar checkout: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<?> getOrdersByClient(@PathVariable int clientId) {
        try {
            List<Order> orders = saleService.listClientOrders(clientId);
            if (orders.isEmpty()) {
                return new ResponseEntity<>("Nenhum pedido encontrado para este cliente.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(orders, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erro ao consultar pedidos: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllOrders() {
        try {
            List<Order> orders = saleService.listAllOrders();
            return new ResponseEntity<>(orders, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erro ao listar vendas: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getSalesAnalytics() {
        try {
            java.util.Map<Integer, java.util.Map<String, Integer>> chartData = saleService.getSalesChartData();
            return new ResponseEntity<>(chartData, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erro ao processar dados gráficos: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/coupons/validate/{code}")
    public ResponseEntity<?> validateCoupon(@PathVariable String code) {
        try {
            Coupon coupon = couponDAO.findByCode(code);
            if (coupon == null) {
                return new ResponseEntity<>("Cupom inválido ou expirado.", HttpStatus.NOT_FOUND);
            }
            // Retorna o objeto do cupom (valor, tipo, etc) para o Front-end
            return new ResponseEntity<>(coupon, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erro ao validar cupom: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(@PathVariable Long id, @RequestParam String newStatus) {
        String result = saleService.updateOrderStatus(id, newStatus);
        if (result.startsWith("Erro")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<String> cancelOrderByClient(@PathVariable Long id) {
        try {
            Order order = saleService.getOrderById(id);
            if (order == null) return ResponseEntity.notFound().build();

            if (!order.getStatus().equals("EM PROCESSAMENTO") && !order.getStatus().equals("PAGAMENTO APROVADO")) {
                return ResponseEntity.badRequest().body("Pedido já em transporte ou entregue. Cancelamento não permitido.");
            }

            String result = saleService.updateOrderStatus(id, "CANCELADO");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        try {
            Order order = saleService.getOrderById(id);
            if (order == null) {
                return new ResponseEntity<>("Pedido não encontrado.", HttpStatus.NOT_FOUND);
            }
            return new ResponseEntity<>(order, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erro ao buscar pedido: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/coupons/client/{clientId}")
    public ResponseEntity<?> getCouponsByClient(@PathVariable Long clientId) {
        try {
            List<Coupon> coupons = couponDAO.findByClientId(clientId);

            if (coupons.isEmpty()) {
                return new ResponseEntity<>(new ArrayList<>(), HttpStatus.OK);
            }

            return new ResponseEntity<>(coupons, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Erro ao buscar cupons: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("/{id}/request-exchange")
    public ResponseEntity<String> requestExchange(@PathVariable Long id, @RequestBody List<ExchangeRequest> requests) {
        String result = saleService.requestPartialExchange(id, requests);
        if (result.startsWith("Erro")) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/exchange/{requestId}/approve")
    public ResponseEntity<String> approveExchange(
            @PathVariable Long requestId,
            @RequestParam(defaultValue = "false") boolean returnToStock) {

        String result = saleService.approveExchange(requestId, returnToStock);

        if (result.startsWith("Erro")) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/exchanges/pending")
    public ResponseEntity<?> getPendingExchanges() {
        try {
            List<ExchangeRequest> exchanges = new fatec.les.livraria.dao.sale.ExchangeRequestDAO().findAll();
            System.out.println("Trocas encontradas: " + exchanges.size());
            return ResponseEntity.ok(exchanges);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PatchMapping("/exchange/{requestId}/reject")
    public ResponseEntity<String> rejectExchange(@PathVariable Long requestId) {
        String result = saleService.rejectExchange(requestId);
        if (result.startsWith("Erro")) {
            return ResponseEntity.badRequest().body(result);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/teste-exchanges")
    public ResponseEntity<?> testeExchanges() {
        try {
            List<ExchangeRequest> exchanges = new ExchangeRequestDAO().findAll();

            for (ExchangeRequest ex : exchanges) {
                System.out.println("Exchange qty: " + ex.getQuantity());

                if (ex.getOrderItem() != null) {
                    System.out.println("OrderItem qty: " + ex.getOrderItem().getQuantity());
                }
            }

            return ResponseEntity.ok(exchanges);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

}