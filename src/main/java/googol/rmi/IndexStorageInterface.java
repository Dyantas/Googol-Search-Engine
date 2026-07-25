package googol.rmi;

// Importa classes necessárias para a interface RMI
import googol.model.PageInfo;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

// Interface remota para o barrel de armazenamento
public interface IndexStorageInterface extends Remote {
    // Método para indexar uma URL
    void indexUrl(String url) throws RemoteException;
    // Método para armazenar uma página
    void storePage(String url, String title, String content) throws RemoteException;
    // Método para buscar resultados
    ArrayList<PageInfo> search(String query, int page) throws RemoteException;
    // Método para obter backlinks
    ArrayList<String> getBacklinks(String url) throws RemoteException;
    // Método para obter todas as páginas
    Map<String, PageInfo> getPages() throws RemoteException;
    // Método para obter links de uma página
    ArrayList<String> getLinks(String url) throws RemoteException;

    // Observação: Interface bem definida para RMI. Poderia adicionar métodos
    // para gerenciamento de barrels (ex.: resetar índices, obter status).

}  

