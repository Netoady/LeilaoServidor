public class ItemLeilao {
  private final int id;
  private final String nome;
  private final String donoId;
  private final double valorInicial;
  private double maiorLance;
  private String vencedorAtualId;

  public ItemLeilao (int id, String nome, String donoId, double valorInicial) {
    this.id = id;
    this.nome = nome;
    this.donoId = donoId;
    this.valorInicial = valorInicial;
    this.maiorLance = valorInicial;
    this.vencedorAtualId = null;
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

  public boolean aplicarLance(String idCliente, double valorOferta) {
    if (idCliente == null || idCliente.equals(donoId)) {
      return false;
    }
    if (valorOferta <= maiorLance) {
      return false;
    }
    this.maiorLance = valorOferta;
    this.vencedorAtualId = idCliente;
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
