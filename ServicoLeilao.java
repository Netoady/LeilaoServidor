import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ServicoLeilao {

  private static final int MAX_PRODUTOS = 3;

  private final Object lock = new Object();
  private final Map<Integer, ItemLeilao> itens = new LinkedHashMap<>();
  private final Set<String> clientesCadastrados = new HashSet<>();

  private boolean leilaoIniciado = false;
  private int proximoId = 1;

  public String listarProdutos() {
    synchronized(lock) {
      if (itens.isEmpty()){
        return "OK | Nenhum produto cadastrado no leilao";
      }

      StringBuilder sb = new StringBuilder("OK | ITENS");
      for (ItemLeilao item : itens.values()) {
        sb.append(" || ").append(item.toString());
      }
      return sb.toString();
    }
  }

  public String cadastrarProduto (String idCliente, String nome, double valorInicial) {
    if (valorInicial < 0) {
      return "ERRO | Valor inicial nao pode ser negativo!";
    }

    synchronized (lock) {
      if (itens.size() >= MAX_PRODUTOS) {
        return "ERRO | Limite de produtos atingido";
      }

      if (clientesCadastrados.contains(idCliente)) {
        return "ERRO | Cada cliente pode cadastrar apenas 01 produto.";
      }

      int id = proximoId++;
      ItemLeilao novoItem = new ItemLeilao (id, nome, idCliente, valorInicial);
      itens.put(id, novoItem);
      clientesCadastrados.add(idCliente);

      if(!leilaoIniciado) {
        leilaoIniciado = true;
      }

      return "OK | Produto cadastrado com ID " + id + ": " + nome;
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
        return "ERRO | Lance deve ser maior que o lance atual (" + item.getMaiorLance() + ")";
      }

      return "OK | Novo maior lance no item #" + idItem + ": " + item.getMaiorLance()
      + " por " +idCliente;
    }
  }

  
}
