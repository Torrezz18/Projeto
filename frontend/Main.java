package frontend;

import backend.Administrador;
import backend.GestorColonia;
import backend.Habitante;
import backend.Sistema;

/**
 * Ponto de entrada da Etapa 5: autenticação de Gestor de Colónia e Administrador
 * com acesso aos respetivos menus.
 */
public class Main {

    private final Sistema sistema;
    private final Consola consola;

    public Main() {
        this.consola = new Consola();
        this.sistema = new Sistema();
        this.sistema.carregarDadosBaseIniciais();
    }

    public void executar() {
        int opcao;
        do {
            consola.imprimirCabecalho("SISTEMA DE GESTÃO DE COLÓNIAS E MISSÕES PLANETÁRIAS");
            consola.escreverLinha("  1. Autenticar-se como Gestor de Colónia");
            consola.escreverLinha("  2. Autenticar-se como Administrador");
            consola.escreverLinha("  3. Autenticar-se como Habitante");
            consola.escreverLinha("  4. Consultar contas registadas no sistema (Ajuda de Login)");
            consola.escreverLinha("  0. Sair");
            consola.imprimirSeparador();

            opcao = consola.lerInteiro("Escolha uma opção: ", 0, 4);

            switch (opcao) {
                case 1:
                    loginGestor();
                    break;
                case 2:
                    loginAdministrador();
                    break;
                case 3:
                    loginHabitante();
                    break;
                case 4:
                    mostrarContasRegistadas();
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
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | Password: %-10s | Nome: %s",
                    a.getId(), a.getEmail(), a.getPassword(), a.getNome()));
        }

        consola.imprimirSeparador();
        consola.escreverLinha("GESTORES DE COLÓNIA:");
        for (GestorColonia g : sistema.listarGestores()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | Password: %-10s | Nome: %s",
                    g.getId(), g.getEmail(), g.getPassword(), g.getNome()));
        }

        consola.imprimirSeparador();
        consola.escreverLinha("HABITANTES:");
        for (Habitante h : sistema.listarHabitantes()) {
            consola.escreverLinha(String.format("  - ID: %d | Email: %-28s | Password: %-10s | %-10s | Nome: %s",
                    h.getId(), h.getEmail(), h.getPassword(), h.getProfissao(), h.getNome()));
        }
        consola.pausar();
    }

    public static void main(String[] args) {
        new Main().executar();
    }
}
