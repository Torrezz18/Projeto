package frontend;

import java.io.File;
import java.io.IOException;
import java.util.NoSuchElementException;
import backend.Administrador;
import backend.GestorColonia;
import backend.Habitante;
import backend.Sistema;

/**
 * Ponto de entrada da Etapa 6: autenticação de Gestor de Colónia e Administrador
 * com acesso aos respetivos menus.
 */
public class Main {

    private static final String FICHEIRO_DADOS = "dados_colonias.dat";

    private Sistema sistema;
    private final Consola consola;

    public Main() {
        this.consola = new Consola();
    }

    /**
     * Carrega os dados gravados ou, no primeiro arranque, cria os dados iniciais.
     *
     * @return false se o programa não puder continuar em segurança
     */
    private boolean iniciarDados() {
        File ficheiro = new File(FICHEIRO_DADOS);
        if (ficheiro.exists()) {
            try {
                sistema = Sistema.carregarDados(FICHEIRO_DADOS);
                consola.escreverSucesso("Dados carregados de " + FICHEIRO_DADOS + ".");
                return true;
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                consola.escreverErro("Não foi possível ler " + FICHEIRO_DADOS + ".");
                consola.escreverLinha("O ficheiro não foi alterado. Mova-o ou apague-o para começar de novo.");
                return false;
            }
        }

        sistema = new Sistema();
        if (consola.lerConfirmacao("Primeiro arranque. Carregar dados de demonstração?")) {
            sistema.carregarDadosBaseIniciais();
            consola.escreverLinha("Contas de demonstração: password 1234 (administrador: admin123).");
        } else {
            sistema.criarAdministradorInicial();
            consola.escreverLinha("Administrador inicial: admin@colonias.pt / admin123");
        }
        guardar();
        return true;
    }

    private boolean guardar() {
        try {
            sistema.guardarDados(FICHEIRO_DADOS);
            return true;
        } catch (IOException e) {
            consola.escreverErro("Não foi possível guardar os dados: " + e.getMessage());
            return false;
        }
    }

    public void executar() {
        if (!iniciarDados()) {
            return;
        }
        // Garante a gravação mesmo que o programa seja interrompido (ex.: Ctrl+C).
        Thread gravacaoFinal = new Thread(() -> guardar());
        Runtime.getRuntime().addShutdownHook(gravacaoFinal);

        int opcao;
        do {
            consola.imprimirCabecalho("SISTEMA DE GESTÃO DE COLÓNIAS E MISSÕES PLANETÁRIAS");
            consola.escreverLinha("  1. Autenticar-se como Gestor de Colónia");
            consola.escreverLinha("  2. Autenticar-se como Administrador");
            consola.escreverLinha("  3. Autenticar-se como Habitante");
            consola.escreverLinha("  4. Consultar contas registadas no sistema (Ajuda de Login)");
            consola.escreverLinha("  5. Guardar dados");
            consola.escreverLinha("  0. Sair");
            consola.imprimirSeparador();

            opcao = consola.lerInteiro("Escolha uma opção: ", 0, 5);

            switch (opcao) {
                case 1:
                    loginGestor();
                    guardar();
                    break;
                case 2:
                    loginAdministrador();
                    guardar();
                    break;
                case 3:
                    loginHabitante();
                    guardar();
                    break;
                case 4:
                    mostrarContasRegistadas();
                    break;
                case 5:
                    if (guardar()) {
                        consola.escreverSucesso("Gravação concluída.");
                    }
                    consola.pausar();
                    break;
                case 0:
                    consola.escreverLinha("A encerrar o sistema...");
                    break;
                default:
                    break;
            }
        } while (opcao != 0);
    }

    private void loginGestor() {
        consola.imprimirSubcabecalho("AUTENTICAÇÃO DE GESTOR DE COLÓNIA");
        String identificador = consola.lerStringNaoVazia("Email ou ID do Gestor: ");
        String password = consola.lerStringNaoVazia("Password: ");

        GestorColonia gestor = sistema.autenticarGestor(identificador, password);
        if (gestor == null) {
            consola.escreverErro("Credenciais inválidas.");
            consola.pausar();
            return;
        }

        consola.escreverSucesso("Bem-vindo(a), " + gestor.getNome() + "!");
        new MenuGestor(sistema, consola, gestor).executar();
    }

    private void loginAdministrador() {
        consola.imprimirSubcabecalho("AUTENTICAÇÃO DE ADMINISTRADOR");
        String identificador = consola.lerStringNaoVazia("Email ou ID do Administrador: ");
        String password = consola.lerStringNaoVazia("Password: ");

        Administrador admin = sistema.autenticarAdministrador(identificador, password);
        if (admin == null) {
            consola.escreverErro("Credenciais inválidas.");
            consola.pausar();
            return;
        }

        consola.escreverSucesso("Bem-vindo(a), " + admin.getNome() + "!");
        new MenuAdministrador(sistema, consola, admin).executar();
    }

    private void loginHabitante() {
        consola.imprimirSubcabecalho("AUTENTICAÇÃO DE HABITANTE");
        String identificador = consola.lerStringNaoVazia("Email ou ID do Habitante: ");
        String password = consola.lerStringNaoVazia("Password: ");

        Habitante habitante = sistema.autenticarHabitante(identificador, password);
        if (habitante == null) {
            consola.escreverErro("Credenciais inválidas.");
            consola.pausar();
            return;
        }

        consola.escreverSucesso("Bem-vindo(a), " + habitante.getNome() + "!");
        new MenuHabitante(sistema, consola, habitante).executar();
    }

    private void mostrarContasRegistadas() {
        consola.imprimirSubcabecalho("CONTAS REGISTADAS NO SISTEMA");
        consola.escreverLinha("ADMINISTRADORES:");
        for (Administrador a : sistema.listarAdministradores()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | Nome: %s",
                    a.getId(), a.getEmail(), a.getNome()));
        }

        consola.imprimirSeparador();
        consola.escreverLinha("GESTORES DE COLÓNIA:");
        for (GestorColonia g : sistema.listarGestores()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | Nome: %s",
                    g.getId(), g.getEmail(), g.getNome()));
        }

        consola.imprimirSeparador();
        consola.escreverLinha("HABITANTES:");
        for (Habitante h : sistema.listarHabitantes()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | %-10s | Nome: %s",
                    h.getId(), h.getEmail(), h.getProfissao(), h.getNome()));
        }
        consola.pausar();
    }

    public static void main(String[] args) {
        try {
            new Main().executar();
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada terminada. A encerrar o sistema...");
        }
    }
}
