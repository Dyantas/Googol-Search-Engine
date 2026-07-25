package googol.controller;

// Importa classes necessárias para um controlador MVC
import googol.model.PageInfo;
import googol.service.GatewayService;
import googol.service.OpenAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.rmi.RemoteException;
import java.util.Collections;
import java.util.List;

// Marca a classe como um controlador MVC do Spring
@Controller
// Define o prefixo base "/search" para todas as rotas deste controlador
@RequestMapping("/search")
public class SearchController {
    // Injeta os serviços necessários
    private final GatewayService gatewayService;
    private final OpenAIService openAIService;

    // Construtor com injeção de dependência via @Autowired
    @Autowired
    public SearchController(GatewayService gatewayService,
                            OpenAIService openAIService) {
        this.gatewayService = gatewayService;
        this.openAIService = openAIService;
    }


    // Mapeia requisições GET para "/search"
    @GetMapping
    public String showSearchForm(Model model) {
        // podes inicializar atributos padrão, por exemplo:
        model.addAttribute("results", Collections.<PageInfo>emptyList());
        model.addAttribute("query", "");
        model.addAttribute("page", 0);
    return "search";  // o teu template search.html
}

    @PostMapping("/index-url")
    public String indexUrl(@RequestParam(name = "url") String url, Model model) {
        try {
            System.out.println("[Controller] indexUrl chamado com: " + url);
            gatewayService.indexUrl(url);
            model.addAttribute("message", "URL indexada: " + url);
        } catch (RemoteException e) {
             // Registra o erro e adiciona uma mensagem de erro ao modelo
        System.err.println("Erro ao indexar URL: " + e.getMessage());
        model.addAttribute("error", "Erro ao indexar a URL. Por favor, tente novamente.");
    }
    // Redireciona para a página de resultados com a URL como query
    return "redirect:/search/results?query=" + url;
}


    // Mapeia requisições GET para "/search/results"
    // Busca resultados para uma query e página específica
    @GetMapping("/results")
    public String searchResults(@RequestParam(name = "query") String query,
                            @RequestParam(name = "page", defaultValue = "0") int page,
                            Model model) {
        try {
            List<PageInfo> results = gatewayService.search(query, page);
            String analysis = openAIService.generateAnalysis(query, results);
            model.addAttribute("results", results);
            model.addAttribute("analysis", analysis);
            model.addAttribute("query", query);
            model.addAttribute("page", page);
        } catch (RemoteException e) {
            // imprime o stack-trace no console
            e.printStackTrace();
            model.addAttribute("error", "Erro ao buscar resultados: " + e.getMessage());
            // inicializa para não dar null no template
            model.addAttribute("query", query);
            model.addAttribute("page", page);
    }
    return "search";
}


    // Possível melhoria: Adicionar validação para a query (ex.: não vazia) e
    // suporte a paginação mais robusto (ex.: total de páginas, links para próxima/anterior).
}