package googol;

// Importa classes necessárias para a aplicação Spring Boot
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Marca a classe como uma aplicação Spring Boot
@SpringBootApplication
public class AplicacaoGoogol {
    // Método principal para iniciar a aplicação
    public static void main(String[] args) {
        SpringApplication.run(AplicacaoGoogol.class, args);
    }
}