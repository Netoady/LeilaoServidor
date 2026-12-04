public class ItemLeilao {
  private final int id;
  private final String nome;
  private final String donoId;
  private final double valorInicial;
  private double maiorLance;
  private String vencedorAtualId;
  private final double valorAlvo;
  private boolean encerrado;
  private int versaoLance;

  public ItemLeilao (int id, String nome, String donoId, double valorInicial, double valorAlvo) {
    this.id = id;
    this.nome = nome;
    this.donoId = donoId;
    this.valorInicial = valorInicial;
    this.maiorLance = valorInicial;
    this.vencedorAtualId = null;
    this.valorAlvo = valorAlvo;
    this.encerrado = false;
    this.versaoLance = 0;
  }

  public int getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public String getDonoId(){
    return donoId;
  }

  public double getMaiorLance() {
    return maiorLance;
  }

  public String getVencedorAtualId() {
    return vencedorAtualId;
  }

  public double getValorAlvo() {
    return valorAlvo;
  }

  public boolean isEncerrado() {
    return encerrado;
  }

  public void marcarEncerrado() {
    this.encerrado = true;
  }

  public int getVersaoLance() {
    return versaoLance;
  }

  public boolean valorAlvoAtingido() {
    return !encerrado && vencedorAtualId != null && maiorLance >=valorAlvo;
  }

  public boolean aplicarLance(String idCliente, double valorOferta) {
    if (encerrado) {
      return encerrado;
    }

    if (idCliente == null || idCliente.equals(donoId)) {
      return false;
    }
    if (valorOferta <= maiorLance) {
      return false;
    }
    this.maiorLance = valorOferta;
    this.vencedorAtualId = idCliente;
    this.versaoLance++;
    return true;
  }

  @Override
  public String toString() {
    String lider = (vencedorAtualId == null) ? "Nenhum" : vencedorAtualId;
    return "Item #" + id + " | " + nome
            + " | Dono: " + donoId
            + " | Maior lance: " + maiorLance
            + " | Lider: " + lider;
  }

  
}
