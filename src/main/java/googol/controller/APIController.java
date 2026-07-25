package googol.controller;

import googol.model.HackerNewsItem;
import googol.model.PageInfo;
import googol.service.GatewayService;
// Importa classes necessárias para criar um controlador REST
import googol.service.HackerNewsService;
import googol.service.OpenAIService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.net.URL;
import java.rmi.RemoteException;
import java.util.List;

// Marca a classe como um controlador REST do Spring
@RestController
// Define o prefixo base "/api" para todas as rotas deste controlador
@RequestMapping("/api")
public class APIController {
    // Injeta os serviços de indexação/pesquisa e de integração com APIs externas
    private final GatewayService gatewayService;
    private final OpenAIService openAIService;
    private final HackerNewsService hackerNewsService;

    @Autowired
    public APIController(GatewayService gatewayService,
                         OpenAIService openAIService,
                         HackerNewsService hackerNewsService) {
        this.gatewayService = gatewayService;
        this.openAIService = openAIService;
        this.hackerNewsService = hackerNewsService;
    }

    @GetMapping("/pages")
    public List<PageInfo> listAllPages() throws RemoteException {
        return gatewayService.getAllPages();
    }

    // Mapeia requisições POST para "/api/index"
    // Recebe um parâmetro "url" via query string
    @PostMapping("/index")
    public String indexUrl(@RequestParam String url) {
        try {
            // Valida se a URL é bem formada antes de prosseguir
            new URL(url); // Lança MalformedURLException se inválida
            // Chama o serviço para indexar a URL fornecida
            gatewayService.indexUrl(url);
            // Retorna uma mensagem de sucesso
            return "URL submitted for indexing: " + url;
        } catch (MalformedURLException e) {
            // Retorna erro se a URL for inválida
            return "Invalid URL format: " + url;
        } catch (Exception e) {
            // Em caso de outros erros, retorna uma mensagem com a causa
            return "Error indexing URL: " + e.getMessage();
        }
    }
    // Observação: Adicionada validação de URL para evitar erros de indexação.
    // Poderia usar um DTO para respostas mais estruturadas (ex.: status, mensagem).

    // Mapeia requisições GET para "/api/hackernews/topstories"
    // Devolve as top stories atuais do Hacker News, com filtro opcional por título
    @GetMapping("/hackernews/topstories")
    public List<HackerNewsItem> hackerNewsTopStories(
            @RequestParam(name = "search", required = false) String search) {
        return hackerNewsService.getTopStories(search);
    }
}