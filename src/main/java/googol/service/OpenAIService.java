package googol.service;

// Importa classes necessárias para integração com OpenAI
import googol.model.PageInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Marca a classe como um serviço Spring
@Service
public class OpenAIService {
    // Chave da API e URL, injetadas via configuração
    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    // RestTemplate para chamadas HTTP
    private final RestTemplate restTemplate;

    // Construtor com injeção de dependência
    public OpenAIService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Gera uma análise contextualizada usando a API da OpenAI
    public String generateAnalysis(String query, List<PageInfo> results) {
        try {
            // Construir o contexto para a análise
            StringBuilder context = new StringBuilder();
            context.append("Analise os seguintes resultados de pesquisa para a query: ").append(query).append("\n\n");

            for (int i = 0; i < Math.min(3, results.size()); i++) {
                PageInfo result = results.get(i);
                context.append("Resultado ").append(i+1).append(":\n")
                        .append("Título: ").append(result.getTitle()).append("\n")
                        .append("Excerto: ").append(result.getSnippet()).append("\n\n");
            }

            // Construir a requisição para a API
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> request = new HashMap<>();
            request.put("model", "nvidia/nemotron-3-nano-omni-30b-a3b-reasoning:free");

            Map<String, String> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", "Forneça uma análise contextualizada dos resultados de pesquisa:\n\n" + context.toString());

            request.put("messages", Collections.singletonList(message));
            request.put("temperature", 0.7);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            // Enviar requisição e processar resposta
            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody.containsKey("choices")) {
                    List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
                    if (!choices.isEmpty()) {
                        Map<String, Object> firstChoice = choices.get(0);
                        Map<String, String> messageResponse = (Map<String, String>) firstChoice.get("message");
                        return messageResponse.get("content");
                    }
                }
            }
            return "Não foi possível gerar análise.";
        } catch (Exception e) {
            return "Erro ao conectar com OpenAI: " + e.getMessage();
        }
    }
}