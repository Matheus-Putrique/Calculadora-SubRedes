package model;

public enum ClasseIP {

    CLASSE_A("Classe A", 1, 126, "255.0.0.0", 8, true),
    LOOPBACK("Reservado (Loopback)", 127, 127, "255.0.0.0", 8, false),
    CLASSE_B("Classe B", 128, 191, "255.255.0.0", 16, true),
    CLASSE_C("Classe C", 192, 223, "255.255.255.0", 24, true),
    CLASSE_D("Classe D (Multicast)", 224, 239, "Não possui", -1, false),
    CLASSE_E("Classe E (Experimental)", 240, 255, "Não possui", -1, false);

    private final String descricao;
    private final int minPrimeiroOcteto;
    private final int maxPrimeiroOcteto;
    private final String mascaraPadrao;
    private final int cidrPadrao;
    private final boolean permiteSubRede;

    ClasseIP(String descricao, int minPrimeiroOcteto, int maxPrimeiroOcteto,
             String mascaraPadrao, int cidrPadrao, boolean permiteSubRede) {
        this.descricao = descricao;
        this.minPrimeiroOcteto = minPrimeiroOcteto;
        this.maxPrimeiroOcteto = maxPrimeiroOcteto;
        this.mascaraPadrao = mascaraPadrao;
        this.cidrPadrao = cidrPadrao;
        this.permiteSubRede = permiteSubRede;
    }
    
    public static ClasseIP identificarPorPrimeiroOcteto(int primeiroOcteto) {
        if (primeiroOcteto == 0) {
            throw new IllegalArgumentException("O primeiro octeto 0 é reservado para rota padrão/rede atual.");
        }
        for (ClasseIP classe : values()) {
            if (primeiroOcteto >= classe.minPrimeiroOcteto && primeiroOcteto <= classe.maxPrimeiroOcteto) {
                return classe;
            }
        }
        throw new IllegalArgumentException("Primeiro octeto inválido: " + primeiroOcteto);
    }

    public String getDescricao() {
        return descricao;
    }

    public String getMascaraPadrao() {
        return mascaraPadrao;
    }

    public int getCidrPadrao() {
        return cidrPadrao;
    }

    public boolean isPermiteSubRede() {
        return permiteSubRede;
    }
}