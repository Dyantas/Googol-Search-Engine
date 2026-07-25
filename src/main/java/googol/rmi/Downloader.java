package googol.rmi;

// Importa classes do Jsoup para scraping de páginas
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import java.util.ArrayList;

// Classe utilitária para baixar e processar páginas web
public class Downloader {
    // Baixa o documento HTML de uma URL
    public Document getPageDocument(String url) throws Exception {
        try {
            // Usa Jsoup para baixar a página com configurações de timeout e user-agent
            return Jsoup.connect(url)
                    .timeout(10000) // Timeout de 10 segundos
                    .userAgent("GoogolBot/1.0") // User-agent personalizado
                    .get();
        } catch (Exception e) {
            // Lança uma exceção personalizada em caso de erro
            throw new Exception("Erro ao baixar a página: " + url, e);
        }
    }

    // Extrai o título de um documento HTML
    public String getPageTitle(Document doc) {
        if (doc == null) {
            return "";
        }
        // Retorna o título ou vazio se não existir
        return doc.title() != null ? doc.title() : "";
    }

    // Extrai um trecho (snippet) do corpo da página
    public String getPageSnippet(Document doc) {
        if (doc == null) {
            return "";
        }
        // Extrai o texto do corpo e limita a 150 caracteres
        String text = doc.body() != null ? doc.body().text() : "";
        return text.length() > 150 ? text.substring(0, 150) + "..." : text;
    }

    // Extrai links de uma página
    public ArrayList<String> getLinks(String url) throws Exception {
        ArrayList<String> links = new ArrayList<String>();
        // Baixa o documento
        Document doc = getPageDocument(url);
        if (doc != null) {
            // Seleciona todos os elementos <a> com atributo href
            for (org.jsoup.nodes.Element link : doc.select("a[href]")) {
                // Obtém o link absoluto
                String href = link.attr("abs:href");
                if (href != null && !href.isEmpty()) {
                    // Evita adicionar links duplicados
                    if (!links.contains(href)) {
                        links.add(href);
                    }
                }
            }
        }
        return links;
    }

    // Observação: Adicionadas configurações de timeout e user-agent ao Jsoup para
    // melhorar a robustez. Implementada verificação para evitar links duplicados.
}