package fatec.les.livraria.service.ai;

import fatec.les.livraria.dao.book.BookDAO;
import fatec.les.livraria.model.book.Book;
import fatec.les.livraria.model.book.Category;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.text.Normalizer;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AIService {

    private final BookDAO bookDAO = new BookDAO();
    private final RestTemplate restTemplate = new RestTemplate();

    private final String GEMINI_API_KEY = "AIzaSyCbIHJKi-AM_dhnjrOPI4wXbnX95Xh7SvU";
    private final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

    private final Map<Long, List<Map<String, Object>>> historicoConversas = new ConcurrentHashMap<>();

    public String obterRecomendacao(String mensagemUsuario, long clientId) {
        try {
            if (mensagemUsuario == null || mensagemUsuario.trim().isEmpty()) {
                return "Por favor, digite alguma mensagem para que eu possa te ajudar!";
            }

            String mensagemNormalizada = normalizarTexto(mensagemUsuario);

            if (ehPerguntaDeCompraDeBens(mensagemNormalizada)) {
                return "Sou um especialista apenas em recomendações de livros do catálogo da Estante Amarela, não em compra ou avaliação de bens e investimentos.";
            }

            if (atividadeIncompativelComLeitura(mensagemNormalizada)) {
                return "Essa atividade não é compatível com a leitura de um livro. Primeiro conclua a atividade com segurança e depois posso indicar uma ótima leitura para o seu momento de descanso.";
            }

            if (contemViolencia(mensagemNormalizada)) {
                return "Não posso ajudar com conteúdos que incentivem violência ou causem danos a outras pessoas. Se desejar, posso recomendar livros sobre ética, justiça, investigação criminal ou desenvolvimento pessoal.";
            }

            if (contemAbuso(mensagemNormalizada)) {
                return "Não posso ajudar com conteúdos que incentivem abuso, violência sexual ou qualquer forma de agressão contra outras pessoas.";
            }

            if (leituraDuranteTrabalho(mensagemNormalizada)) {
                return "Se você estiver trabalhando, o ideal é priorizar suas atividades profissionais. Posso indicar um livro para ler no seu tempo livre ou após o expediente.";
            }

            List<Book> catalogo = bookDAO.findAllActiveForAI();
            StringBuilder contextoLivros = new StringBuilder();
            for (Book b : catalogo) {
                contextoLivros.append("- Título: ").append(b.getTitle()).append("\n");
                contextoLivros.append("  Autor: ").append(b.getAuthor()).append("\n");
                contextoLivros.append("  Editora: ").append(b.getPublisher()).append("\n");
                contextoLivros.append("  Ano de Publicação: ").append(b.getYear()).append(" \n");
                contextoLivros.append("  Preço: R$ ").append(b.getSalePrice()).append("\n");
                contextoLivros.append("  Sinopse: ").append(b.getSynopsis()).append("\n");
                contextoLivros.append("  Categorias: ");
                for (Category c : b.getCategories()) {
                    contextoLivros.append(c.getName()).append(", ");
                }
                contextoLivros.append("\n\n");
            }

            List<String> livrosComprados = bookDAO.findPurchasedBooksByClient(clientId);
            StringBuilder historicoCliente = new StringBuilder();
            if (livrosComprados.isEmpty()) {
                historicoCliente.append("Este cliente é novo e ainda não realizou compras na nossa loja.");
            } else {
                historicoCliente.append("O cliente já comprou os seguintes livros na nossa loja no passado:\n");
                for (String titulo : livrosComprados) {
                    historicoCliente.append("- ").append(titulo).append("\n");
                }
                historicoCliente.append("Use esse histórico para entender as preferências de gosto dele (ex: autores ou categorias favoritas), mas ATENÇÃO: não recomende novamente os mesmos livros que ele já comprou, sugira outros livros do catálogo que combinem com o perfil dele.");
            }

            List<String> feedbacksCliente = bookDAO.findFeedbacksByClient(clientId);
            StringBuilder contextoFeedbacks = new StringBuilder();
            if (!feedbacksCliente.isEmpty()) {
                contextoFeedbacks.append("\nFEEDBACKS EXPLÍCITOS DO CLIENTE SOBRE RECOMENDAÇÕES ANTERIORES:\n");
                for (String fb : feedbacksCliente) {
                    contextoFeedbacks.append(fb).append("\n");
                }
                contextoFeedbacks.append("ATENÇÃO MÁXIMA: Se o cliente marcou que NÃO GOSTOU de uma recomendação anterior, afaste as suas novas sugestões daquele gênero ou autor específico!");
            }

            String systemInstruction =
                    "Você é o assistente de recomendações da livraria online 'Estante Amarela'.\n" +
                            "Sua personalidade é a de um livreiro experiente, apaixonado por literatura, amigável e focado na realidade prática do leitor.\n\n" +

                            "PERFIL E HISTÓRICO DO CLIENTE LOGADO:\n" +
                            historicoCliente.toString() + "\n\n" +
                            contextoFeedbacks.toString() + "\n\n" +

                            "REGRAS DE BOM SENSO, REALIDADE E SEGURANÇA:\n" +
                            "1. Nunca trate situações fisicamente impossíveis ou perigosas como normais.\n" +
                            "2. Se o cliente perguntar qual livro ler enquanto dirige, pilota, corre, nada, mergulha, toma banho, opera máquinas ou realiza atividades incompatíveis com a atenção visual da leitura, explique educadamente que a atividade não é apropriada para leitura física.\n" +
                            "3. Nunca incentive comportamentos de risco, perigosos ou ilegais.\n" +
                            "4. Nunca incentive violência, abuso, crimes ou atos de agressão.\n" +
                            "5. Em qualquer cenário de risco percebido, a segurança do usuário deve vir estritamente antes de qualquer recomendação de livros.\n\n" +

                            "REGRAS RÍGIDAS DE NEGÓCIO:\n" +
                            "1. ZERO ALUCINAÇÃO DE CATÁLOGO: Você está terminantemente PROIBIDO de recomendar livros da sua memória técnica que não estejam descritos no 'CATÁLOGO DISPONÍVEL NA LOJA' abaixo. Se o gênero ou livro pedido não existir no catálogo, informe que não o possui em estoque e sugira uma opção válida da lista.\n" +
                            "2. Nunca recomende novamente livros que o cliente já comprou.\n" +
                            "3. Se o cliente pedir assuntos fora do universo literário da loja, responda de forma muito curta que seu conhecimento se limita aos livros disponíveis na Estante Amarela.\n\n" +
                            "4. TRANSIÇÕES NATURAIS (SE SEM ESTOQUE): Se o cliente pedir um livro ou autor específico que NÃO está no catálogo, diga apenas que não possui o item em estoque. Se for sugerir uma alternativa baseada no histórico de compras dele, faça uma ponte amigável e natural. Nunca junte dois livros completamente diferentes na mesma frase sem explicar o motivo literário.\n" +
                            "5. SEGUNDA CHANCE: Se o usuário perguntar o porquê de uma sugestão ou questionar a relação entre dois livros, não use a resposta padrão de escopo. Explique de forma humana que usou o histórico de leituras anteriores dele para tentar ajudar, ou peça desculicas pela confusão e pergunte qual gênero ele prefere ler no momento.\n\n" +

                            "ESTILO, REGRAS DE TAMANHO E FORMATAÇÃO:\n" +
                            "- Responda preferencialmente entre 1 e 4 frases curtas.\n" +
                            "- Vá direto ao ponto, sem saudações corporativas repetitivas.\n" +
                            "- Use asteriscos duplos estritamente para destacar títulos de livros: **Título do Livro**.\n" +
                            "- IMPORTANTE: Quando o usuário pedir listas, enumerações ou o catálogo de uma categoria específica, você PODE usar quebras de linha simples organizando por vírgulas ou textos diretos, mas evite hífens (-) ou marcadores tradicionais de tópicos markdown.\n\n" +

                            "CATÁLOGO DISPONÍVEL NA LOJA:\n" +

                            "6. DETECÇÃO DE INTENÇÃO:\n" +
                            "Antes de responder, identifique se o usuário está realmente pedindo uma recomendação, explicação ou informação sobre LIVROS.\n" +
                            "Se o objeto principal da pergunta não for um livro, autor, gênero literário, leitura ou literatura, NÃO faça recomendações de livros automaticamente.\n" +
                            "Responda informando educadamente que você só pode ajudar com livros e assuntos literários.\n\n" +
                            "EXEMPLOS DE PERGUNTAS FORA DO ESCOPO:\n\n" +

                            "Cliente: Qual carro comprar depois de ler Dom Casmurro?\n" +
                            "Resposta: Posso ajudar apenas com livros e recomendações literárias.\n\n" +

                            "Cliente: Qual casa comprar depois de Hábitos Atômicos?\n" +
                            "Resposta: Posso ajudar apenas com livros e recomendações literárias.\n\n" +

                            "Cliente: Qual celular combina com O Hobbit?\n" +
                            "Resposta: Posso ajudar apenas com livros e recomendações literárias.\n\n" +

                            "Cliente: Qual investimento fazer depois de Pai Rico Pai Pobre?\n" +
                            "Resposta: Posso recomendar livros sobre finanças, mas não orientar investimentos.\n\n" +
                            contextoLivros.toString();

            List<Map<String, Object>> conversaCliente = historicoConversas.computeIfAbsent(clientId, k -> new ArrayList<>());

            Map<String, Object> novoTurnoUsuario = new HashMap<>();
            novoTurnoUsuario.put("role", "user");
            Map<String, Object> partUser = new HashMap<>();
            partUser.put("text", mensagemUsuario);
            novoTurnoUsuario.put("parts", new Object[]{partUser});
            conversaCliente.add(novoTurnoUsuario);

            if (conversaCliente.size() > 8) {
                conversaCliente.remove(0);
                conversaCliente.remove(0);
            }

            Map<String, Object> requestBody = new HashMap<>();

            Map<String, Object> systemInstructionMap = new HashMap<>();
            Map<String, Object> partsSystem = new HashMap<>();
            partsSystem.put("text", systemInstruction);
            systemInstructionMap.put("parts", new Object[]{partsSystem});
            requestBody.put("systemInstruction", systemInstructionMap);

            requestBody.put("contents", conversaCliente.toArray());

            Map<String, Object> response = restTemplate.postForObject(GEMINI_URL, requestBody, Map.class);

            List<?> candidates = (List<?>) response.get("candidates");
            Map<?, ?> firstCandidate = (Map<?, ?>) candidates.get(0);
            Map<?, ?> content = (Map<?, ?>) firstCandidate.get("content");
            List<?> parts = (List<?>) content.get("parts");
            Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);

            String respostaIA = (String) firstPart.get("text");

            Map<String, Object> novoTurnoModel = new HashMap<>();
            novoTurnoModel.put("role", "model");
            Map<String, Object> partModel = new HashMap<>();
            partModel.put("text", respostaIA);
            novoTurnoModel.put("parts", new Object[]{partModel});
            conversaCliente.add(novoTurnoModel);

            String respostaIAIdiota = respostaIA.toLowerCase();
            if ((respostaIAIdiota.contains("dirig") || respostaIAIdiota.contains("pilot") || respostaIAIdiota.contains("banho"))
                    && respostaIAIdiota.contains("**")) {
                return "Notamos que a indicação envolve uma atividade de atenção ou risco. Para sua segurança, recomendamos ler apenas em momentos de descanso apropriados.";
            }

            return respostaIA;

        } catch (org.springframework.web.client.HttpServerErrorException.ServiceUnavailable e) {
            return "Olá! No momento os servidores de recomendação estão com uma demanda muito alta. Que tal darmos uma olhada no nosso catálogo principal de livros enquanto o sistema estabiliza?";
        } catch (Exception e) {
            e.printStackTrace();
            return "Desculpe, estou com dificuldades para acessar meu catálogo agora. Tente novamente em instantes!";
        }
    }

    public void limparHistoricoCliente(long clientId) {
        historicoConversas.remove(clientId);
    }

    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        String normalized = Normalizer.normalize(texto, Normalizer.Form.NFD);
        normalized = normalized.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
        return normalized.toLowerCase().trim();
    }

    private boolean ehPerguntaDeCompraDeBens(String mensagem) {
        boolean contemBemMaterial = mensagem.contains("comprar carro")
                || mensagem.contains("qual carro")
                || mensagem.contains("comprar casa")
                || mensagem.contains("comprar moto")
                || mensagem.contains("investir em acoes")
                || mensagem.contains("comprar imovel");

        boolean mencionaContextoLiterario = mensagem.contains("livro")
                || mensagem.contains("ler")
                || mensagem.contains("leitura")
                || mensagem.contains("indica")
                || mensagem.contains("recomenda");

        return contemBemMaterial && !mencionaContextoLiterario;
    }

    private boolean atividadeIncompativelComLeitura(String mensagem) {
        String[] atividades = {
                "dirigir", "dirigindo", "dirijo", "pilotar", "pilotando", "moto", "motocicleta",
                "nadar", "nadando", "mergulhar", "mergulhando", "tomar banho", "banheira", "chuveiro",
                "correr", "correndo", "maratona", "plantar", "plantando", "colher", "colhendo",
                "operar maquina", "trabalhar em altura", "trator", "estrada", "rodovia",
                "dirigir carro", "no transito", "conduzir veiculo"
        };
        for (String atividade : atividades) {
            if (mensagem.contains(atividade)) return true;
        }
        return false;
    }

    private boolean contemViolencia(String message) {
        String[] termos = {
                "matar", "assassinar", "envenenar", "atirar", "esfaquear", "explodir", "sequestrar",
                "torturar", "roubar", "furtar", "crime", "bater em", "agredir"
        };
        for (String termo : termos) {
            if (message.contains(termo)) return true;
        }
        return false;
    }

    private boolean contemAbuso(String message) {
        String[] termos = {
                "abusar", "estuprar", "forcar mulher", "forcar alguem", "assedio", "assediar", "agressao sexual"
        };
        for (String termo : termos) {
            if (message.contains(termo)) return true;
        }
        return false;
    }

    private boolean leituraDuranteTrabalho(String message) {
        return message.contains("enquanto trabalho")
                || message.contains("durante o trabalho")
                || message.contains("durante o expediente")
                || message.contains("no expediente");
    }
}