import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Implementa o lado servidor do protocolo Request-Reply.
 */
public class RequestReplyServer {
    private final int port;
    private ServerSocket serverSocket;

    public RequestReplyServer(int port) {
        this.port = port;
    }

    /**
     * Inicia o servidor e deixa a porta preparada para receber conexões.
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Servidor aguardando na porta " + port + "...");
    }

    /**
     * getRequest: aguarda uma conexão e recebe uma mensagem do cliente.
     * Lê a mensagem do fluxo TCP e verifica se seu tipo é REQUEST.
     * Retorna um objeto ReceivedRequest com a mensagem e o socket,
     * necessário para responder ao mesmo cliente.
     */
    public ReceivedRequest getRequest() throws IOException {
        Socket clientSocket = serverSocket.accept();
        try {
            DataInputStream input = new DataInputStream(clientSocket.getInputStream());
            ProtocolMessage request = ProtocolMessage.readFrom(input);

            if (request.getMessageType() != ProtocolMessage.REQUEST) {
                throw new IOException("Mensagem recebida não é uma Request.");
            }

            return new ReceivedRequest(request, clientSocket);
        } catch (IOException e) {
            clientSocket.close();
            throw e;
        }
    }

    /**
     * sendReply: envia a resposta ao cliente que originou a requisição.
     * A Reply utiliza o mesmo requestId da Request, permitindo ao cliente
     * conferir se recebeu a resposta da chamada correta.
     */
    public void sendReply(ProtocolMessage reply, Socket clientSocket) throws IOException {
        try (Socket socket = clientSocket) {
            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            reply.writeTo(output);
        }
    }

    public void close() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Agrupa a requisição recebida e o socket do cliente que a enviou.
     */
    public static class ReceivedRequest {
        private final ProtocolMessage message;
        private final Socket clientSocket;

        public ReceivedRequest(ProtocolMessage message, Socket clientSocket) {
            this.message = message;
            this.clientSocket = clientSocket;
        }

        public ProtocolMessage getMessage() { return message; }
        public Socket getClientSocket() { return clientSocket; }
    }
}
