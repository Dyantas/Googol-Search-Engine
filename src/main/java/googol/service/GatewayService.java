package googol.service;

// Importa classes necessárias para o serviço de gateway
import googol.model.PageInfo;
import googol.rmi.RMIGatewayInterface;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Marca a classe como um serviço Spring
@Service
public class GatewayService {
    // Cliente RMI para comunicação com o gateway
    private final RMIGatewayInterface client;

    // Construtor com injeção de dependência via @Autowired
    @Autowired
    public GatewayService(RMIGatewayInterface client) {
        this.client = client;
    }

    // Realiza busca delegando ao cliente RMI
    public ArrayList<PageInfo> search(String query, int page) throws RemoteException {
        return client.search(query, page);
    }

    // Obtém backlinks delegando ao cliente RMI
    public ArrayList<String> getBacklinks(String url) throws RemoteException {
        return client.getBacklinks(url);
    }

    // Indexa uma URL delegando ao cliente RMI
    public void indexUrl(String url) throws RemoteException {
        client.indexUrl(url);
    }

    // Para o debug: lista todas as páginas atualmente indexadas
    public List<PageInfo> getAllPages() throws RemoteException {
        // Se o gateway expõe getPages() que devolve Map<String,PageInfo>:
        Map<String, PageInfo> map = client.getPages();
        return new ArrayList<>(map.values());
    }
}