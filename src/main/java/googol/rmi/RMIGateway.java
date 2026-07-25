package googol.rmi;

// Importa classes necessárias para o gateway RMI
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import googol.model.PageInfo;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.ExportException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Map;

// Marca a classe como um componente Spring
@Component
public class RMIGateway extends UnicastRemoteObject implements RMIGatewayInterface {
    // Dependências: fila de URLs, cliente e crawler
    private final URLQueue urlQueue;
    private final RMIGatewayInterface client;
    private final Crawler crawler;

    // Construtor com injeção de dependência via @Autowired
    @Autowired
    protected RMIGateway(URLQueue urlQueue, RMIGatewayInterface client, Crawler crawler) throws RemoteException {
        super();
        this.urlQueue = urlQueue;
        this.client = client;
        this.crawler = crawler;
    }

    // Método principal para iniciar o gateway
    public static void main(String[] args) {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            registry.rebind("gateway", new RMIGatewayRemoteImpl(null));
            System.out.println("Gateway registrado no registry.");

        try {
            String[] names = registry.list();
            System.out.println("=== Conteúdo do Registry ===");
            for (String name : names) {
                System.out.println(" - " + name);
        }
            System.out.println("=== Fim do Registry ===");
        } catch (RemoteException e) {
            System.err.println("Falha ao listar registry: " + e.getMessage());
        }
            // Inicializa a fila e o cliente
            URLQueue urlQueue = new URLQueue();
            RMIClient rmiClient = new RMIClient(urlQueue);

            // Mantém o processo ativo indefinidamente
            Thread.sleep(Long.MAX_VALUE);
        } catch (Exception e) {
            System.err.println("Erro ao iniciar o gateway: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void indexUrl(String url) throws RemoteException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'indexUrl'");
    }

    @Override
    public ArrayList<PageInfo> search(String query, int page) throws RemoteException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'search'");
    }

    @Override
    public ArrayList<String> getBacklinks(String url) throws RemoteException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getBacklinks'");
    }

    @Override
    public Map<String, PageInfo> getPages() throws RemoteException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPages'");
    }

    // Observação: Removido o modificador abstrato para permitir que a classe seja instanciada
    // diretamente no método main, tornando a implementação mais clara.
}