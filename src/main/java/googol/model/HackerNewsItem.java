package googol.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Representa um item (story, comment, job, poll ou pollopt) da API pública
 * do Hacker News (https://github.com/HackerNews/API).
 * <p>
 * As propriedades da resposta JSON que não sejam usadas aqui são ignoradas
 * ({@code @JsonIgnoreProperties(ignoreUnknown = true)}), já que a API pode
 * devolver campos adicionais consoante o tipo de item.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record HackerNewsItem(
        Integer id,
        Boolean deleted,
        String type,
        String by,
        Long time,
        String text,
        Boolean dead,
        String parent,
        Integer poll,
        List<Integer> kids,
        String url,
        Integer score,
        String title,
        List<Integer> parts,
        Integer descendants
) {
}