package googol.rmi;

// Importa classes necessárias para a fila de URLs
import org.springframework.stereotype.Component;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ConcurrentLinkedQueue;

// Marca a classe como um componente Spring
@Component
public class URLQueue extends UnicastRemoteObject implements URLQueueInterface {
    // Fila concorrente para armazenar URLs
    private final ConcurrentLinkedQueue<String> queue;

    // Construtor que inicializa a fila
    public URLQueue() throws RemoteException {
        this.queue = new ConcurrentLinkedQueue<>();
    }

    // Adiciona uma URL à fila
    @Override
    public void addURL(String url) throws RemoteException {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }
        queue.add(url);
    }

    // Remove e retorna a próxima URL da fila
    @Override
    public String getURL() throws RemoteException {
        return queue.poll();
    }

    // Verifica se a fila está vazia
    @Override
    public boolean isEmpty() throws RemoteException {
        return queue.isEmpty();
    }

    // Retorna o tamanho atual da fila
    public int size() throws RemoteException {
        return queue.size();
    }

    // Limpa todas as URLs da fila
    public void clear() throws RemoteException {
        queue.clear();
    }

    // Observação: Adicionados métodos size() e clear() para facilitar o gerenciamento
    // da fila. Adicionada validação para URLs não nulas.
}