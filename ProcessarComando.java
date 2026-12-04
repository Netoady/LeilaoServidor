public class ProcessarComando {

  private final ServicoLeilao servidor;

  public ProcessarComando (ServicoLeilao servidor) {
    this.servidor = servidor;
  }

  private String despacharAcao(String idCliente, String acao, String [] partes) {
      switch (acao) {
        case "CADASTRAR":
          return lidarCadastro(idCliente, partes);
        case "LISTAR":
          return servidor.listarProdutos();
        case "LANCE":
          return lidarLance(idCliente, partes);
        default:
          return "ERRO | Comando Desconhecido: " + acao;
      }
    }

    private String lidarCadastro(String idCliente, String [] partes) {
      if (partes.length < 4) {
        return "ERRO | Uso: CADASTRAR | Nome | ValorInicial | ValorAlvo";
      }

      String nome = partes[1].trim();
      if(nome.isEmpty()) {
        return "ERRO | Nome do produto não pode ser vazio.";
      }

      try {
        double valorInicial = Double.parseDouble(partes[2].trim().replace(",","."));
        double valorAlvo = Double.parseDouble(partes[3].trim().replace(",","."));
        return servidor.cadastrarProduto(idCliente, nome, valorInicial, valorAlvo);
      } catch (NumberFormatException e) {
          return "ERRO | Valor inicial inválido.";
      }
    }

    private String lidarLance (String idCliente, String[] partes) {
      if (partes.length < 3) {
        return "ERRO | Uso: LANCE | IdItem | Valor";
      }

      try {
        int IdItem = Integer.parseInt(partes[1].trim());
        double valorLance = Double.parseDouble(partes[2].trim().replace(",","."));
        return servidor.registrarLance(idCliente,IdItem,valorLance);
      } catch (NumberFormatException e) {
          return "ERRO | Id do item ou valor invalido";
      }
    }

  public String processar (String idCliente, String comandoBruto) {
    if (comandoBruto == null || comandoBruto.trim().isEmpty()) {
      return "Erro | Comando Vazio";
    }

    String[] partes = comandoBruto.trim().split("\\|");
    String acao = partes[0].trim().toUpperCase();

    return despacharAcao (idCliente, acao, partes);

    
  }
  
}
