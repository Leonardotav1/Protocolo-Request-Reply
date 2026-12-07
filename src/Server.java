import java.io.IOException;
import java.net.Socket;

/**
 * Aplicação do servidor: recebe requisições, executa operações e responde.
 */
public class Server {

    /**
     * Executa a operação indicada pelo operationId.
     * 1: ecoa o texto recebido;
     * 2: converte o texto para maiúsculas;
     * 3: soma dois números enviados no formato "numero1,numero2".
     */
    private static String executeOperation(int operationId, String arguments) {
        switch (operationId) {
            case 1:
                return arguments;
            case 2:
                return arguments.toUpperCase();
            case 3:
                String[] numbers = arguments.split(",");
                if (numbers.length != 2) {
                    throw new IllegalArgumentException(
                            "Informe dois números separados por vírgula.");
                }
                double first = Double.parseDouble(numbers[0].trim());
                double second = Double.parseDouble(numbers[1].trim());
                return String.valueOf(first + second);
            default:
                throw new IllegalArgumentException("operationId não reconhecido.");
        }
    }

    /**
     * Ponto de entrada do servidor. Mantém o serviço ativo em um laço,
     * processando uma requisição por vez.
     */
    public static void main(String[] args) {
        RequestReplyServer server = new RequestReplyServer(5000);

        try {
            server.start();

            while (true) {
                RequestReplyServer.ReceivedRequest received = server.getRequest();
                ProtocolMessage request = received.getMessage();
                Socket clientSocket = received.getClientSocket();

                System.out.println("Requisição recebida. requestId="
                        + request.getRequestId()
                        + ", operationId=" + request.getOperationId());

                ProtocolMessage reply;
                try {
                    String result = executeOperation(
                            request.getOperationId(), request.getArguments());
                    reply = ProtocolMessage.reply(request.getRequestId(), true, result);
                } catch (Exception e) {
                    reply = ProtocolMessage.reply(
                            request.getRequestId(), false, e.getMessage());
                }

                server.sendReply(reply, clientSocket);
            }
        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        } finally {
            try {
                server.close();
            } catch (IOException ignored) {
                // O servidor pode já estar fechado.
            }
        }
    }
}
