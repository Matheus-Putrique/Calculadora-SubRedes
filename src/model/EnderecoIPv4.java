package model;

public class EnderecoIPv4 {

    // Array fixo de 4 posições para guardar os 4 octetos (ex: [192, 168, 10, 0])
    private final int[] octetos = new int[4];

    public EnderecoIPv4(String ipTexto) {
        if (ipTexto == null || ipTexto.isBlank()) {
            throw new IllegalArgumentException("O endereço IP não pode ser vazio.");
        }
        
        String[] partes = ipTexto.trim().split("\\.");

        if (partes.length != 4) {
            throw new IllegalArgumentException("Formato inválido. O IP deve ter 4 octetos (ex: 192.168.1.0).");
        }

        for (int i = 0; i < 4; i++) {
            try {
                int valor = Integer.parseInt(partes[i].trim());
                validarFaixaOcteto(valor);
                this.octetos[i] = valor;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("O octeto '" + partes[i] + "' não é um número válido.");
            }
        }
    }

    public EnderecoIPv4(int oct1, int oct2, int oct3, int oct4) {
        int[] valores = {oct1, oct2, oct3, oct4};
        for (int i = 0; i < 4; i++) {
            validarFaixaOcteto(valores[i]);
            this.octetos[i] = valores[i];
        }
    }

    private void validarFaixaOcteto(int valor) {
        if (valor < 0 || valor > 255) {
            throw new IllegalArgumentException("Octeto fora do limite (0 a 255): " + valor);
        }
    }

    public int getOcteto(int indice) {
        return this.octetos[indice];
    }

    public int[] getOctetos() {
        return this.octetos.clone();
    }


    public ClasseIP getClasse() {
        return ClasseIP.identificarPorPrimeiroOcteto(this.octetos[0]);
    }


    public boolean isPrivado() {
        int oct1 = octetos[0];
        int oct2 = octetos[1];

        if (oct1 == 10) return true; // 10.0.0.0 a 10.255.255.255
        if (oct1 == 172 && (oct2 >= 16 && oct2 <= 31)) return true; // 172.16.0.0 a 172.31.255.255
        if (oct1 == 192 && oct2 == 168) return true; // 192.168.0.0 a 192.168.255.255
        return false;
    }

    @Override
    public String toString() {
        return octetos[0] + "." + octetos[1] + "." + octetos[2] + "." + octetos[3];
    }
}