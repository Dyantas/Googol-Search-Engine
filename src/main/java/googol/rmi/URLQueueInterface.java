package googol.rmi;

// Importa classes necessárias para a interface RMI
import java.rmi.Remote;
import java.rmi.RemoteException;

// Interface remota para a fila de URLs
public interface URLQueueInterface extends Remote {
    // Método para adicionar uma URL à fila
    void addURL(String url) throws RemoteException;
    // Método para obter a próxima URL da fila
    String getURL() throws RemoteException;
    // Método para verificar se a fila está vazia
    boolean isEmpty() throws RemoteException;
    // Método para obter o tamanho da fila
    int size() throws RemoteException;
    // Método para limpar a fila
    void clear() throws RemoteException;

    // Observação: Adicionados métodos size() e clear() para suportar gerenciamento
    // adicional da fila, conforme sugerido nos comentários.
}