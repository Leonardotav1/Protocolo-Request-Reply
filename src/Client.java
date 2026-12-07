import java.io.IOException;
import java.util.Scanner;

/**
 * Aplicação cliente: permite selecionar uma operação remota.
 */
public class Client {

    /**
     * Ponto de entrada do cliente. Lê a opção e os argumentos,
     * chama doOperation e mostra a resposta recebida.
     */
    public static void main(String[] args) {
        RemoteRef remoteRef = new RemoteRef("127.0.0.1", 5000);
        RequestReplyClient client = new RequestReplyClient(5000);

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== Cliente Request-Reply ===");
            System.out.println("1 - Ecoar texto");
            System.out.println("2 - Converter texto para maiúsculas");
            System.out.println("3 - Somar dois números");
            System.out.print("Escolha uma operação: ");

            int operationId = Integer.parseInt(scanner.nextLine());
            String arguments;

            switch (operationId) {
                case 1:
                case 2:
                    System.out.print("Digite o texto: ");
                    arguments = scanner.nextLine();
                    break;
                case 3:
                    System.out.print("Digite o primeiro número: ");
                    String first = scanner.nextLine();
                    System.out.print("Digite o segundo número: ");
                    String second = scanner.nextLine();
                    arguments = first + "," + second;
                    break;
                default:
                    System.out.println("Opção inválida.");
                    return;
            }

            String result = client.doOperation(remoteRef, operationId, arguments);
            System.out.println("Resposta do servidor: " + result);
        } catch (IOException | NumberFormatException e) {
            System.err.println("Não foi possível concluir a operação: " + e.getMessage());
        }
    }
}
