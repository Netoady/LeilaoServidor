import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TratadorCliente implements Runnable {

  private final Socket socket;
  private final ProcessarComando processador;
  private final ServidorLeilao servidor;
  private final String idCliente;
  private PrintWriter saida;

  public TratadorCliente (Socket socket, ServidorLeilao servidor, ProcessarComando processador) {
    this.socket = socket;
    this.servidor = servidor;
    this.processador = processador;
    this.idCliente = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
  }

  public String getIdCliente () {
    return idCliente;
  }

  public synchronized void enviarMensagem(String mensagem) {
    if (saida != null && mensagem != null) {
      saida.println(mensagem);
    }

  }

  private void encerrarSocket() {
    if (socket != null && !socket.isClosed()) {
      try {
        socket.close();
        System.out.println("[THREAD-CLIENTE] Socket encerrado para " + idCliente);
      } catch (IOException e){
        System.err.println ("[THREAD-CLIENTE] Erro ao fechar socket de " + idCliente + ": " + e.getMessage());
      }
    }
  }

  @Override
  public void run() {
    System.out.println ("THREAD-CLIENTE iniciada para " + idCliente);

    try(
      BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
      PrintWriter escrita = new PrintWriter(socket.getOutputStream(), true)
    ) {
      this.saida = escrita;
      enviarMensagem("CONECTADO | Seu ID: " + idCliente);

      String linha;
      while ((linha = entrada.readLine()) != null) {
        String comando = linha.trim();
        if (comando.equalsIgnoreCase("SAIR")) {
          enviarMensagem ("ATE LOGO | Conexao Encerrada");
          break;
        }
        String resposta = processador.processar(idCliente, comando);
        enviarMensagem (resposta);
      }
    } catch (IOException e) {
      System.err.println ("[THREAD-CLIENTE] Falha de comunicação com " + idCliente + ": " + e.getMessage());
    } finally {
      servidor.removerCliente(this);
      encerrarSocket();
    }
  }
  
}
