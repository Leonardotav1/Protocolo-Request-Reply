import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementa o lado cliente do protocolo Request-Reply.
 */
public class RequestReplyClient {
    private final AtomicInteger requestCounter = new AtomicInteger(0);
    private final int timeoutMillis;

    public RequestReplyClient(int timeoutMillis) {
        this.timeoutMillis = timeoutMillis;
    }

    /**
     * doOperation: envia uma requisição ao servidor e aguarda sua resposta.
     *
     * Cria um requestId, monta a mensagem com a referência remota,
     * operationId e argumentos, envia pelo socket e bloqueia a execução
     * até receber uma Reply correspondente ou ocorrer timeout/erro.
     *
     * @return resultado enviado pelo servidor
     */
    public String doOperation(RemoteRef remoteRef, int operationId,
                              String arguments) throws IOException {
        int requestId = requestCounter.incrementAndGet();
        ProtocolMessage request = ProtocolMessage.request(
                requestId, remoteRef, operationId, arguments);

        try (Socket socket = new Socket(remoteRef.getHost(), remoteRef.getPort())) {
            socket.setSoTimeout(timeoutMillis);

            DataOutputStream output = new DataOutputStream(socket.getOutputStream());
            DataInputStream input = new DataInputStream(socket.getInputStream());

            request.writeTo(output);
            ProtocolMessage reply = ProtocolMessage.readFrom(input);

            if (reply.getMessageType() != ProtocolMessage.REPLY) {
                throw new IOException("A mensagem recebida não é uma Reply.");
            }
            if (reply.getRequestId() != requestId) {
                throw new IOException("O requestId da resposta não corresponde à requisição.");
            }
            if (!reply.isSuccess()) {
                throw new IOException("Erro informado pelo servidor: " + reply.getResult());
            }

            return reply.getResult();
        } catch (SocketTimeoutException e) {
            throw new SocketTimeoutException(
                    "Tempo limite excedido aguardando resposta do servidor.");
        }
    }
}
