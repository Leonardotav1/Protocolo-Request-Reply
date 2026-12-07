/**
 * Representa a referência de um servidor remoto.
 * Armazena o host e a porta usados pelo cliente para localizar o servidor.
 */
public class RemoteRef {
    private final String host;
    private final int port;

    public RemoteRef(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
