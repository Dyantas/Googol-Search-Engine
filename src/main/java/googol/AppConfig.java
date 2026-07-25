package googol;
// Importa classes necessárias para configuração
import googol.rmi.RMIClient;
import googol.rmi.RMIGatewayInterface;
import googol.rmi.RMIGatewayRemoteImpl;
import googol.rmi.URLQueue;

import java.rmi.RemoteException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;

// Marca a classe como uma configuração Spring
@Configuration
public class AppConfig {

    // Define o bean para a fila de URLs
    @Bean
    @Primary // Indica que este bean é o principal para injeção de dependência
    // O método cria uma instância de URLQueue, que é uma fila de URLs
    public URLQueue urlQueue() {
        try {
            return new URLQueue();
        } catch (java.rmi.RemoteException e) {
            throw new RuntimeException("Failed to create URLQueue bean", e);
        }
    }

    // Define o bean para o cliente RMI
    @Bean
    @Primary // Indica que este bean é o principal para injeção de dependência
    // O método cria uma instância de RMIClient, que é um cliente para comunicação RMI
    public RMIClient rmiClient(URLQueue urlQueue) {
        try {
            return new RMIClient(urlQueue);
        } catch (Exception e) { // Captura RemoteException e outras possíveis exceções
            throw new RuntimeException("Failed to create RMIClient bean", e);
        }
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public RMIGatewayInterface rmiGatewayRemoteImpl(RMIClient rmiClient) throws RemoteException {
        return new RMIGatewayRemoteImpl(rmiClient);
    }
}