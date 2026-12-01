import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class ServidorLeilao {

  private final int Porta = 12345;
  private static final int max_produtos = 3;
  private boolean inicio_leilao = false;
  private boolean fim_leilao = false;
  private int proximoprodutoID = 1;
  private final Map<Integer, ItemLeilao> produto = new LinkedHashMap<>();
  private final Set<String> produtoCliente = new HashSet<>();
  private final List<TratadorCliente> clienteConectado = new ArrayList<>();
  private final Object lock = new Object();
  private final ProcessarComando processarComando = new ProcessarComando(this);

  public String processarComando (String idCliente, String comando) {
    return processarComando.processar(idCliente, comando);
  }

  
  public static void main (String[] args) {
    new ServidorLeilao().iniciar();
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

        TratadorCliente tratador = new TratadorCliente(socketCliente, this);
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


