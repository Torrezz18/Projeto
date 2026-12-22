package frontend;

import backend.Cientista;
import backend.Engenheiro;
import backend.Explorador;
import backend.Habitante;
import java.util.ArrayList;
import java.util.List;

/**
 * Ponto de entrada da Etapa 1: demonstração e validação da hierarquia
 * de Utilizador / Habitante (Cientista, Engenheiro, Explorador) e Consola base.
 */
public class Main {

    private final Consola consola;
    private final List<Habitante> habitantes;

    public Main() {
        this.consola = new Consola();
        this.habitantes = new ArrayList<>();
        carregarExemplosIniciais();
    }

    private void carregarExemplosIniciais() {
        habitantes.add(new Cientista("Dra. Ana Silva", "ana.silva@colonias.pt", "1234", "Astrobiologia"));
        habitantes.add(new Engenheiro("Eng. Pedro Costa", "pedro.costa@colonias.pt", "1234", "Energia Solar"));
        habitantes.add(new Explorador("Rui Oliveira", "rui.oliveira@colonias.pt", "1234"));
    }

    public void executar() {
        int opcao;
        do {
            consola.imprimirCabecalho("GESTÃO DE COLÓNIAS — ETAPA 1 (HIERARQUIA DE HABITANTES)");
            consola.escreverLinha("  1. Listar habitantes registados");
            consola.escreverLinha("  2. Registar novo habitante");
            consola.escreverLinha("  3. Testar autenticação de habitante");
            consola.escreverLinha("  4. Testar clone() e equals() de Object");
            consola.escreverLinha("  0. Sair");
            consola.imprimirSeparador();

            opcao = consola.lerInteiro("Opção: ", 0, 4);

            switch (opcao) {
                case 1:
                    listarHabitantes();
                    break;
                case 2:
                    registarHabitante();
                    break;
                case 3:
                    testarAutenticacao();
                    break;
                case 4:
                    testarCopiaEIgualdade();
                    break;
                case 0:
                    consola.escreverLinha("A encerrar...");
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void listarHabitantes() {
        consola.imprimirSubcabecalho("HABITANTES REGISTADOS");
        if (habitantes.isEmpty()) {
            consola.escreverLinha("Nenhum habitante registado.");
        } else {
            for (Habitante h : habitantes) {
                consola.escreverLinha("  " + h.toString());
            }
        }
        consola.pausar();
    }

    private void registarHabitante() {
        consola.imprimirSubcabecalho("REGISTAR NOVO HABITANTE");
        String nome = consola.lerStringNaoVazia("Nome completo: ");
        String email = consola.lerEmail("Email institucional: ");

        for (Habitante h : habitantes) {
            if (h.getEmail().equalsIgnoreCase(email)) {
                consola.escreverErro("Já existe um habitante com esse email.");
                consola.pausar();
                return;
            }
        }

        String password = consola.lerStringNaoVazia("Password: ");
        consola.escreverLinha("Tipo de habitante:");
        consola.escreverLinha("  1. Cientista");
        consola.escreverLinha("  2. Engenheiro");
        consola.escreverLinha("  3. Explorador");
        int tipo = consola.lerInteiro("Escolha (1-3): ", 1, 3);

        Habitante novo;
        if (tipo == 1) {
            String area = consola.lerStringNaoVazia("Área científica principal: ");
            novo = new Cientista(nome, email, password, area);
        } else if (tipo == 2) {
            String esp = consola.lerStringNaoVazia("Especialidade técnica: ");
            novo = new Engenheiro(nome, email, password, esp);
        } else {
            novo = new Explorador(nome, email, password);
        }

        habitantes.add(novo);
        consola.escreverSucesso("Habitante criado com ID automático " + novo.getId() + ".");
        consola.pausar();
    }

    private void testarAutenticacao() {
        consola.imprimirSubcabecalho("TESTE DE AUTENTICAÇÃO");
        String email = consola.lerEmail("Email institucional: ");
        String senha = consola.lerStringNaoVazia("Password: ");

        for (Habitante h : habitantes) {
            if (h.getEmail().equalsIgnoreCase(email)) {
                if (h.autenticar(senha)) {
                    consola.escreverSucesso("Autenticação válida para: " + h.getTipoUtilizador() + " - " + h.getNome());
                } else {
                    consola.escreverErro("Password incorreta.");
                }
                consola.pausar();
                return;
            }
        }
        consola.escreverErro("Email não encontrado.");
        consola.pausar();
    }

    private void testarCopiaEIgualdade() {
        consola.imprimirSubcabecalho("TESTE DE POLIMORFISMO, CLONE E EQUALS");
        if (habitantes.isEmpty()) {
            consola.escreverErro("Sem habitantes para testar.");
            consola.pausar();
            return;
        }
        Habitante original = habitantes.get(0);
        Habitante copia = original.clone();
        consola.escreverLinha("Original       : " + original);
        consola.escreverLinha("Clone          : " + copia);
        consola.escreverLinha("Mesma ref. ==  : " + (original == copia));
        consola.escreverLinha("equals()       : " + original.equals(copia));
        consola.pausar();
    }

    public static void main(String[] args) {
        new Main().executar();
    }
}
