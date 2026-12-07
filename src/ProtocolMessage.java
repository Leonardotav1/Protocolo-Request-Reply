import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Representa uma mensagem do protocolo Request-Reply.
 *
 * Os campos seguem a estrutura apresentada por Coulouris:
 * messageType, requestId, remoteReference, operationId e arguments.
 * A resposta também utiliza requestId para associar a Reply à Request.
 */
public class ProtocolMessage {
    public static final int REQUEST = 0;
    public static final int REPLY = 1;

    private final int messageType;
    private final int requestId;
    private final String remoteHost;
    private final int remotePort;
    private final int operationId;
    private final String arguments;
    private final boolean success;
    private final String result;

    public ProtocolMessage(int messageType, int requestId, String remoteHost,
                           int remotePort, int operationId, String arguments,
                           boolean success, String result) {
        this.messageType = messageType;
        this.requestId = requestId;
        this.remoteHost = remoteHost;
        this.remotePort = remotePort;
        this.operationId = operationId;
        this.arguments = arguments;
        this.success = success;
        this.result = result;
    }

    public static ProtocolMessage request(int requestId, RemoteRef remoteRef,
                                          int operationId, String arguments) {
        return new ProtocolMessage(REQUEST, requestId, remoteRef.getHost(),
                remoteRef.getPort(), operationId, arguments, true, "");
    }

    public static ProtocolMessage reply(int requestId, boolean success, String result) {
        return new ProtocolMessage(REPLY, requestId, "", 0, 0, "",
                success, result);
    }

    /**
     * Escreve a mensagem no fluxo de saída em formato binário.
     * writeUTF grava strings com seu comprimento, evitando depender de
     * separadores textuais para delimitar os campos.
     */
    public void writeTo(DataOutputStream output) throws IOException {
        output.writeInt(messageType);
        output.writeInt(requestId);
        output.writeUTF(remoteHost == null ? "" : remoteHost);
        output.writeInt(remotePort);
        output.writeInt(operationId);
        output.writeUTF(arguments == null ? "" : arguments);
        output.writeBoolean(success);
        output.writeUTF(result == null ? "" : result);
        output.flush();
    }

    /**
     * Lê os campos da mensagem na mesma ordem em que foram escritos.
     */
    public static ProtocolMessage readFrom(DataInputStream input) throws IOException {
        int messageType = input.readInt();
        int requestId = input.readInt();
        String remoteHost = input.readUTF();
        int remotePort = input.readInt();
        int operationId = input.readInt();
        String arguments = input.readUTF();
        boolean success = input.readBoolean();
        String result = input.readUTF();

        return new ProtocolMessage(messageType, requestId, remoteHost,
                remotePort, operationId, arguments, success, result);
    }

    public int getMessageType() { return messageType; }
    public int getRequestId() { return requestId; }
    public String getRemoteHost() { return remoteHost; }
    public int getRemotePort() { return remotePort; }
    public int getOperationId() { return operationId; }
    public String getArguments() { return arguments; }
    public boolean isSuccess() { return success; }
    public String getResult() { return result; }
}
