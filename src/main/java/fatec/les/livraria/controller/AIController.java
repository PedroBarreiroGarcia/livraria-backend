package fatec.les.livraria.controller;

import fatec.les.livraria.dao.book.BookDAO;
import fatec.les.livraria.dto.ChatRequestDTO;
import fatec.les.livraria.service.ai.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/recommend")
    public ResponseEntity<Map<String, String>> perguntarIA(@RequestBody ChatRequestDTO request) {
        Map<String, String> respostaJson = new HashMap<>();

        if (request.getMensagem() == null || request.getMensagem().trim().isEmpty()) {
            respostaJson.put("resposta", "Por favor, digite alguma mensagem para que eu possa te ajudar!");
            return ResponseEntity.badRequest().body(respostaJson);
        }

        String respostaIA = aiService.obterRecomendacao(request.getMensagem(), request.getClientId());

        respostaJson.put("resposta", respostaIA);
        return ResponseEntity.ok(respostaJson);
    }

    @PostMapping("/feedback")
    public ResponseEntity<Map<String, String>> registrarFeedback(@RequestBody Map<String, Object> payload) {
        Map<String, String> resposta = new HashMap<>();
        try {
            long clientId = Long.parseLong(payload.get("clientId").toString());
            String bookTitle = payload.get("bookTitle").toString();
            boolean isPositive = Boolean.parseBoolean(payload.get("isPositive").toString());

            new BookDAO().saveAIFeedback(clientId, bookTitle, isPositive);

            resposta.put("status", "Feedback registrado com sucesso! Obrigado por nos ajudar a melhorar.");
            return ResponseEntity.ok(resposta);
        } catch (Exception e) {
            resposta.put("error", "Erro ao salvar o feedback: " + e.getMessage());
            return ResponseEntity.internalServerError().body(resposta);
        }
    }
}