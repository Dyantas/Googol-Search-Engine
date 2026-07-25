package googol.model;

import java.io.Serializable;

// Classe modelo para representar informações de uma página
public class PageInfo implements Serializable {
    private static final long serialVersionUID = 1L; // ID único para serialização

    // Atributos privados para URL, título e trecho (snippet)
    private String url;
    private String title;
    private String snippet;

    // Construtor que inicializa todos os atributos com validações
    public PageInfo(String url, String title, String snippet) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }
        this.url = url;
        this.title = title != null ? title : "";
        this.snippet = snippet != null ? snippet : "";
    }

    // Getters e setters (mantém como estão)
    public String getUrl() { return url; }
    public void setUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }
        this.url = url;
    }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title != null ? title : ""; }
    public String getSnippet() { return snippet; }
    public void setSnippet(String snippet) { this.snippet = snippet != null ? snippet : ""; }

    // toString (mantém como está)
    @Override
    public String toString() {
        return "PageInfo{url='" + url + "', title='" + title + "', snippet='" + snippet + "'}";
    }
}