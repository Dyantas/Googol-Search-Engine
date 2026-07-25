package googol.exceptions;

// Define uma exceção personalizada para serviços
public class ServiceException extends Exception {
    // Construtor que aceita apenas uma mensagem
    public ServiceException(String message) {
        super(message);
    }

    // Construtor que aceita uma mensagem e uma causa (outra exceção)
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    // Observação: Exceção simples e bem estruturada. Poderia ser estendida com
    // códigos de erro ou metadados adicionais para facilitar o tratamento de erros.
}