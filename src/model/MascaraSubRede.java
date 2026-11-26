package model;

import java.util.List;

public class MascaraSubRede {

    // Só existem 9 valores possíveis para um octeto de máscara de sub-rede!
    private static final List<Integer> VALORES_VALIDOS = List.of(0, 128, 192, 224, 240, 248, 252, 254, 255);

    private final int[] octetos = new int[4];
    private final int cidr;

    // Construtor 1: Recebe texto (pode ser "255.255.255.192" ou "/26" ou "26")
    public MascaraSubRede(String entrada) {
        if (entrada == null || entrada.isBlank()) {
            throw new IllegalArgumentException("A máscara não pode ser vazia.");
        }

        String texto = entrada.trim();

        // Se o usuário digitou "/26" ou apenas "26" (sem pontos), convertemos pelo CIDR
        if (!texto.contains(".")) {
            String numeroLimpo = texto.startsWith("/") ? texto.substring(1) : texto;
            int prefixo = Integer.parseInt(numeroLimpo);
            preencherPorCidr(prefixo);
            this.cidr = prefixo;
        } else {
            // Se digitou no formato "255.255.255.192"
            String[] partes = texto.split("\\.");
            if (partes.length != 4) {
                throw new IllegalArgumentException("A máscara deve ter 4 octetos (ex: 255.255.255.192) ou formato CIDR (ex: /26).");
            }

            boolean encontrouOctetoIncompleto = false;
            int somaBits = 0;

            for (int i = 0; i < 4; i++) {
                int valor = Integer.parseInt(partes[i].trim());

                if (!VALORES_VALIDOS.contains(valor)) {
                    throw new IllegalArgumentException("Valor inválido na máscara: " + valor
                            + ". Valores permitidos: " + VALORES_VALIDOS);
                }

                // Se o octeto anterior já era menor que 255, este aqui É OBRIGADO a ser 0
                if (encontrouOctetoIncompleto && valor != 0) {
                    throw new IllegalArgumentException("Máscara inválida (" + texto + "): os bits 1 devem ser contínuos da esquerda para a direita.");
                }

                if (valor < 255) {
                    encontrouOctetoIncompleto = true;
                }

                this.octetos[i] = valor;
                // Integer.bitCount conta quantos bits '1' existem no número!
                somaBits += Integer.bitCount(valor);
            }
            this.cidr = somaBits;
        }
    }

    // Construtor 2: Recebe o número CIDR direto (ex: 24, 26)
    public MascaraSubRede(int cidr) {
        preencherPorCidr(cidr);
        this.cidr = cidr;
    }

    // Transforma um CIDR (ex: 26) nos 4 octetos [255, 255, 255, 192]
    private void preencherPorCidr(int prefixo) {
        if (prefixo < 8 || prefixo > 30) {
            throw new IllegalArgumentException("Para cálculo de sub-redes com hosts, use um CIDR entre /8 e /30.");
        }

        int bitsRestantes = prefixo;
        for (int i = 0; i < 4; i++) {
            if (bitsRestantes >= 8) {
                this.octetos[i] = 255;
                bitsRestantes -= 8;
            } else if (bitsRestantes > 0) {
                // Ex: se sobraram 2 bits (como no /26), 256 - 2^(8-2) = 256 - 64 = 192
                this.octetos[i] = 256 - (int) Math.pow(2, 8 - bitsRestantes);
                bitsRestantes = 0;
            } else {
                this.octetos[i] = 0;
            }
        }
    }

    /**
     * Descobre em qual octeto (0, 1, 2 ou 3) o salto acontece.
     * É o último octeto diferente de 0 (ou se a máscara for /8, /16, /24 exata, onde termina a rede).
     */
    public int getIndiceOctetoInteressante() {
        for (int i = 0; i < 4; i++) {
            if (octetos[i] < 255) {
                // Se o octeto atual é 0 (ex: 255.255.255.0), o corte real da rede está no octeto anterior (ou nele mesmo se formos variar o último)
                // Mas quando fazemos sub-rede (ex: 255.255.255.192), o octeto < 255 e > 0 é o próprio octeto interessante!
                if (octetos[i] > 0) {
                    return i;
                } else {
                    // Caso de máscara cheia (/8, /16, /24): ex 255.255.255.0 -> o último 255 está em (i - 1)
                    return Math.max(0, i - 1);
                }
            }
        }
        return 3;
    }

    /**
     * O famoso cálculo do Salto (Magic Number): 256 - valor do octeto interessante
     */
    public int calcularSalto() {
        int indice = getIndiceOctetoInteressante();
        int valorOcteto = octetos[indice];
        // Se for máscara padrão cheia (255), 256 - 255 = 1 (a rede avança de 1 em 1 naquele octeto)
        return 256 - valorOcteto;
    }

    public int getOcteto(int indice) {
        return octetos[indice];
    }

    public int getCidr() {
        return cidr;
    }

    @Override
    public String toString() {
        return octetos[0] + "." + octetos[1] + "." + octetos[2] + "." + octetos[3] + " (/" + cidr + ")";
    }
}