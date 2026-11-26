package service;

import model.ClasseIP;
import model.EnderecoIPv4;
import model.MascaraSubRede;
import model.SubRede;

import java.util.ArrayList;
import java.util.List;

public class CalculadoraSubRede {

    // 1. Valida se o IP e a Máscara podem trabalhar juntos
    public void validarCompatibilidade(EnderecoIPv4 ip, MascaraSubRede mascara) {
        ClasseIP classe = ip.getClasse();

        if (!classe.isPermiteSubRede()) {
            throw new IllegalArgumentException("O IP " + ip + " pertence à " + classe.getDescricao()
                    + " e não permite divisão em sub-redes/hosts.");
        }

        if (mascara.getCidr() < classe.getCidrPadrao()) {
            throw new IllegalArgumentException("A máscara /" + mascara.getCidr()
                    + " é menor que a máscara padrão da " + classe.getDescricao()
                    + " (/" + classe.getCidrPadrao() + ").");
        }
    }

    // 2. Quantos bits foram emprestados da porção de host para criar sub-redes
    public int calcularBitsEmprestados(EnderecoIPv4 ip, MascaraSubRede mascara) {
        validarCompatibilidade(ip, mascara);
        return mascara.getCidr() - ip.getClasse().getCidrPadrao();
    }

    // 3. Total de sub-redes possíveis = 2^(bits emprestados)
    public long calcularTotalSubRedes(EnderecoIPv4 ip, MascaraSubRede mascara) {
        int bitsEmprestados = calcularBitsEmprestados(ip, mascara);
        return (long) Math.pow(2, bitsEmprestados);
    }

    // 4. Total de hosts válidos por sub-rede = 2^(32 - CIDR) - 2
    public long calcularHostsPorSubRede(MascaraSubRede mascara) {
        int bitsHost = 32 - mascara.getCidr();
        return (long) Math.pow(2, bitsHost) - 2;
    }

    /**
     * 5. Gera a lista de sub-redes aplicando a regra do SALTO no octeto interessante!
     * Exemplo: IP 192.168.10.0 com máscara 255.255.255.192 (/26)
     * -> Octeto interessante = índice 3 (4º octeto)
     * -> Salto = 64
     * -> Gera as redes 0, 64, 128 e 192.
     */
    public List<SubRede> gerarSubRedesDoBloco(EnderecoIPv4 ip, MascaraSubRede mascara) {
        validarCompatibilidade(ip, mascara);

        List<SubRede> lista = new ArrayList<>();
        int indiceInteressante = mascara.getIndiceOctetoInteressante();
        int salto = mascara.calcularSalto();

        // Copiamos os octetos do IP base
        int[] base = ip.getOctetos();

        // Tudo que estiver à direita do octeto interessante começa zerado
        for (int i = indiceInteressante; i < 4; i++) {
            base[i] = 0;
        }

        int contador = 1;

        // O laço clássico do Salto: começa em 0, vai até < 256, pulando de 'salto' em 'salto'
        for (int valorAtual = 0; valorAtual < 256; valorAtual += salto) {

            // --- A. Montando o Endereço de REDE ---
            int[] octRede = base.clone();
            octRede[indiceInteressante] = valorAtual;
            // Octetos à direita do interessante na Rede são sempre 0
            for (int i = indiceInteressante + 1; i < 4; i++) {
                octRede[i] = 0;
            }

            // --- B. Montando o Endereço de BROADCAST ---
            int[] octBroadcast = base.clone();
            // No octeto interessante, o broadcast é (próxima rede - 1) -> (valorAtual + salto - 1)
            octBroadcast[indiceInteressante] = (valorAtual + salto) - 1;
            // Octetos à direita do interessante no Broadcast ficam cheios (255)
            // Ex: Classe B 172.16.0.0 /20 (salto 16 no 3º octeto) -> Broadcast é 172.16.15.255!
            for (int i = indiceInteressante + 1; i < 4; i++) {
                octBroadcast[i] = 255;
            }

            // --- C. Montando o PRIMEIRO HOST (Rede + 1 no último octeto) ---
            int[] octPrimeiroHost = octRede.clone();
            octPrimeiroHost[3] = octRede[3] + 1;

            // --- D. Montando o ÚLTIMO HOST (Broadcast - 1 no último octeto) ---
            int[] octUltimoHost = octBroadcast.clone();
            octUltimoHost[3] = octBroadcast[3] - 1;

            // Criamos os objetos EnderecoIPv4 e adicionamos a SubRede na lista
            EnderecoIPv4 endRede = new EnderecoIPv4(octRede[0], octRede[1], octRede[2], octRede[3]);
            EnderecoIPv4 primeiroHost = new EnderecoIPv4(octPrimeiroHost[0], octPrimeiroHost[1], octPrimeiroHost[2], octPrimeiroHost[3]);
            EnderecoIPv4 ultimoHost = new EnderecoIPv4(octUltimoHost[0], octUltimoHost[1], octUltimoHost[2], octUltimoHost[3]);
            EnderecoIPv4 endBroadcast = new EnderecoIPv4(octBroadcast[0], octBroadcast[1], octBroadcast[2], octBroadcast[3]);

            lista.add(new SubRede(contador, endRede, primeiroHost, ultimoHost, endBroadcast));
            contador++;
        }

        return lista;
    }

    /**
     * 6. Descobre exatamente em qual SubRede um determinado IP cai.
     */
    public SubRede descobrirSubRedeDoIP(EnderecoIPv4 ip, MascaraSubRede mascara) {
        List<SubRede> subRedes = gerarSubRedesDoBloco(ip, mascara);
        int indiceInteressante = mascara.getIndiceOctetoInteressante();
        int valorOctetoIP = ip.getOcteto(indiceInteressante);

        for (SubRede sr : subRedes) {
            int inicio = sr.getEnderecoRede().getOcteto(indiceInteressante);
            int fim = sr.getEnderecoBroadcast().getOcteto(indiceInteressante);

            if (valorOctetoIP >= inicio && valorOctetoIP <= fim) {
                return sr;
            }
        }
        return subRedes.get(0);
    }

    /**
     * 7. Simulador: Verifica se dois IPs estão na mesma sub-rede (conseguem se comunicar diretamente)
     */
    public boolean estaoNaMesmaSubRede(EnderecoIPv4 ip1, EnderecoIPv4 ip2, MascaraSubRede mascara) {
        int indiceInteressante = mascara.getIndiceOctetoInteressante();

        // 1º: Todos os octetos ANTES do octeto interessante precisam ser idênticos
        for (int i = 0; i < indiceInteressante; i++) {
            if (ip1.getOcteto(i) != ip2.getOcteto(i)) {
                return false;
            }
        }

        // 2º: No octeto interessante, os dois devem cair no mesmo bloco de salto
        SubRede redeIp1 = descobrirSubRedeDoIP(ip1, mascara);
        SubRede redeIp2 = descobrirSubRedeDoIP(ip2, mascara);

        return redeIp1.getNumeroSubRede() == redeIp2.getNumeroSubRede();
    }
}