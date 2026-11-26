package ui;

import model.ClasseIP;
import model.EnderecoIPv4;
import model.MascaraSubRede;
import model.SubRede;
import service.CalculadoraSubRede;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuConsole {

    private final Scanner scanner = new Scanner(System.in);
    private final CalculadoraSubRede calculadora = new CalculadoraSubRede();

    public void iniciar() {
        int opcao = -1;

        while (opcao != 0) {
            exibirCabecalhoMenu();
            try {
                System.out.print(" Escolha uma opção: ");
                opcao = Integer.parseInt(scanner.nextLine().trim());
                System.out.println();

                switch (opcao) {
                    case 1 -> opcaoIdentificarClasse();
                    case 2 -> opcaoCalcularSaltoECapacidade();
                    case 3 -> opcaoListarTodasSubRedes();
                    case 4 -> opcaoPlanejarSubRedes();
                    case 5 -> opcaoSimularComunicacaoEntreDoisIPs();
                    case 0 -> System.out.println("Encerrando a Calculadora IPv4. Bons estudos!");
                    default -> System.out.println("⚠️ Opção inválida. Escolha entre 0 e 5.");
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Erro: Digite um número válido.");
            } catch (IllegalArgumentException e) {
                System.out.println("❌ Erro de validação: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void exibirCabecalhoMenu() {
        System.out.println("==========================================================");
        System.out.println("          🌐 CALCULADORA E PLANEJADOR IPv4 (JAVA)         ");
        System.out.println("==========================================================");
        System.out.println(" [1] Identificar Classe, Tipo (Público/Privado) e Padrão");
        System.out.println(" [2] Calcular Salto (Magic Number), Capacidade e Sub-rede Atual");
        System.out.println(" [3] Listar TODAS as Sub-redes Conectáveis do Bloco");
        System.out.println(" [4] Modo Planejamento: Escolher e Nomear Sub-redes para Criar");
        System.out.println(" [5] Simulador: Dois IPs conseguem se conectar na mesma rede?");
        System.out.println(" [0] Sair");
        System.out.println("==========================================================");
    }

    // --- OPÇÃO 1: Identificar Classe ---
    private void opcaoIdentificarClasse() {
        System.out.println("--- 1. IDENTIFICAÇÃO DE CLASSE IPv4 ---");
        EnderecoIPv4 ip = lerEnderecoIP("Digite o endereço IPv4 (ex: 192.168.10.5): ");
        ClasseIP classe = ip.getClasse();

        System.out.println("\n Resultado da Análise:");
        System.out.println(" • Endereço IP      : " + ip);
        System.out.println(" • 1º Octeto        : " + ip.getOcteto(0));
        System.out.println(" • Classe           : " + classe.getDescricao());
        System.out.println(" • Escopo           : " + (ip.isPrivado() ? "IP Privado (Rede Local / LAN)" : "IP Público / Especial"));

        if (classe.isPermiteSubRede()) {
            System.out.println(" • Máscara Padrão   : " + classe.getMascaraPadrao() + " (/" + classe.getCidrPadrao() + ")");
        } else {
            System.out.println(" • Observação       : Esta classe não utiliza máscara de sub-rede para hosts.");
        }
    }

    // --- OPÇÃO 2: Calcular Salto e Capacidade ---
    private void opcaoCalcularSaltoECapacidade() {
        System.out.println("--- 2. CÁLCULO DO SALTO E CAPACIDADE ---");
        EnderecoIPv4 ip = lerEnderecoIP("Digite o endereço IPv4 (ex: 192.168.10.70): ");
        MascaraSubRede mascara = lerMascara("Digite a Máscara (ex: 255.255.255.192 ou /26): ");

        calculadora.validarCompatibilidade(ip, mascara);

        int indiceInteressante = mascara.getIndiceOctetoInteressante();
        int valorOctetoMascara = mascara.getOcteto(indiceInteressante);
        int salto = mascara.calcularSalto();
        int bitsEmprestados = calculadora.calcularBitsEmprestados(ip, mascara);
        long totalSubRedes = calculadora.calcularTotalSubRedes(ip, mascara);
        long hostsPorRede = calculadora.calcularHostsPorSubRede(mascara);
        SubRede subRedeAtual = calculadora.descobrirSubRedeDoIP(ip, mascara);

        System.out.println("\n Passo a Passo do Cálculo:");
        System.out.println(" • Classe do IP           : " + ip.getClasse().getDescricao() + " (Padrão /" + ip.getClasse().getCidrPadrao() + ")");
        System.out.println(" • Máscara Informada      : " + mascara);
        System.out.println(" • Octeto Interessante    : " + (indiceInteressante + 1) + "º octeto (valor " + valorOctetoMascara + ")");
        System.out.println(" • Cálculo do Salto       : 256 - " + valorOctetoMascara + " = " + salto + " (as redes pulam de " + salto + " em " + salto + ")");
        System.out.println(" • Bits Emprestados       : " + bitsEmprestados + " bits -> Gera " + totalSubRedes + " sub-rede(s)");
        System.out.println(" • Hosts Válidos por Rede : " + hostsPorRede + " hosts conectáveis por sub-rede");

        System.out.println("\n Onde o IP " + ip + " está localizado:");
        System.out.println("   " + subRedeAtual);
    }

    // --- OPÇÃO 3: Listar Todas as Sub-redes ---
    private void opcaoListarTodasSubRedes() {
        System.out.println("--- 3. MAPA COMPLETO DE SUB-REDES ---");
        EnderecoIPv4 ip = lerEnderecoIP("Digite o IP base da rede (ex: 192.168.10.0): ");
        MascaraSubRede mascara = lerMascara("Digite a Máscara (ex: 255.255.255.192 ou /26): ");

        List<SubRede> subRedes = calculadora.gerarSubRedesDoBloco(ip, mascara);

        System.out.println("\n Lista de Sub-redes Geradas (Salto = " + mascara.calcularSalto() + " no "
                + (mascara.getIndiceOctetoInteressante() + 1) + "º octeto):");
        System.out.println("------------------------------------------------------------------------------------------------------");
        for (SubRede sr : subRedes) {
            System.out.println(sr);
        }
        System.out.println("------------------------------------------------------------------------------------------------------");
        System.out.println("Total no bloco: " + subRedes.size() + " sub-rede(s) | "
                + calculadora.calcularHostsPorSubRede(mascara) + " hosts válidos em cada uma.");
    }

    // --- OPÇÃO 4: Modo Planejamento (Escolher quais redes criar) ---
    private void opcaoPlanejarSubRedes() {
        System.out.println("--- 4. MODO PLANEJAMENTO: ESCOLHER E CRIAR SUB-REDES ---");
        EnderecoIPv4 ip = lerEnderecoIP("Digite o IP base do seu projeto (ex: 192.168.1.0): ");
        MascaraSubRede mascara = lerMascara("Digite a Máscara desejada (ex: 255.255.255.192 ou /26): ");

        List<SubRede> disponiveis = calculadora.gerarSubRedesDoBloco(ip, mascara);

        System.out.println("\nForam geradas " + disponiveis.size() + " sub-redes com "
                + calculadora.calcularHostsPorSubRede(mascara) + " hosts cada:");
        for (SubRede sr : disponiveis) {
            System.out.println("  [" + sr.getNumeroSubRede() + "] Rede: " + sr.getEnderecoRede()
                    + " (Hosts: " + sr.getPrimeiroHost() + " a " + sr.getUltimoHost() + ")");
        }

        List<SubRede> escolhidas = new ArrayList<>();
        String continuar = "S";

        while (continuar.equalsIgnoreCase("S")) {
            System.out.print("\nDigite o número da Sub-rede que deseja alocar (1 a " + disponiveis.size() + "): ");
            int indiceEscolhido = Integer.parseInt(scanner.nextLine().trim());

            if (indiceEscolhido < 1 || indiceEscolhido > disponiveis.size()) {
                System.out.println("⚠️ Número fora do intervalo!");
                continue;
            }

            SubRede selecionada = disponiveis.get(indiceEscolhido - 1);
            System.out.print("Dê um nome para essa rede (ex: Laboratório, Servidores, Financeiro): ");
            String nomeSetor = scanner.nextLine().trim();
            if (nomeSetor.isBlank()) {
                nomeSetor = "Rede Alocada #" + indiceEscolhido;
            }

            selecionada.setNomeSetor(nomeSetor);
            if (!escolhidas.contains(selecionada)) {
                escolhidas.add(selecionada);
            }

            System.out.print("Deseja escolher outra sub-rede deste bloco? (S/N): ");
            continuar = scanner.nextLine().trim();
        }

        System.out.println("\n PLANO DE ENDEREÇAMENTO FINALIZADO:");
        System.out.println("------------------------------------------------------------------------------------------------------");
        for (SubRede sr : escolhidas) {
            System.out.println(sr);
        }
        System.out.println("------------------------------------------------------------------------------------------------------");
    }

    // --- OPÇÃO 5: Simulador de Comunicação entre 2 IPs ---
    private void opcaoSimularComunicacaoEntreDoisIPs() {
        System.out.println("--- 5. SIMULADOR DE CONEXÃO DIRETA (MESMA SUB-REDE?) ---");
        EnderecoIPv4 ip1 = lerEnderecoIP("Digite o 1º Endereço IP (ex: 192.168.10.65): ");
        EnderecoIPv4 ip2 = lerEnderecoIP("Digite o 2º Endereço IP (ex: 192.168.10.120): ");
        MascaraSubRede mascara = lerMascara("Digite a Máscara usada pelos dois (ex: 255.255.255.192 ou /26): ");

        SubRede rede1 = calculadora.descobrirSubRedeDoIP(ip1, mascara);
        SubRede rede2 = calculadora.descobrirSubRedeDoIP(ip2, mascara);
        boolean mesmaRede = calculadora.estaoNaMesmaSubRede(ip1, ip2, mascara);

        System.out.println("\n Diagnóstico de Rede:");
        System.out.println(" • IP 1 (" + ip1 + ") pertence à -> Rede " + rede1.getEnderecoRede()
                + " (Broadcast " + rede1.getEnderecoBroadcast() + ")");
        System.out.println(" • IP 2 (" + ip2 + ") pertence à -> Rede " + rede2.getEnderecoRede()
                + " (Broadcast " + rede2.getEnderecoBroadcast() + ")");

        if (mesmaRede) {
            System.out.println("\n🟢 RESULTADO: ESTÃO NA MESMA SUB-REDE! Eles conseguem se comunicar diretamente via Switch.");
        } else {
            System.out.println("\n🔴 RESULTADO: ESTÃO EM SUB-REDES DIFERENTES! Eles precisam de um Roteador (Gateway) para se comunicar.");
        }
    }

    // Métodos auxiliares de leitura
    private EnderecoIPv4 lerEnderecoIP(String mensagem) {
        System.out.print(mensagem);
        return new EnderecoIPv4(scanner.nextLine());
    }

    private MascaraSubRede lerMascara(String mensagem) {
        System.out.print(mensagem);
        return new MascaraSubRede(scanner.nextLine());
    }
}