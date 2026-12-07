# Protocolo Request-Reply com Sockets TCP em Java

Implementação didática do protocolo Request-Reply baseada na seção 5.2 do capítulo 5 de *Sistemas Distribuídos: Conceitos e Projeto*, de George Coulouris et al.

## 1. Objetivo

O projeto demonstra a comunicação entre cliente e servidor por meio de sockets TCP em Java, utilizando diretamente `Socket` e `ServerSocket`, sem frameworks ou bibliotecas externas.

O cliente envia uma requisição identificando a operação e seus argumentos. O servidor recebe a mensagem, executa a operação e devolve uma resposta. A comunicação é síncrona: o cliente aguarda a resposta antes de continuar.

As três primitivas centrais são:

- `doOperation`: envia uma requisição e aguarda a resposta (cliente).
- `getRequest`: recebe uma requisição (servidor).
- `sendReply`: envia a resposta ao cliente (servidor).

## 2. Estrutura das mensagens

A classe `ProtocolMessage` representa as mensagens do protocolo. Os campos seguem a estrutura da Figura 5.4 do livro:

| Campo | Significado |
|---|---|
| `messageType` | `0` para Request e `1` para Reply. |
| `requestId` | Identificador numérico da requisição. |
| `remoteReference` | Referência ao servidor remoto, representada por host e porta. |
| `operationId` | Identificador da operação que será executada. |
| `arguments` | Argumentos enviados pelo cliente. |

Na resposta, o servidor devolve o mesmo `requestId`, além do indicador de sucesso e do resultado ou mensagem de erro.

Os campos são transmitidos em formato binário usando `DataInputStream` e `DataOutputStream`. Strings são transmitidas com `writeUTF`/`readUTF`, que incluem o comprimento dos dados. Assim, o receptor consegue identificar o limite de cada campo no fluxo TCP.

## 3. Operações disponíveis

| operationId | Operação | Exemplo |
|---|---|---|
| `1` | Ecoa o texto recebido. | `Olá` → `Olá` |
| `2` | Converte o texto para maiúsculas. | `sistemas` → `SISTEMAS` |
| `3` | Soma dois números. | `10` e `5` → `15.0` |

## 4. Organização dos arquivos

- `src/RemoteRef.java`: representa o endereço e a porta do servidor remoto.
- `src/ProtocolMessage.java`: define os tipos de mensagem, os campos e a leitura/escrita das mensagens.
- `src/RequestReplyClient.java`: implementa a primitiva `doOperation`.
- `src/RequestReplyServer.java`: implementa `getRequest` e `sendReply`.
- `src/Client.java`: interface de terminal para selecionar e chamar operações.
- `src/Server.java`: inicia o servidor e executa as operações solicitadas.

## 5. Documentação dos métodos

### `RemoteRef.java`

- `RemoteRef(host, port)`: construtor que armazena o endereço e a porta do servidor.
- `getHost()`: retorna o endereço do servidor.
- `getPort()`: retorna a porta do servidor.

### `ProtocolMessage.java`

- `ProtocolMessage(...)`: construtor que inicializa os campos da mensagem.
- `request(...)`: cria uma mensagem do tipo Request com identificador, referência remota, operação e argumentos.
- `reply(...)`: cria uma mensagem do tipo Reply com o identificador da requisição, o estado da execução e o resultado.
- `writeTo(output)`: escreve os campos no fluxo de saída, em uma ordem definida, e envia os dados.
- `readFrom(input)`: lê os campos na mesma ordem em que foram escritos e reconstrói a mensagem.
- `getMessageType()`, `getRequestId()`, `getRemoteHost()`, `getRemotePort()`, `getOperationId()`, `getArguments()`, `isSuccess()` e `getResult()`: métodos de acesso aos campos da mensagem.

### `RequestReplyClient.java`

- `RequestReplyClient(timeoutMillis)`: configura o tempo máximo de espera por uma resposta.
- `doOperation(remoteRef, operationId, arguments)`: gera um `requestId`, cria uma Request, abre uma conexão TCP com o servidor, envia a mensagem e aguarda a Reply. Depois verifica o tipo e o identificador da resposta. Se a operação falhar no servidor, informa o erro; se tudo ocorrer bem, retorna o resultado.

### `RequestReplyServer.java`

- `RequestReplyServer(port)`: define a porta em que o servidor receberá conexões.
- `start()`: cria o `ServerSocket` e começa a escutar conexões na porta configurada.
- `getRequest()`: aguarda uma conexão, lê a mensagem recebida e verifica se ela é do tipo Request. Retorna a mensagem junto com o socket do cliente.
- `sendReply(reply, clientSocket)`: escreve a Reply no socket do cliente e fecha a conexão após o envio.
- `close()`: fecha o socket de escuta do servidor.
- `ReceivedRequest(message, clientSocket)`: classe auxiliar que agrupa a mensagem recebida e o socket pelo qual o cliente se conectou.
- `getMessage()` e `getClientSocket()`: retornam, respectivamente, a mensagem e o socket armazenados.

### `Server.java`

- `executeOperation(operationId, arguments)`: executa a operação correspondente ao identificador recebido. Se os argumentos forem inválidos ou a operação não existir, gera um erro.
- `main(args)`: inicia o servidor e mantém um laço de atendimento. Para cada Request, executa a operação, cria uma Reply com o mesmo `requestId` e chama `sendReply`.

### `Client.java`

- `main(args)`: apresenta as opções, coleta os argumentos, chama `doOperation` e exibe o resultado retornado pelo servidor.

## 6. Como executar e testar

### Requisitos

- JDK 17 ou superior (JDK 11 também deve funcionar).
- Dois terminais.
- Não é necessário instalar dependências externas.

### Passo 1 — Compilar

Na pasta raiz do projeto, execute:

```bash
javac -d out src/*.java
```

### Passo 2 — Iniciar o servidor

No primeiro terminal:

```bash
java -cp out Server
```

Saída esperada:

```text
Servidor aguardando na porta 5000...
```

### Passo 3 — Executar o cliente

No segundo terminal:

```bash
java -cp out Client
```

Escolha uma operação e informe os argumentos.

### Exemplos de teste

**Teste 1 — Eco**

- Operação: `1`
- Texto: `Olá, servidor!`
- Resposta esperada: `Olá, servidor!`

**Teste 2 — Maiúsculas**

- Operação: `2`
- Texto: `sistemas distribuídos`
- Resposta esperada: `SISTEMAS DISTRIBUÍDOS`

**Teste 3 — Soma**

- Operação: `3`
- Primeiro número: `10`
- Segundo número: `5`
- Resposta esperada: `15.0`

O servidor permanece ativo para receber novas conexões. Para encerrá-lo, pressione `Ctrl + C` no terminal do servidor.

## 7. Fluxo de comunicação

1. O cliente escolhe uma operação e informa seus argumentos.
2. `doOperation` gera um `requestId` e monta a mensagem Request.
3. O cliente conecta-se ao servidor usando `Socket` e envia a mensagem.
4. `getRequest` recebe a mensagem por meio do `ServerSocket`.
5. O servidor identifica o `operationId` e executa a operação.
6. `sendReply` envia uma Reply contendo o mesmo `requestId`.
7. O cliente recebe a resposta, verifica se o identificador corresponde à requisição e apresenta o resultado.

## 8. Considerações sobre a implementação

O TCP fornece entrega confiável e ordenada dos bytes, além de controle de fluxo. Por isso, esta implementação não adiciona mecanismos próprios de retransmissão, filtragem de requisições duplicadas ou histórico de respostas, que são discutidos no capítulo para protocolos construídos sobre UDP.

O TCP é um fluxo de bytes, não um protocolo que preserva limites de mensagens. Nesta implementação, os campos são escritos e lidos em uma ordem fixa, e as strings usam `writeUTF`/`readUTF`, que carregam seu comprimento.

A implementação é didática: cada chamada abre uma conexão TCP, envia uma requisição e recebe uma resposta. O servidor atende uma conexão por vez.

## 9. Referência

COULOURIS, George et al. *Sistemas Distribuídos: Conceitos e Projeto*. 5. ed. Porto Alegre: Bookman, 2013. Capítulo 5, seção 5.2 — Protocolos de requisição-resposta, p. 187–191.
