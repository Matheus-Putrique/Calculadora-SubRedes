# 🌐 Calculadora e Planejador de Sub-redes IPv4 em Java

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Redes de Computadores](https://img.shields.io/badge/Redes-IPv4%20%7C%20CIDR%20%7C%20Sub--redes-0078D4?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Conclu%C3%ADdo-2EA44F?style=for-the-badge)

Uma aplicação interativa de console em **Java (POO)** desenvolvida para calcular **sub-redes IPv4**, identificar classes de endereçamento, descobrir o **Salto (Magic Number)**, planejar a alocação de blocos de rede por setores e simular se dois hosts conseguem se comunicar diretamente na mesma sub-rede.

---

## 💡 Inspiração

Este projeto nasceu durante meus estudos de **Redes de Computadores**, fortemente inspirado pelas aulas do curso de **Redes de Computadores do [Curso em Vídeo](https://www.cursoemvideo.com/)** (Prof. Gustavo Guanabara e Prof. Alfredo Júnior) e pela resolução de questões práticas de cálculo de sub-redes, salto, endereço de rede, intervalo de hosts úteis e broadcast.

A ideia foi transformar a teoria vista no papel — especialmente a famosa regra do **Salto (`256 - octeto interessante da máscara`)** — em um software real, estruturado em camadas e com validações completas de engenharia de software.

---

## ✨ Funcionalidades do Sistema

O sistema possui um **Menu Console Propositivo** com 5 ferramentas principais:

1. **🔍 Identificador de Classe, Escopo e Padrão (`[1]`)**
   - Analisa o 1º octeto e identifica automaticamente se o IP pertence à **Classe A, B, C, D (Multicast), E (Experimental)** ou faixa reservada de **Loopback (`127.x.x.x`)**.
   - Reconhece se o endereço é um **IP Privado (LAN - RFC 1918)** ou **IP Público**.
   - Informa a máscara padrão (`/8`, `/16` ou `/24`).

2. **🧮 Calculadora de Salto (Magic Number) e Capacidade (`[2]`)**
   - Aceita máscaras tanto em **notação decimal** (`255.255.255.192`) quanto em **notação CIDR** (`/26` ou `26`).
   - Mostra o passo a passo didático da conta:
     - Qual é o **octeto interessante** onde ocorre a divisão;
     - O cálculo do **Salto**: `256 - valor_do_octeto_interessante`;
     - Quantidade de **bits emprestados**;
     - Total de **sub-redes geradas** ($2^{\text{bits emprestados}}$);
     - Total de **hosts válidos por sub-rede** ($2^{\text{bits de host}} - 2$).
   - Localiza exatamente a qual sub-rede o IP informado pertence.

3. **📋 Mapeamento Completo de Sub-redes do Bloco (`[3]`)**
   - Gera a tabela completa de todas as sub-redes possíveis do bloco (suportando divisões no 2º, 3º ou 4º octeto — Classes A, B e C), exibindo:
     - **Endereço de Rede**
     - **Primeiro Host Válido**
     - **Último Host Válido**
     - **Endereço de Broadcast**

4. **🏗️ Modo Planejamento: Alocação de Sub-redes por Setor (`[4]`)**
   - Permite que o usuário escolha quais sub-redes do bloco deseja ativar/reservar e batize cada uma com o nome do departamento (ex: *Servidores*, *Laboratório TI*, *Financeiro*, *Wi-Fi Visitantes*), gerando um plano de endereçamento organizado ao final.

5. **🖧 Simulador de Conexão Direta entre Dois IPs (`[5]`)**
   - Recebe dois endereços IP e uma máscara de sub-rede e diagnostica se ambos pertencem ao mesmo bloco de salto (comunicação direta via **Switch**) ou se estão separados por fronteira de sub-rede (exigindo um **Roteador / Gateway**).

---

## 🏛️ Arquitetura do Projeto

O código foi organizado aplicando **Programação Orientada a Objetos (POO)** e separação clara de responsabilidades:

```text
src/
 ├── model/
 │    ├── ClasseIP.java           # Enum com metadados e regras das Classes A, B, C, D, E e Loopback
 │    ├── EnderecoIPv4.java       # Encapsulamento, parsing e validação dos 4 octetos (0 a 255) e RFC 1918
 │    ├── MascaraSubRede.java     # Conversão Decimal <-> CIDR, validação de bits contínuos e cálculo do Salto
 │    └── SubRede.java            # Entidade que representa cada sub-rede (Rede, Hosts, Broadcast e Setor)
 ├── service/
 │    └── CalculadoraSubRede.java # Motor matemático de geração de blocos, capacidade e verificação de pertencimento
 ├── ui/
 │    └── MenuConsole.java        # Interface interativa de linha de comando com tratamento de exceções
 └── Main.java                    # Ponto de entrada da aplicação
```

---

## 🖥️ Exemplo de Uso

### Cálculo de Salto e Sub-rede (`192.168.10.70` com máscara `255.255.255.192` / `/26`)

```text
🧮 Passo a Passo do Cálculo:
 • Classe do IP           : Classe C (Padrão /24)
 • Máscara Informada      : 255.255.255.192 (/26)
 • Octeto Interessante    : 4º octeto (valor 192)
 • Cálculo do Salto       : 256 - 192 = 64 (as redes pulam de 64 em 64)
 • Bits Emprestados       : 2 bits -> Gera 4 sub-rede(s)
 • Hosts Válidos por Rede : 62 hosts conectáveis por sub-rede

📍 Onde o IP 192.168.10.70 está localizado:
   Sub-rede #02 [Disponível     ] | Rede: 192.168.10.64   | Hosts: 192.168.10.65   até 192.168.10.126  | Broadcast: 192.168.10.127
```

### Tabela de Sub-redes Geradas (`/26`)

```text
------------------------------------------------------------------------------------------------------
Sub-rede #01 [Disponível     ] | Rede: 192.168.10.0    | Hosts: 192.168.10.1    até 192.168.10.62   | Broadcast: 192.168.10.63  
Sub-rede #02 [Disponível     ] | Rede: 192.168.10.64   | Hosts: 192.168.10.65   até 192.168.10.126  | Broadcast: 192.168.10.127 
Sub-rede #03 [Disponível     ] | Rede: 192.168.10.128  | Hosts: 192.168.10.129  até 192.168.10.190  | Broadcast: 192.168.10.191 
Sub-rede #04 [Disponível     ] | Rede: 192.168.10.192  | Hosts: 192.168.10.193  até 192.168.10.254  | Broadcast: 192.168.10.255 
------------------------------------------------------------------------------------------------------
```

---

## 🛡️ Validações Implementadas

- Bloqueio de octetos fora do intervalo `0 - 255` ou formatos fora do padrão `x.x.x.x`;
- Validação estrita dos 9 valores possíveis em octetos de máscara (`0, 128, 192, 224, 240, 248, 252, 254, 255`);
- Verificação de **continuidade de bits `1`** na máscara (impede máscaras inválidas como `255.192.255.0`);
- Verificação de compatibilidade entre a **Classe do IP** e o **prefixo CIDR** (impede aplicar uma máscara menor que a padrão da classe);
- Tratamento específico para **Classes D (Multicast)**, **E (Experimental)** e **Loopback (`127.x.x.x`)**.

---

## 🚀 Como Executar Localmente

1. Clone este repositório:
   ```bash
   git clone https://github.com/Matheus-Putrique/Calculadora-SubRedes.git
   ```
2. Abra a pasta do projeto no **IntelliJ IDEA** (ou compile via terminal):
   ```bash
   cd Calculadora-SubRedes/src
   javac Main.java
   java Main
   ```

---

## 👨‍💻 Autor

Desenvolvido por **Matheus Putrique** durante os estudos práticos de **Java** e **Redes de Computadores**.
