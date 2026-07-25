package googol.rmi;

// Importa classes necessárias para o cliente RMI
import googol.model.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

// Marca a classe como um componente Spring
@Component
public class RMIClient implements RMIGatewayInterface {
    // Fila de URLs e array de barrels para comunicação
    private final URLQueue urlQueue;
    private IndexStorageInterface[] barrels;
    // Gerador de números aleatórios para balanceamento de carga
    private final Random random;

    // Construtor com injeção de dependência via @Autowired
    @Autowired
    public RMIClient(URLQueue urlQueue) throws RemoteException {
        this.urlQueue = urlQueue;
        this.random = new Random();
        initializeBarrels();
    }

    // Inicializa os barrels conectando-se ao RMI Registry
    private void initializeBarrels() throws RemoteException {
        barrels = new IndexStorageInterface[2];
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);

        // Tenta conectar aos barrels com retry
        boolean barrelsInitialized = false;
        int attempts = 0;
        int maxAttempts = 10;
        while (!barrelsInitialized && attempts < maxAttempts) {
            try {
                barrels[0] = (IndexStorageInterface) registry.lookup("barrel-1099");
                barrels[1] = (IndexStorageInterface) registry.lookup("barrel-1100");
                barrelsInitialized = true;
                System.out.println("Barrels inicializados com sucesso.");
            } catch (Exception e) {
                attempts++;
                System.out.println("Tentativa " + attempts + ": Barrels não encontrados. Tentando novamente em 2 segundos...");
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RemoteException("Interrompido durante inicialização dos barrels", ie);
                }
            }
        }

        if (!barrelsInitialized) {
            throw new RemoteException("Não foi possível inicializar os barrels após " + maxAttempts + " tentativas.");
        }
    }

    // Adiciona uma URL à fila para indexação
    @Override
    public void indexUrl(String url) throws RemoteException {
        System.out.println("[RMIClient] indexUrl: delegando para barrels → " + url);
        urlQueue.addURL(url); // Adiciona à fila
        int attempts = 0;
        while (attempts < barrels.length) {
            try {
                barrels[attempts].indexUrl(url);
                return; // Sucesso, sai do método
            } catch (RemoteException e) {
                System.err.println("Falha no barrel " + attempts + ": " + e.getMessage());
                attempts++;
                if (attempts == barrels.length) {
                    throw new RemoteException("Todos os barrels falharam ao indexar " + url);
                }
            }
        }
    }

    // Realiza busca distribuída com balanceamento de carga e failover
    @Override
    public ArrayList<PageInfo> search(String query, int page) throws RemoteException {
        ArrayList<PageInfo> results = new ArrayList<>();
        // Escolhe um barrel aleatoriamente para balanceamento de carga
        int barrelIndex = random.nextInt(barrels.length);
        int attempts = 0;
        while (attempts < barrels.length) {
            try {
                IndexStorageInterface barrel = barrels[barrelIndex];
                results.addAll(barrel.search(query, page));
                return results;
            } catch (RemoteException e) {
                // Se o barrel falhar, tenta o próximo
                System.err.println("Falha no barrel " + barrelIndex + ": " + e.getMessage());
                barrelIndex = (barrelIndex + 1) % barrels.length;
                attempts++;
            }
        }
        throw new RemoteException("Todos os barrels falharam ao realizar a busca.");
    }

    // Obtém backlinks com balanceamento de carga e failover
    @Override
    public ArrayList<String> getBacklinks(String url) throws RemoteException {
        ArrayList<String> backlinks = new ArrayList<>();
        // Escolhe um barrel aleatoriamente para balanceamento de carga
        int barrelIndex = random.nextInt(barrels.length);
        int attempts = 0;
        while (attempts < barrels.length) {
            try {
                IndexStorageInterface barrel = barrels[barrelIndex];
                backlinks.addAll(barrel.getBacklinks(url));
                return backlinks;
            } catch (RemoteException e) {
                // Se o barrel falhar, tenta o próximo
                System.err.println("Falha no barrel " + barrelIndex + ": " + e.getMessage());
                barrelIndex = (barrelIndex + 1) % barrels.length;
                attempts++;
            }
        }
        throw new RemoteException("Todos os barrels falharam ao obter backlinks.");
    }

    // Obtém estatísticas com balanceamento de carga e failover
    @Override
    public Map<String, PageInfo> getPages() throws RemoteException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getPages'");
    }

    // Observação: Adicionados balanceamento de carga (escolha aleatória de barrel) e
    // failover (retry em outro barrel em caso de falha) para atender aos requisitos da Meta 1.
}