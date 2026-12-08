import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class ServicoLeilao {

  private static final int MAX_PRODUTOS = 3;
  private static final long SEGUNDOS_ATRASO = 5;

  private final Object lock = new Object();
  private final Map<Integer, ItemLeilao> itens = new LinkedHashMap<>();
  private final Set<String> clientesCadastrados = new HashSet<>();
  private final ScheduledExecutorService agendador = Executors.newScheduledThreadPool(2);
  private final Consumer<String> notificador;

  private boolean leilaoIniciado = false;
  private int proximoId = 1;

  public ServicoLeilao (Consumer<String> notificador) {
    this.notificador = notificador;
  }

  public String listarProdutos() {
    synchronized(lock) {
      if (itens.isEmpty()){
        return "OK | Nenhum produto cadastrado no leilao";
      }

      StringBuilder sb = new StringBuilder("OK | ITENS");
      int ativos = 0;

      for (ItemLeilao item : itens.values()) {
        if (!item.isEncerrado()) {
          sb.append(" || ").append(item.toString());
          ativos++;

        }
        
      }

      if (ativos == 0){
        return "OK | Nenhum produto ativo no leilao no momento";
      }

      return sb.toString();
    }
  }

  public String cadastrarProduto (String idCliente, String nome, double valorInicial, double valorAlvo) {
    if (valorInicial < 0 || valorAlvo <= 0 || valorAlvo < valorInicial) {
      return "ERRO | Valores invalidos: verifiquem valor inicial e valor alvo.";
    }

    String mensagemBroadcast = null;
    String respostaSucesso = null;

    synchronized (lock) {
      if (itens.size() >= MAX_PRODUTOS) {
        return "ERRO | Limite de produtos atingido";
      }

      if (clientesCadastrados.contains(idCliente)) {
        return "ERRO | Cada cliente pode cadastrar apenas 01 produto.";
      }

      int id = proximoId++;
      ItemLeilao novoItem = new ItemLeilao (id, nome, idCliente, valorInicial, valorAlvo);
      itens.put(id, novoItem);
      clientesCadastrados.add(idCliente);

      if(!leilaoIniciado) {
        leilaoIniciado = true;
      }

      mensagemBroadcast = "NOVO ITEM | Item #" + id + " (" + nome + ") cadastrado por " + idCliente + " | Inicial: " + valorInicial + " | Alvo: " + valorAlvo;
      respostaSucesso = "OK | Produto cadastrado com ID " + id + ": " + nome + " (Alvo: " + valorAlvo + ")";

    }

    if (mensagemBroadcast != null && notificador != null) {
      notificador.accept(mensagemBroadcast);
    }

    return respostaSucesso;
  }

  private void agendarContagemItem(int idItem, int versaoEsperada) {
    agendador.schedule(() -> emitirAvisoEtapa(idItem, versaoEsperada, 1), SEGUNDOS_ATRASO, TimeUnit.SECONDS);
    agendador.schedule(() -> emitirAvisoEtapa(idItem, versaoEsperada, 2), SEGUNDOS_ATRASO * 2, TimeUnit.SECONDS);
    agendador.schedule(() -> emitirAvisoEtapa(idItem, versaoEsperada, 3), SEGUNDOS_ATRASO * 3, TimeUnit.SECONDS);
  }

  private void emitirAvisoEtapa (int idItem, int versaoEsperada, int etapa) {
    String mensagemEnviar = null;

    synchronized(lock) {
      ItemLeilao item = itens.get(idItem);
      if (item == null || item.isEncerrado() || item.getVersaoLance() != versaoEsperada) {
        return;
      }

      if (etapa == 1) {
        mensagemEnviar = "AVISO | Item #" + idItem + " (" + item.getNome() + "): Dou-lhe uma...";
      } else if (etapa == 2) {
        mensagemEnviar = "AVISO | Item #" + idItem + " (" + item.getNome() + "): Dou-lhe duas...";
      } else if (etapa == 3) {
        item.marcarEncerrado();
        mensagemEnviar = "ENCERRADO | Dou-lhe três! Vendido!! Produto " + item.getNome()
        + " pertence ao cliente " + item.getVencedorAtualId()
        + " pelo valor " + item.getMaiorLance() + ". Leilao encerrado!";
      }
    }

    if (mensagemEnviar != null && notificador != null) {
      notificador.accept(mensagemEnviar);
    }
  }

  public String registrarLance(String idCliente, int idItem, double valorLance) {
    synchronized(lock) {
      if (!leilaoIniciado) {
        return "ERRO | Leilao ainda nao iniciou. Aguardando primeiro produto.";
      }

      ItemLeilao item = itens.get(idItem);
      if (item == null) {
        return "ERRO | Item nao encontrado: " + idItem;
      }

      if (idCliente.equals(item.getDonoId())) {
        return "ERRO | Voce nao pode dar lance no proprio produto.";
      }

      boolean aceito = item.aplicarLance(idCliente, valorLance);
      if(!aceito) {
        return "ERRO | Lance deve ser maior que o lance atual (" + item.getMaiorLance() + ") ou item encerrado.";
      }

      int versaoAtual = item.getVersaoLance();
      if (item.valorAlvoAtingido()) {
        agendarContagemItem(idItem, versaoAtual);
      }

      return "OK | Novo maior lance no item #" + idItem + ": " + item.getMaiorLance()
      + " por " +idCliente;
    }
  }

  
}
