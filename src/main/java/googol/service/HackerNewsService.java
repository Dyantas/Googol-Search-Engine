package googol.service;

import googol.model.HackerNewsItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Serviço de integração com a API pública do Hacker News
 * (https://github.com/HackerNews/API).
 * <p>
 * Vai buscar as "top stories" atuais e, opcionalmente, filtra-as por um
 * termo de pesquisa presente no título.
 */
@Service
public class HackerNewsService {

    private static final Logger log = LoggerFactory.getLogger(HackerNewsService.class);

    // Número de top stories a inspecionar. A API devolve até 500 IDs, mas
    // só vale a pena ir buscar o detalhe de um subconjunto pequeno para não
    // sobrecarregar a API pública com pedidos.
    private static final int MAX_STORIES_TO_CHECK = 20;

    @Value("${hackernews.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate;

    public HackerNewsService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Devolve as top stories atuais do Hacker News.
     *
     * @param search termo (ou termos separados por espaço) a procurar no
     *               título das stories; se {@code null} ou vazio, devolve
     *               as top stories sem filtro.
     */
    public List<HackerNewsItem> getTopStories(String search) {
        List<HackerNewsItem> results = new ArrayList<>();

        try {
            String topStoriesEndpoint = apiUrl + "topstories.json";
            List<?> topStoryIds = restTemplate.getForObject(topStoriesEndpoint, List.class);

            if (topStoryIds == null || topStoryIds.isEmpty()) {
                log.warn("A API do Hacker News não devolveu nenhuma top story.");
                return results;
            }

            List<String> searchTerms = (search == null || search.isBlank())
                    ? List.of()
                    : List.of(search.toLowerCase().split("\\s+"));

            int limit = Math.min(MAX_STORIES_TO_CHECK, topStoryIds.size());
            for (int i = 0; i < limit; i++) {
                Integer storyId = (Integer) topStoryIds.get(i);
                String itemEndpoint = apiUrl + "item/" + storyId + ".json";

                HackerNewsItem item = restTemplate.getForObject(itemEndpoint, HackerNewsItem.class);
                if (item == null || item.title() == null) {
                    continue;
                }

                boolean matches = searchTerms.isEmpty()
                        || searchTerms.stream().anyMatch(term -> item.title().toLowerCase().contains(term));

                if (matches) {
                    results.add(item);
                }
            }
        } catch (Exception e) {
            log.error("Erro ao consultar a API do Hacker News: {}", e.getMessage());
        }

        return results;
    }
}
