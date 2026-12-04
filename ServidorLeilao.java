import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;



public class ServidorLeilao {

  private final int Porta = 12345;
  private final List<TratadorCliente> clienteConectado = new ArrayList<>();
  private final ServicoLeilao servicoLeilao = new ServicoLeilao(this::broadcast);
  private final ProcessarComando processador = new ProcessarComando(servicoLeilao);
  private final Object lock = new Object();
  

  
  public static void main (String[] args) {
    new ServidorLeilao().iniciar();
  }

  public void broadcast(String mensagem) {
        List<TratadorCliente> copiaClientes;
        synchronized(lock) {
          copiaClientes = new ArrayList<>(clienteConectado);
        }
        for(TratadorCliente cliente : copiaClientes) {
          cliente.enviarMensagem(mensagem);
        }
      }

  public void removerCliente(TratadorCliente cliente) {
    if (cliente == null) {
      return;
    }
    synchronized (lock) {
      boolean removido = clienteConectado.remove(cliente);
      if (removido) {
        System.out.println("[SERVIDOR] Cliente removido da lista: " + cliente.getIdCliente());
      }

      
    }

  }

  public void iniciar () {
    System.out.println ("SERVIDOR iniciando na porta " + Porta + " ...");
    
    try (ServerSocket serverSocket = new ServerSocket(Porta)) {
      System.out.println ("SERVIDOR aguardando conexoes...");
      while (true) {
        Socket socketCliente = serverSocket.accept();
        System.out.println ("SERVIDOR Conexao aceita: " + socketCliente.getInetAddress().getHostAddress());

        TratadorCliente tratador = new TratadorCliente(socketCliente, this, processador);
        synchronized (lock) {
          clienteConectado.add (tratador);
        }

        Thread threadCliente = new Thread(tratador);
        threadCliente.start();
      }
    } catch (IOException e) {
      System.err.println ("ERRO no ServerSocket: " + e.getMessage());
    }
  }
}


