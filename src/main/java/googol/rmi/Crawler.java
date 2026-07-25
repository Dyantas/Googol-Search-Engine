package googol.rmi;

// Importa classes necessárias para o crawler
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Classe utilitária para baixar e processar páginas web
@Component
public class Crawler {
    // Dependências: uma fila de URLs e um cliente RMI para indexação
    private final URLQueue urlQueue;
    private final RMIGatewayInterface client;
    // Objeto para extrair links de páginas
    private final Downloader downloader;
    // Executor para gerenciar threads de download paralelas
    private final ExecutorService executor;

    // Construtor com injeção de dependência via @Autowired
    @Autowired
    public Crawler(URLQueue urlQueue, RMIGatewayInterface client) {
        this.urlQueue = urlQueue;
        this.client = client;
        this.downloader = new Downloader();
        // Cria um pool fixo de 4 threads para downloads paralelos
        this.executor = Executors.newFixedThreadPool(4);
    }

    // Inicia o processo de crawling
    public void start() {
        // Inicia 4 threads para processar URLs da fila
        for (int i = 0; i < 4; i++) {
            executor.submit(() -> {
                // Loop infinito até a thread ser interrompida
                while (!Thread.currentThread().isInterrupted()) {
                    try {
                        // Obtém uma URL da fila
                        String url = urlQueue.getURL();
                        if (url == null) {
                            // Se a fila estiver vazia, espera um pouco antes de tentar novamente
                            Thread.sleep(1000);
                            continue;
                        }
                        // Indexa a URL usando o cliente RMI
                        client.indexUrl(url);
                        // Extrai links da página para indexação recursiva
                        ArrayList<String> links = downloader.getLinks(url);
                        // Adiciona os links encontrados à fila para indexação futura
                        for (String link : links) {
                            urlQueue.addURL(link);
                            System.out.println("Added link to queue: " + link);
                        }
                    } catch (Exception e) {
                        // Loga erro caso ocorra falha ao indexar
                        System.err.println("Erro ao indexar URL: " + e.getMessage());
                    }
                }
            });
        }
    }

    // Para o crawler encerrando o pool de threads
    public void stop() {
        executor.shutdown();
    }

    // Observação: Adicionada lógica de indexação recursiva ao extrair links com Downloader
    // e adicioná-los à fila. Adicionada verificação para URL nula e espera para evitar
    // busy-waiting quando a fila está vazia.
}