package model;

public class SubRede {

    private final int numeroSubRede;
    private final EnderecoIPv4 enderecoRede;
    private final EnderecoIPv4 primeiroHost;
    private final EnderecoIPv4 ultimoHost;
    private final EnderecoIPv4 enderecoBroadcast;
    private String nomeSetor; // Usado quando o usuário quiser escolher e nomear as redes que vai criar

    public SubRede(int numeroSubRede, EnderecoIPv4 enderecoRede, EnderecoIPv4 primeiroHost,
                   EnderecoIPv4 ultimoHost, EnderecoIPv4 enderecoBroadcast) {
        this.numeroSubRede = numeroSubRede;
        this.enderecoRede = enderecoRede;
        this.primeiroHost = primeiroHost;
        this.ultimoHost = ultimoHost;
        this.enderecoBroadcast = enderecoBroadcast;
        this.nomeSetor = "Disponível";
    }

    public int getNumeroSubRede() {
        return numeroSubRede;
    }

    public EnderecoIPv4 getEnderecoRede() {
        return enderecoRede;
    }

    public EnderecoIPv4 getPrimeiroHost() {
        return primeiroHost;
    }

    public EnderecoIPv4 getUltimoHost() {
        return ultimoHost;
    }

    public EnderecoIPv4 getEnderecoBroadcast() {
        return enderecoBroadcast;
    }

    public String getNomeSetor() {
        return nomeSetor;
    }

    public void setNomeSetor(String nomeSetor) {
        this.nomeSetor = nomeSetor;
    }

    @Override
    public String toString() {
        return String.format("Sub-rede #%02d [%-15s] | Rede: %-15s | Hosts: %-15s até %-15s | Broadcast: %-15s",
                numeroSubRede, nomeSetor, enderecoRede, primeiroHost, ultimoHost, enderecoBroadcast);
    }
}