package frontend;

import backend.Utilizador;
import java.util.Scanner;

/**
 * Classe utilitária do front-end para entrada e saída em modo de texto,
 * garantindo leitura segura e tratamento de erros de introdução do utilizador.
 */
public class Consola {

    private final Scanner scanner;

    public Consola() {
        this.scanner = new Scanner(System.in);
    }

    public void imprimirCabecalho(String titulo) {
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("  " + titulo);
        System.out.println("================================================================================");
    }

    public void imprimirSubcabecalho(String subtitulo) {
        System.out.println();
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  " + subtitulo);
        System.out.println("--------------------------------------------------------------------------------");
    }

    public void imprimirSeparador() {
        System.out.println("--------------------------------------------------------------------------------");
    }

    public void escreverLinha(String mensagem) {
        System.out.println(mensagem);
    }

    public void escreverErro(String mensagem) {
        System.out.println("[ERRO] " + mensagem);
    }

    public void escreverSucesso(String mensagem) {
        System.out.println("[SUCESSO] " + mensagem);
    }

    /**
     * Lê um número inteiro válido, repetindo enquanto a entrada for inválida.
     */
    public int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                escreverErro("Entrada inválida. Introduza um número inteiro.");
            }
        }
    }

    /**
     * Lê um número inteiro dentro do intervalo [min, max].
     */
    public int lerInteiro(String mensagem, int min, int max) {
        while (true) {
            int valor = lerInteiro(mensagem);
            if (valor >= min && valor <= max) {
                return valor;
            }
            escreverErro("Opção fora do intervalo permitido (" + min + " a " + max + ").");
        }
    }

    /**
     * Lê uma cadeia de texto não vazia.
     */
    public String lerStringNaoVazia(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String linha = scanner.nextLine().trim();
            if (!linha.isEmpty()) {
                return linha;
            }
            escreverErro("Este campo não pode ficar vazio.");
        }
    }

    /**
     * Lê texto opcional (pode ficar vazio se o utilizador apenas premir ENTER).
     */
    public String lerStringOpcional(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    /**
     * Lê e valida o formato básico de um email institucional.
     */
    public String lerEmail(String mensagem) {
        while (true) {
            String email = lerStringNaoVazia(mensagem);
            if (Utilizador.validarFormatoEmail(email)) {
                return email;
            }
            escreverErro("Email inválido. Exemplo esperado: nome@colonias.pt");
        }
    }

    /**
     * Pede confirmação Sim/Não (S/N).
     */
    public boolean lerConfirmacao(String mensagem) {
        while (true) {
            System.out.print(mensagem + " (S/N): ");
            String resposta = scanner.nextLine().trim().toUpperCase();
            if (resposta.equals("S") || resposta.equals("SIM")) {
                return true;
            }
            if (resposta.equals("N") || resposta.equals("NAO") || resposta.equals("NÃO")) {
                return false;
            }
            escreverErro("Responda com 'S' ou 'N'.");
        }
    }

    public void pausar() {
        System.out.println();
        System.out.print("Prima ENTER para continuar...");
        scanner.nextLine();
    }
}
